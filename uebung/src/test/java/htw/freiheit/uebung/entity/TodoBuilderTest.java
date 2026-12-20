package htw.freiheit.uebung.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TodoBuilderTest {

    private final User anna = new User();

    @Test
    void build_WithOnlyRequiredFields_ShouldUseDefaults() {
        Todo todo = Todo.builder("Folien lesen", anna).build();

        assertThat(todo.getTitle()).isEqualTo("Folien lesen");
        assertThat(todo.getCreator()).isSameAs(anna);
        assertThat(todo.getPriority()).isEqualTo(Priority.MEDIUM);
        assertThat(todo.isDone()).isFalse();
        assertThat(todo.getDescription()).isNull();
        assertThat(todo.getDueDate()).isNull();
    }

    @Test
    void build_WithOptionalFields_ShouldSetThem() {
        Todo todo = Todo.builder("Übung 8 bearbeiten", anna)
                .description("Builder schreiben")
                .dueDate(LocalDate.of(2027, 1, 15))
                .priority(Priority.HIGH)
                .done(true)
                .build();

        assertThat(todo.getDescription()).isEqualTo("Builder schreiben");
        assertThat(todo.getDueDate()).isEqualTo(LocalDate.of(2027, 1, 15));
        assertThat(todo.getPriority()).isEqualTo(Priority.HIGH);
        assertThat(todo.isDone()).isTrue();
    }

    @Test
    void build_WithBlankTitle_ShouldThrow() {
        assertThatThrownBy(() -> Todo.builder("  ", anna).build())
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void build_WithoutCreator_ShouldThrow() {
        assertThatThrownBy(() -> Todo.builder("Folien lesen", null).build())
                .isInstanceOf(IllegalStateException.class);
    }
}
