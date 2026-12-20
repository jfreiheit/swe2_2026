package htw.freiheit.uebung.dto;

import htw.freiheit.uebung.validation.KeinReservierterName;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Daten zum Registrieren eines Nutzers")
public record UserRequestDTO(
        @Schema(description = "Eindeutiger Nutzername. Reservierte Namen (admin, root, system, support) "
                + "sind nicht erlaubt, auch nicht in anderer Schreibweise.", example = "anna")
        @NotBlank(message = "Nutzername darf nicht leer sein")
        @Size(min = 3, max = 30, message = "Nutzername muss zwischen 3 und 30 Zeichen lang sein")
        @Pattern(regexp = "^[a-zA-Z0-9._-]*$",
                message = "Nutzername darf nur Buchstaben, Ziffern, Punkt, Unterstrich und Bindestrich enthalten")
        @KeinReservierterName
        String username,

        @Schema(description = "Passwort im Klartext", example = "geheim123",
                format = "password", accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotBlank(message = "Passwort darf nicht leer sein")
        @Size(min = 8, max = 72, message = "Passwort muss zwischen 8 und 72 Zeichen lang sein")
        String password,

        @Schema(description = "Eindeutige E-Mail-Adresse", example = "anna@htw-berlin.de")
        @NotBlank(message = "E-Mail-Adresse darf nicht leer sein")
        @Email(message = "E-Mail-Adresse ist ungültig")
        @Size(max = 254, message = "E-Mail-Adresse darf höchstens 254 Zeichen lang sein")
        String email) {
}
