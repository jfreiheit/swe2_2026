package htw.freiheit.uebung.controller;

import htw.freiheit.uebung.entity.Priority;
import htw.freiheit.uebung.entity.Todo;
import htw.freiheit.uebung.entity.User;
import htw.freiheit.uebung.repository.TodoRepository;
import htw.freiheit.uebung.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Übung 10: Ausgangscode. Funktioniert, ist aber schlecht geschrieben und enthält Fehler.
 * Nicht als Vorbild verwenden!
 */
@RestController
public class TodoImportController {

    @Autowired
    private TodoRepository todoRepo;

    @Autowired
    private UserRepository userRepo;

    // importiert Todos aus CSV
    // Format: title;creator;dueDate;priority
    // f = force, dann sind auch Daten in der Vergangenheit erlaubt
    @PostMapping(value = "/todo/import", consumes = "text/plain")
    public ResponseEntity<Map<String, Object>> imp(@RequestBody String csv,
                                                   @RequestParam(defaultValue = "false") boolean f) {
        Map<String, Object> res = new HashMap<>();
        List<String> errs = new ArrayList<>();
        int n = 0;
        String[] lines = csv.split("\n");
        for (int i = 1; i < lines.length; i++) { // Zeile 0 ist die Kopfzeile
            String[] p = lines[i].split(";");
            // Titel prüfen
            if (p[0].trim().length() >= 3) {
                Optional<User> u = userRepo.findByUsername(p[1].trim());
                if (u.isPresent()) {
                    LocalDate d = null;
                    if (p.length > 2 && !p[2].isBlank()) {
                        try {
                            d = LocalDate.parse(p[2]);
                        } catch (Exception e) {
                            // egal, dann eben ohne Datum
                        }
                    }
                    if (d == null || f || !d.isBefore(LocalDate.now())) {
                        // Priorität: 1 = niedrig, 2 = mittel, 3 = hoch
                        Priority prio = Priority.MEDIUM;
                        if (p.length > 3) {
                            if (p[3].equals("1")) {
                                prio = Priority.LOW;
                            } else if (p[3].equals("2")) {
                                prio = Priority.MEDIUM;
                            } else if (p[3].equals("3")) {
                                prio = Priority.HIGH;
                            }
                        }
                        Todo t = Todo.builder(p[0].trim(), u.get()).dueDate(d).priority(prio).build();
                        todoRepo.save(t);
                        n++;
                    } else {
                        errs.add("Zeile " + i + ": Datum liegt in der Vergangenheit");
                    }
                } else {
                    errs.add("Zeile " + i + ": Nutzer " + p[1].trim() + " unbekannt");
                }
            } else {
                errs.add("Zeile " + i + ": Titel zu kurz");
            }
        }
        // System.out.println("Import fertig: " + n + " Todos");
        res.put("imported", n);
        res.put("errors", errs);
        return ResponseEntity.ok(res);
    }

    // alte Version, wird nicht mehr gebraucht
    // private Priority mapPrio(String s) {
    //     return Priority.valueOf(s.toUpperCase());
    // }
}
