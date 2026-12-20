package htw.freiheit.uebung.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * Bewusst ohne Längen- und Formatregeln: Ein Login soll nicht verraten,
 * welche Regeln für Nutzernamen und Passwörter gelten.
 */
@Schema(description = "Anmeldedaten")
public record LoginRequestDTO(
        @Schema(description = "Nutzername", example = "anna")
        @NotBlank(message = "Nutzername darf nicht leer sein")
        String username,

        @Schema(description = "Passwort im Klartext", example = "geheim123",
                format = "password", accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotBlank(message = "Passwort darf nicht leer sein")
        String password) {
}
