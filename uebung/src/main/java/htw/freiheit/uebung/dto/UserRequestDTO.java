package htw.freiheit.uebung.dto;

/**
 * Request Body für POST /user. Ohne id und ohne Rolle: beides legt der Server fest.
 */
public record UserRequestDTO(String username, String password, String email) {
}
