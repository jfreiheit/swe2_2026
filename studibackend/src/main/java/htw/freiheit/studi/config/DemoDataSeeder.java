package htw.freiheit.studi.config;

import htw.freiheit.studi.entity.Role;
import htw.freiheit.studi.entity.Student;
import htw.freiheit.studi.entity.User;
import htw.freiheit.studi.repository.RoleRepository;
import htw.freiheit.studi.repository.StudentRepository;
import htw.freiheit.studi.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Beispieldaten für die lokale Entwicklung mit dem Frontend {@code studifrontend}:
 * die Nutzer user1 und user2 (USER, Passwort pass1234), admin (ADMIN, Passwort admin123)
 * und 16 Studierende. Läuft nur im Profil {@code dev} und nur, wenn die Daten noch fehlen.
 * Die Rollen selbst legt die Migration V2__rollen_einfuegen.sql an.
 */
@Component
@Profile("dev")
public class DemoDataSeeder implements CommandLineRunner {

    private static final List<Student> STUDENTS = List.of(
            new Student("Maria", "Schmidt", "s0590001", 1),
            new Student("Jonas", "Müller", "s0590002", 1),
            new Student("Lea", "Schneider", "s0590003", 2),
            new Student("Paul", "Fischer", "s0590004", 2),
            new Student("Sophie", "Weber", "s0590005", 3),
            new Student("Elias", "Meyer", "s0590006", 3),
            new Student("Emma", "Wagner", "s0590007", 3),
            new Student("Noah", "Becker", "s0590008", 4),
            new Student("Mia", "Schulz", "s0590009", 4),
            new Student("Ben", "Hoffmann", "s0590010", 5),
            new Student("Hannah", "Schäfer", "s0590011", 5),
            new Student("Luis", "Koch", "s0590012", 6),
            new Student("Emilia", "Bauer", "s0590013", 6),
            new Student("Finn", "Richter", "s0590014", 7),
            new Student("Lina", "Klein", "s0590015", 7),
            new Student("Felix", "Wolf", "s0590016", 8));

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoDataSeeder(UserRepository userRepository, RoleRepository roleRepository,
                          StudentRepository studentRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        createUserIfMissing("user1", "pass1234", "USER");
        createUserIfMissing("user2", "pass1234", "USER");
        createUserIfMissing("admin", "admin123", "ADMIN");
        if (studentRepository.count() == 0) {
            STUDENTS.forEach(student -> studentRepository.save(
                    new Student(student.getVorname(), student.getNachname(),
                            student.getMatrikelnummer(), student.getSemester())));
        }
    }

    private void createUserIfMissing(String username, String password, String roleName) {
        if (userRepository.existsByUsername(username)) {
            return;
        }
        Role role = roleRepository.findByName(roleName).orElseThrow();
        User user = new User();
        user.setUsername(username);
        user.setEmail(username + "@htw-berlin.de");
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        userRepository.save(user);
    }
}
