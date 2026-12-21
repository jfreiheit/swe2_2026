package htw.freiheit.studi.controller;

import htw.freiheit.studi.dto.StudentRequestDTO;
import htw.freiheit.studi.dto.StudentResponseDTO;
import htw.freiheit.studi.service.StudentService;
import htw.freiheit.studi.validation.OnCreate;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/student")
@Tag(name = "Student", description = "Studierende lesen (angemeldet) sowie anlegen, ändern und löschen (nur ADMIN)")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @Operation(summary = "Alle Studierenden lesen", description = "Sortiert nach Nachname und Vorname.")
    @ApiResponse(responseCode = "200", description = "Liste aller Studierenden (ggf. leer)")
    @GetMapping
    public ResponseEntity<List<StudentResponseDTO>> getStudents() {
        return ResponseEntity.ok(studentService.findAll());
    }

    @Operation(summary = "Eine Studentin lesen")
    @ApiResponse(responseCode = "200", description = "Studentin gefunden")
    @ApiResponse(responseCode = "404", description = "Studentin existiert nicht",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping("/{id}")
    public ResponseEntity<StudentResponseDTO> getStudentById(
            @Parameter(description = "ID der Studentin", example = "1") @PathVariable Long id) {
        return ResponseEntity.ok(studentService.findById(id));
    }

    @Operation(summary = "Studentin anlegen")
    @ApiResponse(responseCode = "201", description = "Studentin angelegt, Adresse im Header Location")
    @ApiResponse(responseCode = "400", description = "Eingabedaten ungültig (Details im Feld `errors`)",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "`matrikelnummer` bereits vergeben",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping
    public ResponseEntity<StudentResponseDTO> createStudent(
            @Validated(OnCreate.class) @RequestBody StudentRequestDTO request) {
        StudentResponseDTO created = studentService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Studentin teilweise ändern", description = "Nur die mitgeschickten Felder werden geändert.")
    @ApiResponse(responseCode = "200", description = "Studentin geändert")
    @ApiResponse(responseCode = "400", description = "Eingabedaten ungültig (Details im Feld `errors`)",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Studentin existiert nicht",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "`matrikelnummer` bereits vergeben",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @PatchMapping("/{id}")
    public ResponseEntity<StudentResponseDTO> updateStudent(
            @Parameter(description = "ID der Studentin", example = "1") @PathVariable Long id,
            @Valid @RequestBody StudentRequestDTO request) {
        return ResponseEntity.ok(studentService.update(id, request));
    }

    @Operation(summary = "Studentin löschen")
    @ApiResponse(responseCode = "204", description = "Studentin gelöscht")
    @ApiResponse(responseCode = "404", description = "Studentin existiert nicht",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(
            @Parameter(description = "ID der Studentin", example = "1") @PathVariable Long id) {
        studentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
