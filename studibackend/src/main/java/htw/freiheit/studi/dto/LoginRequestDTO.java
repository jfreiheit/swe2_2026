package htw.freiheit.studi.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Zugangsdaten für den Login")
public record LoginRequestDTO(
        @Schema(example = "user1", requiredMode = Schema.RequiredMode.REQUIRED)
        String username,

        @Schema(example = "pass1234", format = "password", requiredMode = Schema.RequiredMode.REQUIRED)
        String password) {
}
