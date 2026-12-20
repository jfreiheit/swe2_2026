package htw.freiheit.uebung.reminder;

import htw.freiheit.uebung.entity.Todo;
import htw.freiheit.uebung.repository.TodoRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class TodoReminderService {

    private final TodoRepository todoRepository;
    private final Set<Long> remindedTodoIds = new HashSet<>();

    public TodoReminderService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    /**
     * Liefert alle überfälligen Todos.
     */
    public List<Todo> getOverdueTodos() {
        List<Todo> result = new ArrayList<>();
        for (Todo todo : todoRepository.findAll()) {
            if (!todo.isDone() && todo.getDueDate() != null && todo.getDueDate().isBefore(LocalDate.now())
                    && !todo.getCreator().getRole().getName().equals("ADMIN")
                    && !remindedTodoIds.contains(todo.getId())) {
                result.add(todo);
                remindedTodoIds.add(todo.getId());
            }
        }
        return result;
    }

    /**
     * Zählt alle überfälligen Todos.
     */
    public long countOverdueTodos() {
        long count = 0;
        for (Todo todo : todoRepository.findAll()) {
            if (!todo.isDone() && todo.getDueDate() != null && !todo.getDueDate().isAfter(LocalDate.now())) {
                count++;
            }
        }
        return count;
    }

    /**
     * Verschickt für jedes überfällige Todo eine Erinnerung an seinen Ersteller
     * und gibt die Anzahl der Erinnerungen zurück.
     */
    public int sendReminders() {
        int sent = 0;
        for (Todo todo : getOverdueTodos()) {
            long days = ChronoUnit.DAYS.between(todo.getDueDate(), LocalDate.now());
            String text = "Hallo " + todo.getCreator().getUsername() + ", Ihr Todo \"" + todo.getTitle()
                    + "\" ist seit " + days + " Tag(en) überfällig.";
            if (todo.getDescription() != null && !todo.getDescription().isBlank()) {
                text = text + " Beschreibung: " + todo.getDescription();
            }

            String channel;
            switch (todo.getPriority()) {
                case HIGH -> channel = "SMS";
                case MEDIUM -> channel = "EMAIL";
                default -> channel = "CONSOLE";
            }

            if (channel.equals("EMAIL")) {
                new EmailChannel().send(todo.getCreator().getEmail(), "Erinnerung: " + todo.getTitle(), text);
            } else if (channel.equals("SMS")) {
                new SmsChannel().send(todo.getCreator().getUsername(), null, text);
            } else {
                System.out.println("[KONSOLE] " + text);
            }
            sent++;
        }
        return sent;
    }
}
