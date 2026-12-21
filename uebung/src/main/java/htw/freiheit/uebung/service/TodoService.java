package htw.freiheit.uebung.service;

import htw.freiheit.uebung.dto.TodoRequestDTO;
import htw.freiheit.uebung.dto.TodoResponseDTO;
import htw.freiheit.uebung.entity.Priority;
import htw.freiheit.uebung.entity.Todo;
import htw.freiheit.uebung.entity.User;
import htw.freiheit.uebung.exception.InvalidSortException;
import htw.freiheit.uebung.exception.ResourceNotFoundException;
import htw.freiheit.uebung.repository.TodoRepository;
import htw.freiheit.uebung.repository.UserRepository;
import htw.freiheit.uebung.repository.UserTodoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TodoService {

    private final TodoRepository todoRepository;
    private final UserRepository userRepository;
    private final UserTodoRepository userTodoRepository;

    public TodoService(TodoRepository todoRepository, UserRepository userRepository,
                       UserTodoRepository userTodoRepository) {
        this.todoRepository = todoRepository;
        this.userRepository = userRepository;
        this.userTodoRepository = userTodoRepository;
    }

    public TodoResponseDTO createTodo(TodoRequestDTO request) {
        User creator = userRepository.findById(request.creatorId())
                .orElseThrow(() -> new ResourceNotFoundException("User", request.creatorId()));
        Todo todo = Todo.builder(request.title(), creator)
                .description(request.description())
                .dueDate(request.dueDate())
                .priority(request.priority() != null ? request.priority() : Priority.MEDIUM)
                .build();
        return TodoResponseDTO.from(todoRepository.save(todo));
    }

    /** Nur nach diesen Feldern darf sortiert werden, sonst z.B. sort=creator.password. */
    static final List<String> SORTABLE_FIELDS = List.of("id", "title", "dueDate", "priority", "done");

    /** Eine Seite Todos, optional gefiltert nach done und priority (null = kein Filter). */
    public Page<TodoResponseDTO> getTodos(Boolean done, Priority priority, Pageable pageable) {
        pageable.getSort().stream()
                .map(Sort.Order::getProperty)
                .filter(property -> !SORTABLE_FIELDS.contains(property))
                .findFirst()
                .ifPresent(property -> {
                    throw new InvalidSortException(property, SORTABLE_FIELDS);
                });
        return todoRepository.search(done, priority, pageable).map(TodoResponseDTO::from);
    }

    public TodoResponseDTO getTodoById(Long id) {
        return todoRepository.findById(id)
                .map(TodoResponseDTO::from)
                .orElseThrow(() -> new ResourceNotFoundException("Todo", id));
    }

    /**
     * Löscht erst alle Zuweisungen des Todos, dann das Todo selbst (sonst verletzt das
     * Löschen den Fremdschlüssel user_todos.todo_id). Beides passiert ganz oder gar nicht.
     */
    @Transactional
    public void deleteTodo(Long id) {
        if (!todoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Todo", id);
        }
        userTodoRepository.deleteByTodoId(id);
        todoRepository.deleteById(id);
    }
}
