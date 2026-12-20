package htw.freiheit.uebung.repository;

import htw.freiheit.uebung.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
