package htw.freiheit.uebung.controller;

import htw.freiheit.uebung.dto.AssignmentResponseDTO;
import htw.freiheit.uebung.dto.TodoResponseDTO;
import htw.freiheit.uebung.dto.UserResponseDTO;
import htw.freiheit.uebung.service.AssignmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class AssignmentController {

    private final AssignmentService assignmentService;

    public AssignmentController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @PostMapping("/user/{userId}/todo/{todoId}")
    public ResponseEntity<AssignmentResponseDTO> assign(@PathVariable Long userId, @PathVariable Long todoId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(assignmentService.assign(userId, todoId));
    }

    @GetMapping("/user/{userId}/todos")
    public ResponseEntity<List<TodoResponseDTO>> getTodosOfUser(@PathVariable Long userId) {
        return ResponseEntity.ok(assignmentService.getTodosOfUser(userId));
    }

    @GetMapping("/todo/{todoId}/users")
    public ResponseEntity<List<UserResponseDTO>> getUsersOfTodo(@PathVariable Long todoId) {
        return ResponseEntity.ok(assignmentService.getUsersOfTodo(todoId));
    }

    @DeleteMapping("/user/{userId}/todo/{todoId}")
    public ResponseEntity<Void> unassign(@PathVariable Long userId, @PathVariable Long todoId) {
        assignmentService.unassign(userId, todoId);
        return ResponseEntity.noContent().build();
    }
}
