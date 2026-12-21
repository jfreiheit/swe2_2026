package htw.freiheit.studi.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Antwort auf einen erfolgreichen Login")
public record LoginResponseDTO(
        @Schema(description = "JWT, das bei allen weiteren Anfragen im Header "
                + "`Authorization: Bearer <token>` mitgeschickt wird",
                requiredMode = Schema.RequiredMode.REQUIRED)
        String token,

        @Schema(example = "user1", requiredMode = Schema.RequiredMode.REQUIRED)
        String username,

        @Schema(example = "user1@htw-berlin.de", requiredMode = Schema.RequiredMode.REQUIRED)
        String email,

        @Schema(example = "Login erfolgreich", requiredMode = Schema.RequiredMode.REQUIRED)
        String message) {
}
