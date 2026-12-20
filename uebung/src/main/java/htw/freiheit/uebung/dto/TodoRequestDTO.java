package htw.freiheit.uebung.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record TodoRequestDTO(
        @NotBlank(message = "Titel darf nicht leer sein")
        @Size(min = 3, max = 100, message = "Titel muss zwischen 3 und 100 Zeichen lang sein")
        String title,

        @NotNull(message = "creatorId muss angegeben werden")
        @Positive(message = "creatorId muss positiv sein")
        Long creatorId) {
}
