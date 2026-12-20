package htw.freiheit.uebung.repository;

import htw.freiheit.uebung.entity.UserTodo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserTodoRepository extends JpaRepository<UserTodo, Long> {

    List<UserTodo> findByUserId(Long userId);

    List<UserTodo> findByTodoId(Long todoId);

    boolean existsByUserIdAndTodoId(Long userId, Long todoId);

    Optional<UserTodo> findByUserIdAndTodoId(Long userId, Long todoId);

    void deleteByTodoId(Long todoId);
}
