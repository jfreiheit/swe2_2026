package htw.freiheit.studi.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Daten einer Studentin. Bei PATCH werden nur die mitgeschickten Felder geändert.")
public record StudentRequestDTO(
        @Schema(example = "Maria") String vorname,
        @Schema(example = "Schmidt") String nachname,
        @Schema(description = "Eindeutige Matrikelnummer", example = "s0590001") String matrikelnummer,
        @Schema(example = "3") Integer semester) {
}
