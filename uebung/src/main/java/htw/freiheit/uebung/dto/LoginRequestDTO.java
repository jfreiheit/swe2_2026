package htw.freiheit.uebung.dto;

/**
 * Request Body für POST /login.
 */
public record LoginRequestDTO(String username, String password) {
}
