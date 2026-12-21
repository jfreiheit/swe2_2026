package htw.freiheit.uebung.controller;

import htw.freiheit.uebung.dto.LoginRequestDTO;
import htw.freiheit.uebung.dto.UserRequestDTO;
import htw.freiheit.uebung.dto.UserResponseDTO;
import htw.freiheit.uebung.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@Tag(name = "User", description = "Nutzer registrieren, lesen und anmelden")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Nutzer registrieren",
            description = "Legt einen neuen Nutzer mit der Rolle USER an. Das Passwort wird nie zurückgegeben.")
    @ApiResponse(responseCode = "201", description = "Nutzer angelegt")
    @ApiResponse(responseCode = "400", description = "Eingabedaten ungültig (Details im Feld `errors`)",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "`username` oder `email` bereits vergeben",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping("/user")
    public ResponseEntity<UserResponseDTO> registerUser(@Valid @RequestBody UserRequestDTO request) {
        UserResponseDTO created = userService.registerUser(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Nutzer lesen", description = "Liefert den Nutzer mit der angegebenen ID.")
    @ApiResponse(responseCode = "200", description = "Nutzer gefunden")
    @ApiResponse(responseCode = "404", description = "Nutzer existiert nicht",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping("/user/{id}")
    public ResponseEntity<UserResponseDTO> getUserById(
            @Parameter(description = "ID des Nutzers", example = "1") @PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @Operation(summary = "Anmelden",
            description = "Prüft Nutzername und Passwort. Eine fehlgeschlagene Anmeldung verrät nicht, "
                    + "welche der beiden Angaben falsch war.")
    @ApiResponse(responseCode = "200", description = "Anmeldung erfolgreich, Antwort enthält die Nutzerdaten")
    @ApiResponse(responseCode = "400", description = "Nutzername oder Passwort fehlt (Details im Feld `errors`)",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "401", description = "Nutzername oder Passwort falsch",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping("/login")
    public ResponseEntity<UserResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        return ResponseEntity.ok(userService.login(request.username(), request.password()));
    }
}
