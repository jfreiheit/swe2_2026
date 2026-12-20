package htw.freiheit.uebung.reminder;

import htw.freiheit.uebung.entity.Priority;
import htw.freiheit.uebung.entity.Todo;
import htw.freiheit.uebung.repository.TodoRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TodoReminderService {

    private final TodoRepository todoRepository;
    private final ReminderMessageFormatter formatter;
    private final Map<Priority, ReminderChannel> channels = new EnumMap<>(Priority.class);
    private final Clock clock;
    private final Set<Long> remindedTodoIds = ConcurrentHashMap.newKeySet();

    /**
     * OCP: Spring übergibt alle Beans vom Typ ReminderChannel. Ein neuer Kanal ist eine neue Klasse,
     * dieser Service bleibt unverändert.
     */
    public TodoReminderService(TodoRepository todoRepository, ReminderMessageFormatter formatter,
                               List<ReminderChannel> channels, Clock clock) {
        this.todoRepository = todoRepository;
        this.formatter = formatter;
        this.clock = clock;
        for (ReminderChannel channel : channels) {
            if (this.channels.put(channel.priority(), channel) != null) {
                throw new IllegalStateException("Mehr als ein Kanal für Priorität " + channel.priority());
            }
        }
        // Fail Fast: Eine fehlende Zuordnung fällt beim Start auf, nicht erst beim ersten Todo dieser Priorität.
        Arrays.stream(Priority.values())
                .filter(priority -> !this.channels.containsKey(priority))
                .findAny()
                .ifPresent(priority -> {
                    throw new IllegalStateException("Kein Kanal für Priorität " + priority);
                });
    }

    /**
     * Liefert alle überfälligen Todos, für die noch keine Erinnerung verschickt wurde.
     * POLA: Die Methode verändert nichts.
     */
    public List<Todo> getOverdueTodos() {
        LocalDate today = LocalDate.now(clock);
        return todoRepository.findAll().stream()
                .filter(todo -> todo.needsReminder(today))
                .filter(todo -> !remindedTodoIds.contains(todo.getId()))
                .toList();
    }

    /**
     * Zählt alle überfälligen Todos (dieselbe Regel wie oben, siehe Todo.isOverdue()).
     */
    public long countOverdueTodos() {
        LocalDate today = LocalDate.now(clock);
        return todoRepository.findAll().stream()
                .filter(todo -> todo.isOverdue(today))
                .count();
    }

    /**
     * Verschickt für jedes überfällige Todo eine Erinnerung an seinen Ersteller
     * und gibt die Anzahl der Erinnerungen zurück.
     */
    public int sendReminders() {
        int sent = 0;
        for (Todo todo : getOverdueTodos()) {
            channels.get(todo.getPriority()).send(todo.getCreator(), formatter.format(todo));
            remindedTodoIds.add(todo.getId());   // erst nach erfolgreichem Versand merken
            sent++;
        }
        return sent;
    }
}
