package htw.freiheit.uebung.repository;

import htw.freiheit.uebung.entity.Priority;
import htw.freiheit.uebung.entity.Todo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TodoRepository extends JpaRepository<Todo, Long> {

    /** Filter sind optional: Ist ein Parameter null, schränkt er die Auswahl nicht ein. */
    @Query("""
            select t from Todo t
            where (:done is null or t.done = :done)
              and (:priority is null or t.priority = :priority)
            """)
    Page<Todo> search(@Param("done") Boolean done, @Param("priority") Priority priority, Pageable pageable);

    /** Die offenen Todos eines Nutzers; Spring Data leitet die Abfrage aus dem Namen ab. */
    List<Todo> findByCreatorUsernameAndDoneFalse(String username);
}
