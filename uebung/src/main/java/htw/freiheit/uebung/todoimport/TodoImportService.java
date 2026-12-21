package htw.freiheit.uebung.todoimport;

import htw.freiheit.uebung.entity.User;
import htw.freiheit.uebung.repository.TodoRepository;
import htw.freiheit.uebung.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Importiert Todos aus CSV. Jede gültige Zeile wird gespeichert, jede ungültige gemeldet. */
@Service
public class TodoImportService {

    private final TodoCsvParser parser;
    private final UserRepository userRepository;
    private final TodoRepository todoRepository;
    private final Clock clock;

    public TodoImportService(TodoCsvParser parser, UserRepository userRepository,
                             TodoRepository todoRepository, Clock clock) {
        this.parser = parser;
        this.userRepository = userRepository;
        this.todoRepository = todoRepository;
        this.clock = clock;
    }

    public ImportResultDTO importCsv(String csv, DueDatePolicy policy) {
        LocalDate today = LocalDate.now(clock);
        List<String> lines = parser.dataLines(csv);
        List<String> errors = new ArrayList<>();
        int imported = 0;
        for (int index = 0; index < lines.size(); index++) {
            try {
                importLine(lines.get(index), policy, today);
                imported++;
            } catch (ImportException e) {
                errors.add("Zeile " + lineNumber(index) + ": " + e.getMessage());
            }
        }
        return new ImportResultDTO(imported, errors);
    }

    private void importLine(String line, DueDatePolicy policy, LocalDate today) {
        TodoCsvRow row = parser.parseLine(line);
        User creator = userRepository.findByUsername(row.creator())
                .orElseThrow(() -> new ImportException("Nutzer " + row.creator() + " unbekannt"));
        if (!policy.accepts(row.dueDate(), today)) {
            throw new ImportException("Datum liegt in der Vergangenheit");
        }
        todoRepository.save(row.toTodo(creator));
    }

    /** Zeilennummer wie im Editor: Die Kopfzeile ist Zeile 1, die erste Datenzeile (index 0) Zeile 2. */
    private static int lineNumber(int index) {
        return index + 2;
    }
}
