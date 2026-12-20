package htw.freiheit.uebung.dto;

/**
 * Eine Zuweisung eines Todos an einen Nutzer.
 */
public record AssignmentResponseDTO(Long userId, String username, Long todoId, String title) {
}
