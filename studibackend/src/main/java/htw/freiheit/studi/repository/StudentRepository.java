package htw.freiheit.studi.repository;

import htw.freiheit.studi.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByMatrikelnummer(String matrikelnummer);

    boolean existsByMatrikelnummerAndIdNot(String matrikelnummer, Long id);
}
