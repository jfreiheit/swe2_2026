package htw.freiheit.uebung.todoimport;

import htw.freiheit.uebung.entity.Priority;
import htw.freiheit.uebung.entity.Todo;
import htw.freiheit.uebung.entity.User;

import java.time.LocalDate;

/** Eine gelesene Datenzeile. dueDate darf fehlen (null). */
record TodoCsvRow(String title, String creator, LocalDate dueDate, Priority priority) {

    Todo toTodo(User creatorUser) {
        return Todo.builder(title, creatorUser).dueDate(dueDate).priority(priority).build();
    }
}
