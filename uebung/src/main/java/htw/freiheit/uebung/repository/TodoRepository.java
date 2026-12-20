package htw.freiheit.uebung.repository;

import htw.freiheit.uebung.entity.Todo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TodoRepository extends JpaRepository<Todo, Long> {
}
