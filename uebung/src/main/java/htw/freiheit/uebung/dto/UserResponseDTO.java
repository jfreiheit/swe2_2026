package htw.freiheit.uebung.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Ein Nutzer, wie ihn die API zurückgibt (ohne Passwort)")
public record UserResponseDTO(
        @Schema(description = "Vom Server vergebene ID", example = "1")
        Long id,

        @Schema(description = "Nutzername", example = "anna")
        String username,

        @Schema(description = "E-Mail-Adresse", example = "anna@htw-berlin.de")
        String email,

        @Schema(description = "Name der Rolle", example = "USER")
        String role) {
}
