package htw.freiheit.uebung.dto;

/**
 * Antwort der User-Endpunkte. Enthält niemals das Passwort; role ist nur der Rollenname.
 */
public record UserResponseDTO(Long id, String username, String email, String role) {
}
