package htw.freiheit.uebung.dto;

import htw.freiheit.uebung.validation.KeinReservierterName;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request Body für POST /user. Ohne id und ohne Rolle: beides legt der Server fest.
 */
public record UserRequestDTO(
        @NotBlank(message = "Nutzername darf nicht leer sein")
        @Size(min = 3, max = 30, message = "Nutzername muss zwischen 3 und 30 Zeichen lang sein")
        @Pattern(regexp = "^[a-zA-Z0-9._-]*$",
                message = "Nutzername darf nur Buchstaben, Ziffern, Punkt, Unterstrich und Bindestrich enthalten")
        @KeinReservierterName
        String username,

        @NotBlank(message = "Passwort darf nicht leer sein")
        @Size(min = 8, max = 72, message = "Passwort muss zwischen 8 und 72 Zeichen lang sein")
        String password,

        @NotBlank(message = "E-Mail-Adresse darf nicht leer sein")
        @Email(message = "E-Mail-Adresse ist ungültig")
        @Size(max = 254, message = "E-Mail-Adresse darf höchstens 254 Zeichen lang sein")
        String email) {
}
