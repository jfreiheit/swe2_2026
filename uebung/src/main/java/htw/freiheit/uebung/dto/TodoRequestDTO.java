package htw.freiheit.uebung.dto;

import htw.freiheit.uebung.entity.Priority;
import htw.freiheit.uebung.entity.Todo;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TodoRequestDTO(
        @NotBlank(message = "Titel darf nicht leer sein")
        @Size(min = Todo.TITLE_MIN_LENGTH, max = Todo.TITLE_MAX_LENGTH,
                message = "Titel muss zwischen {min} und {max} Zeichen lang sein")
        String title,

        @NotNull(message = "creatorId muss angegeben werden")
        @Positive(message = "creatorId muss positiv sein")
        Long creatorId,

        // optional
        @Size(max = 1000, message = "Beschreibung darf höchstens 1000 Zeichen lang sein")
        String description,

        // optional
        @FutureOrPresent(message = "Fälligkeitsdatum darf nicht in der Vergangenheit liegen")
        LocalDate dueDate,

        // optional, Standard MEDIUM
        Priority priority) {
}
