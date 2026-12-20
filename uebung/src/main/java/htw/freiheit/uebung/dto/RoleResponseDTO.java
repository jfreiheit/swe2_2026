package htw.freiheit.uebung.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Eine Rolle")
public record RoleResponseDTO(
        @Schema(description = "Vom Server vergebene ID", example = "2")
        Long id,

        @Schema(description = "Rollenname", example = "USER")
        String name) {
}
