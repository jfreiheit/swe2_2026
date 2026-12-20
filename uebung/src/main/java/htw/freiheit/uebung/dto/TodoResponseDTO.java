package htw.freiheit.uebung.dto;

import htw.freiheit.uebung.entity.Priority;
import htw.freiheit.uebung.entity.Todo;

import java.time.LocalDate;

/**
 * Ein Todo, wie es die API zurückgibt. creator ist nur der Nutzername.
 */
public record TodoResponseDTO(Long id, String title, String creator, String description,
                              LocalDate dueDate, Priority priority, boolean done) {

    public static TodoResponseDTO from(Todo todo) {
        return new TodoResponseDTO(todo.getId(), todo.getTitle(), todo.getCreator().getUsername(),
                todo.getDescription(), todo.getDueDate(), todo.getPriority(), todo.isDone());
    }
}
