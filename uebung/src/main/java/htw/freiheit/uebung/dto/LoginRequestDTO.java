package htw.freiheit.uebung.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request Body für POST /login. Bewusst ohne Längen- und Formatregeln: Ein Login soll nicht
 * verraten, welche Regeln für Nutzernamen und Passwörter gelten.
 */
public record LoginRequestDTO(
        @NotBlank(message = "Nutzername darf nicht leer sein")
        String username,

        @NotBlank(message = "Passwort darf nicht leer sein")
        String password) {
}
