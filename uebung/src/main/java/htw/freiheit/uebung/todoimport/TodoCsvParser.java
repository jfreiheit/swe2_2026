package htw.freiheit.uebung.todoimport;

import htw.freiheit.uebung.entity.Priority;
import htw.freiheit.uebung.entity.Todo;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

/**
 * Kennt das CSV-Format title;creator;dueDate;priority und sonst nichts:
 * keine Datenbank, keine Uhr. Darum ohne Spring testbar.
 */
@Component
class TodoCsvParser {

    private static final String COLUMN_SEPARATOR = ";";
    private static final int TITLE = 0;
    private static final int CREATOR = 1;
    private static final int DUE_DATE = 2;
    private static final int PRIORITY = 3;

    private static final Map<String, Priority> PRIORITY_CODES = Map.of(
            "1", Priority.LOW,
            "2", Priority.MEDIUM,
            "3", Priority.HIGH);

    /** Alle Zeilen ohne die Kopfzeile. lines() erkennt \n, \r\n und \r als Zeilenende. */
    List<String> dataLines(String csv) {
        return csv.lines().skip(1).toList();
    }

    TodoCsvRow parseLine(String line) {
        String[] columns = line.split(COLUMN_SEPARATOR);
        if (columns.length <= CREATOR) {
            throw new ImportException("zu wenige Spalten, erwartet title;creator;dueDate;priority");
        }
        String title = columns[TITLE].trim();
        if (title.length() < Todo.TITLE_MIN_LENGTH) {
            throw new ImportException("Titel zu kurz");
        }
        String creator = columns[CREATOR].trim();
        if (creator.isEmpty()) {
            throw new ImportException("Nutzer fehlt");
        }
        return new TodoCsvRow(title, creator, dueDate(columns), priority(columns));
    }

    private LocalDate dueDate(String[] columns) {
        if (columns.length <= DUE_DATE || columns[DUE_DATE].isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(columns[DUE_DATE]);
        } catch (DateTimeParseException e) {
            return null; // TODO #10: ungültiges Datum melden statt verschlucken
        }
    }

    private Priority priority(String[] columns) {
        if (columns.length <= PRIORITY) {
            return Priority.MEDIUM;
        }
        return PRIORITY_CODES.getOrDefault(columns[PRIORITY], Priority.MEDIUM);
    }
}
