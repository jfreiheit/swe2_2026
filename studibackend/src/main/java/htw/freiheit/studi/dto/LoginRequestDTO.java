package htw.freiheit.studi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Zugangsdaten für den Login")
public record LoginRequestDTO(
        @Schema(example = "user1", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Nutzername darf nicht leer sein")
        @Size(max = 30, message = "Nutzername darf höchstens 30 Zeichen lang sein")
        String username,

        @Schema(example = "pass1234", format = "password", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Passwort darf nicht leer sein")
        @Size(max = 72, message = "Passwort darf höchstens 72 Zeichen lang sein")
        String password) {
}
