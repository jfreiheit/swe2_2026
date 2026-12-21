package htw.freiheit.studi.dto;

import htw.freiheit.studi.validation.OnCreate;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Daten einer Studentin. Beim Anlegen (POST) sind Vorname, Nachname und Matrikelnummer "
        + "Pflicht; bei PATCH werden nur die mitgeschickten Felder geändert.")
public record StudentRequestDTO(
        @Schema(example = "Maria", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
        @NotBlank(groups = OnCreate.class, message = "Vorname darf nicht leer sein")
        @Size(min = 1, max = 100, message = "Vorname muss zwischen 1 und 100 Zeichen lang sein")
        String vorname,

        @Schema(example = "Schmidt", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
        @NotBlank(groups = OnCreate.class, message = "Nachname darf nicht leer sein")
        @Size(min = 1, max = 100, message = "Nachname muss zwischen 1 und 100 Zeichen lang sein")
        String nachname,

        @Schema(description = "Eindeutige Matrikelnummer; beim Anlegen Pflicht", example = "s0590001",
                requiredMode = Schema.RequiredMode.NOT_REQUIRED)
        @NotBlank(groups = OnCreate.class, message = "Matrikelnummer darf nicht leer sein")
        @Pattern(regexp = "^s0\\d{6}$", message = "Matrikelnummer hat das Format s0 und sechs Ziffern")
        String matrikelnummer,

        @Schema(description = "Fachsemester; beim Anlegen ohne Angabe 1", example = "3")
        @Min(value = 1, message = "Semester muss mindestens 1 sein")
        @Max(value = 20, message = "Semester darf höchstens 20 sein")
        Integer semester) {
}
