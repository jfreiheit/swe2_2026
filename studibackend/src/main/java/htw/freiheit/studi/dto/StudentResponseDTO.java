package htw.freiheit.studi.dto;

import htw.freiheit.studi.entity.Student;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Eine Studentin, wie sie die API zurückgibt")
public record StudentResponseDTO(
        @Schema(example = "1", requiredMode = Schema.RequiredMode.REQUIRED) Long id,
        @Schema(example = "Maria", requiredMode = Schema.RequiredMode.REQUIRED) String vorname,
        @Schema(example = "Schmidt", requiredMode = Schema.RequiredMode.REQUIRED) String nachname,
        @Schema(example = "s0590001", requiredMode = Schema.RequiredMode.REQUIRED) String matrikelnummer,
        @Schema(example = "3", requiredMode = Schema.RequiredMode.REQUIRED) int semester) {

    public static StudentResponseDTO from(Student student) {
        return new StudentResponseDTO(student.getId(), student.getVorname(), student.getNachname(),
                student.getMatrikelnummer(), student.getSemester());
    }
}
