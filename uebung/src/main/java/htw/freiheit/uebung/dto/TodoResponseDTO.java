package htw.freiheit.uebung.dto;

/**
 * Ein Todo, wie es die API zurückgibt. creator ist nur der Nutzername.
 */
public record TodoResponseDTO(Long id, String title, String creator) {
}
