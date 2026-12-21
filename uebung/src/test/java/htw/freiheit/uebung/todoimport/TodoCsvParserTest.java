package htw.freiheit.uebung.todoimport;

import htw.freiheit.uebung.entity.Priority;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit-Test ohne Spring: Der Parser kennt nur das Format. */
class TodoCsvParserTest {

    private final TodoCsvParser parser = new TodoCsvParser();

    @Test
    void dataLines_ShouldSkipHeaderAndAcceptAllLineEndings() {
        assertThat(parser.dataLines("title;creator\na;b\r\nc;d\re;f"))
                .containsExactly("a;b", "c;d", "e;f");
    }

    @Test
    void parseLine_WithAllColumns_ShouldReadThem() {
        TodoCsvRow row = parser.parseLine(" Übung 10 ; anna ;2099-01-15;3");

        assertThat(row).isEqualTo(new TodoCsvRow("Übung 10", "anna", LocalDate.of(2099, 1, 15), Priority.HIGH));
    }

    @Test
    void parseLine_WithoutOptionalColumns_ShouldUseDefaults() {
        TodoCsvRow row = parser.parseLine("Folien lesen;anna");

        assertThat(row.dueDate()).isNull();
        assertThat(row.priority()).isEqualTo(Priority.MEDIUM);
    }

    @Test
    void parseLine_WithMissingOrEmptyCreator_ShouldThrow() {
        assertThatThrownBy(() -> parser.parseLine("Nur ein Titel"))
                .isInstanceOf(ImportException.class).hasMessageStartingWith("zu wenige Spalten");
        assertThatThrownBy(() -> parser.parseLine(";"))
                .isInstanceOf(ImportException.class).hasMessageStartingWith("zu wenige Spalten");
        assertThatThrownBy(() -> parser.parseLine("Folien lesen; ;2099-01-15"))
                .isInstanceOf(ImportException.class).hasMessage("Nutzer fehlt");
    }
}
