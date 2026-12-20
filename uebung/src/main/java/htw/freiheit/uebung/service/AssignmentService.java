package htw.freiheit.uebung.service;

import htw.freiheit.uebung.dto.AssignmentResponseDTO;
import htw.freiheit.uebung.dto.TodoResponseDTO;
import htw.freiheit.uebung.dto.UserResponseDTO;
import htw.freiheit.uebung.entity.Todo;
import htw.freiheit.uebung.entity.User;
import htw.freiheit.uebung.entity.UserTodo;
import htw.freiheit.uebung.exception.ConflictException;
import htw.freiheit.uebung.exception.ResourceNotFoundException;
import htw.freiheit.uebung.repository.TodoRepository;
import htw.freiheit.uebung.repository.UserRepository;
import htw.freiheit.uebung.repository.UserTodoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AssignmentService {

    private final UserRepository userRepository;
    private final TodoRepository todoRepository;
    private final UserTodoRepository userTodoRepository;

    public AssignmentService(UserRepository userRepository, TodoRepository todoRepository,
                             UserTodoRepository userTodoRepository) {
        this.userRepository = userRepository;
        this.todoRepository = todoRepository;
        this.userTodoRepository = userTodoRepository;
    }

    public AssignmentResponseDTO assign(Long userId, Long todoId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        Todo todo = todoRepository.findById(todoId)
                .orElseThrow(() -> new ResourceNotFoundException("Todo", todoId));
        if (userTodoRepository.existsByUserIdAndTodoId(userId, todoId)) {
            throw new ConflictException("Todo " + todoId + " ist User " + userId + " bereits zugewiesen");
        }
        userTodoRepository.save(new UserTodo(user, todo));
        return new AssignmentResponseDTO(user.getId(), user.getUsername(), todo.getId(), todo.getTitle());
    }

    public List<TodoResponseDTO> getTodosOfUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", userId);
        }
        return userTodoRepository.findByUserId(userId).stream()
                .map(UserTodo::getTodo)
                .map(todo -> new TodoResponseDTO(todo.getId(), todo.getTitle(), todo.getCreator().getUsername()))
                .toList();
    }

    public List<UserResponseDTO> getUsersOfTodo(Long todoId) {
        if (!todoRepository.existsById(todoId)) {
            throw new ResourceNotFoundException("Todo", todoId);
        }
        // DTOs statt Entitäten: Eine List<User> enthielte in der Antwort auch die Passwörter
        return userTodoRepository.findByTodoId(todoId).stream()
                .map(UserTodo::getUser)
                .map(user -> new UserResponseDTO(user.getId(), user.getUsername(), user.getEmail(),
                        user.getRole().getName()))
                .toList();
    }

    public void unassign(Long userId, Long todoId) {
        UserTodo assignment = userTodoRepository.findByUserIdAndTodoId(userId, todoId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Zuweisung nicht gefunden: Todo " + todoId + " an User " + userId));
        userTodoRepository.delete(assignment);
    }
}
