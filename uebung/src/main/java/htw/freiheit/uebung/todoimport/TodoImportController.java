package htw.freiheit.uebung.todoimport;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TodoImportController {

    private final TodoImportService importService;

    public TodoImportController(TodoImportService importService) {
        this.importService = importService;
    }

    /**
     * Importiert Todos aus CSV (title;creator;dueDate;priority, erste Zeile ist die Kopfzeile).
     * Der Query-Parameter heißt nach außen weiter f, weil Clients ihn so verwenden.
     */
    @PostMapping(value = "/todo/import", consumes = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<ImportResultDTO> importTodos(
            @RequestBody String csv,
            @RequestParam(name = "f", defaultValue = "false") boolean allowPastDueDates) {
        DueDatePolicy policy = allowPastDueDates ? DueDatePolicy.ALLOW_PAST : DueDatePolicy.FUTURE_ONLY;
        return ResponseEntity.ok(importService.importCsv(csv, policy));
    }
}
