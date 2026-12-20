package htw.freiheit.uebung.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request Body für POST /role.
 */
public record RoleRequestDTO(
        @NotBlank(message = "Rollenname darf nicht leer sein")
        @Size(max = 30, message = "Rollenname darf höchstens 30 Zeichen lang sein")
        @Pattern(regexp = "^[A-Z]*$", message = "Rollenname darf nur Großbuchstaben enthalten")
        String name) {
}
