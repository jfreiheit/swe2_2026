package htw.freiheit.uebung.reminder;

import htw.freiheit.uebung.entity.Priority;
import htw.freiheit.uebung.entity.Role;
import htw.freiheit.uebung.entity.Todo;
import htw.freiheit.uebung.entity.User;
import htw.freiheit.uebung.repository.RoleRepository;
import htw.freiheit.uebung.repository.TodoRepository;
import htw.freiheit.uebung.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Charakterisierungstest: hält das Verhalten des TodoReminderService fest, wie es VOR dem Umbau ist.
 * Er muss nach jedem Schritt des Refactorings grün bleiben.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
@ExtendWith(OutputCaptureExtension.class)
class TodoReminderServiceCharacterizationTest {

    @Autowired
    private TodoReminderService reminderService;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TodoRepository todoRepository;

    @BeforeEach
    void setUp() {
        User anna = createUser("anna", "USER");
        User chef = createUser("chef", "ADMIN");
        LocalDate today = LocalDate.now();

        // werden erinnert, jeweils auf einem anderen Kanal
        todoRepository.save(Todo.builder("Bericht schreiben", anna)
                .dueDate(today.minusDays(3)).priority(Priority.HIGH).build());
        todoRepository.save(Todo.builder("Folien lesen", anna)
                .dueDate(today.minusDays(1)).priority(Priority.MEDIUM).description("Kapitel SOLID").build());
        todoRepository.save(Todo.builder("Aufräumen", anna)
                .dueDate(today.minusDays(2)).priority(Priority.LOW).build());

        // werden nicht erinnert
        todoRepository.save(Todo.builder("Heute fällig", anna).dueDate(today).build());
        todoRepository.save(Todo.builder("Schon erledigt", anna).dueDate(today.minusDays(5)).done(true).build());
        todoRepository.save(Todo.builder("Ohne Datum", anna).build());
        todoRepository.save(Todo.builder("Server prüfen", chef).dueDate(today.minusDays(1)).build());
    }

    private User createUser(String username, String roleName) {
        Role role = roleRepository.findByName(roleName).orElseGet(() -> roleRepository.save(new Role(roleName)));
        User user = new User();
        user.setUsername(username);
        user.setPassword("geheim123");
        user.setEmail(username + "@htw-berlin.de");
        user.setRole(role);
        return userRepository.save(user);
    }

    @Test
    void sendReminders_ShouldRemindOverdueTodosOnTheChannelOfTheirPriority(CapturedOutput output) {
        int sent = reminderService.sendReminders();

        assertThat(sent).isEqualTo(3);
        assertThat(output).contains(
                "[SMS] An: anna | Hallo anna, Ihr Todo \"Bericht schreiben\" ist seit 3 Tag(en) überfällig.",
                "[MAIL smtp.htw-berlin.de] An: anna@htw-berlin.de | Betreff: Erinnerung: Folien lesen"
                        + " | Hallo anna, Ihr Todo \"Folien lesen\" ist seit 1 Tag(en) überfällig."
                        + " Beschreibung: Kapitel SOLID",
                "[KONSOLE] Hallo anna, Ihr Todo \"Aufräumen\" ist seit 2 Tag(en) überfällig.");
        assertThat(output).doesNotContain("\"Heute fällig\"", "\"Schon erledigt\"", "\"Ohne Datum\"",
                "\"Server prüfen\"");
    }

    @Test
    void sendReminders_CalledTwice_ShouldRemindEachTodoOnlyOnce() {
        assertThat(reminderService.sendReminders()).isEqualTo(3);
        assertThat(reminderService.sendReminders()).isZero();
    }

    // Verhalten bewusst geändert (Schritt DRY): Vorher zählte die Methode auch das heute fällige Todo
    // mit (5). Jetzt gilt überall dieselbe Regel Todo.isOverdue(): Fälligkeit vor heute, auch für Admins.
    @Test
    void countOverdueTodos_ShouldUseTheSameRuleAsTheReminders() {
        assertThat(reminderService.countOverdueTodos()).isEqualTo(4);
    }

    @Test
    void getOverdueTodos_ShouldNotChangeAnything() {
        assertThat(reminderService.getOverdueTodos()).hasSize(3);
        assertThat(reminderService.sendReminders()).isEqualTo(3);
    }
}
