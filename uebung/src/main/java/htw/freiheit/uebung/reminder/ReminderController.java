package htw.freiheit.uebung.reminder;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Nur zum Ausprobieren. Dieser Controller muss nicht umgebaut werden.
 */
@RestController
@RequestMapping("/reminder")
public class ReminderController {

    private final TodoReminderService reminderService;

    public ReminderController(TodoReminderService reminderService) {
        this.reminderService = reminderService;
    }

    @PostMapping("/run")
    public ResponseEntity<Map<String, Integer>> sendReminders() {
        return ResponseEntity.ok(Map.of("sent", reminderService.sendReminders()));
    }

    @GetMapping("/overdue-count")
    public ResponseEntity<Map<String, Long>> countOverdueTodos() {
        return ResponseEntity.ok(Map.of("overdue", reminderService.countOverdueTodos()));
    }
}
