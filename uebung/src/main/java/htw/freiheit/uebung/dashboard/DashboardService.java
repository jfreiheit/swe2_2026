package htw.freiheit.uebung.dashboard;

import htw.freiheit.uebung.dto.TodoResponseDTO;
import htw.freiheit.uebung.entity.Priority;
import htw.freiheit.uebung.entity.Todo;
import htw.freiheit.uebung.exception.ResourceNotFoundException;
import htw.freiheit.uebung.repository.TodoRepository;
import htw.freiheit.uebung.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class DashboardService {

    /** So viele Todos zeigt das Dashboard unter „Als Nächstes“. */
    static final int NEXT_TODOS = 5;

    private final UserRepository userRepository;
    private final TodoRepository todoRepository;
    private final Clock clock;

    public DashboardService(UserRepository userRepository, TodoRepository todoRepository, Clock clock) {
        this.userRepository = userRepository;
        this.todoRepository = todoRepository;
        this.clock = clock;
    }

    /**
     * Die offenen Todos des Nutzers, nach Fälligkeit sortiert, optional nur einer Priorität.
     */
    public DashboardDTO dashboardFor(String username, Priority priority) {
        if (!userRepository.existsByUsername(username)) {
            throw new ResourceNotFoundException("Nutzer nicht gefunden: " + username);
        }
        LocalDate today = LocalDate.now(clock);
        List<Todo> open = todoRepository.findAll().stream()
                .filter(todo -> !todo.isDone())
                .filter(todo -> priority == null || todo.getPriority() == priority)
                // Todos ohne Fälligkeitsdatum ans Ende, sonst NullPointerException beim Vergleichen
                .sorted(Comparator.comparing(Todo::getDueDate, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
        long overdue = open.stream().filter(todo -> todo.isOverdue(today)).count();
        List<TodoResponseDTO> next = open.stream().limit(NEXT_TODOS).map(TodoResponseDTO::from).toList();
        return new DashboardDTO(username, open.size(), overdue, next);
    }
}
