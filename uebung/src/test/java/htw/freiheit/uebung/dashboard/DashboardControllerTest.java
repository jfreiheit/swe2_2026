package htw.freiheit.uebung.dashboard;

import htw.freiheit.uebung.entity.Priority;
import htw.freiheit.uebung.entity.Role;
import htw.freiheit.uebung.entity.Todo;
import htw.freiheit.uebung.entity.User;
import htw.freiheit.uebung.repository.RoleRepository;
import htw.freiheit.uebung.repository.TodoRepository;
import htw.freiheit.uebung.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Jeder Test gehört zu einem Ticket aus Übung 11 und war vor der Korrektur rot. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@WithMockUser
class DashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TodoRepository todoRepository;

    private User anna;
    private final LocalDate today = LocalDate.now();

    @BeforeEach
    void setUp() {
        anna = createUser("anna");
    }

    private User createUser(String username) {
        Role role = roleRepository.findByName("USER").orElseGet(() -> roleRepository.save(new Role("USER")));
        User user = new User();
        user.setUsername(username);
        user.setPassword("geheim123");
        user.setEmail(username + "@htw-berlin.de");
        user.setRole(role);
        return userRepository.save(user);
    }

    private void saveTodo(User creator, String title, LocalDate dueDate, Priority priority) {
        todoRepository.save(Todo.builder(title, creator).dueDate(dueDate).priority(priority).build());
    }

    /** Ticket 1: GET /dashboard/anna liefert 404 „No static resource dashboard/anna.“ */
    @Test
    void dashboard_ShouldBeReachable() throws Exception {
        saveTodo(anna, "Bericht schreiben", today.minusDays(2), Priority.HIGH);
        saveTodo(anna, "Folien lesen", today.plusDays(3), Priority.LOW);

        mockMvc.perform(get("/dashboard/anna"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("anna"))
                .andExpect(jsonPath("$.openCount").value(2))
                .andExpect(jsonPath("$.overdueCount").value(1))
                .andExpect(jsonPath("$.next[*].title", contains("Bericht schreiben", "Folien lesen")));
    }

    /** Ticket 2: Sobald ein Todo kein Fälligkeitsdatum hat, liefert das Dashboard 500. */
    @Test
    void dashboard_WithTodoWithoutDueDate_ShouldListItLast() throws Exception {
        saveTodo(anna, "Irgendwann", null, Priority.LOW);
        saveTodo(anna, "Morgen", today.plusDays(1), Priority.MEDIUM);

        mockMvc.perform(get("/dashboard/anna"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.next[*].title", contains("Morgen", "Irgendwann")));
    }

    /** Ticket 3: ?priority=HIGH wird ignoriert, das Dashboard zeigt alle Prioritäten. */
    @Test
    void dashboard_WithPriority_ShouldShowOnlyThatPriority() throws Exception {
        saveTodo(anna, "Wichtig", today.plusDays(1), Priority.HIGH);
        saveTodo(anna, "Unwichtig", today.plusDays(2), Priority.LOW);

        mockMvc.perform(get("/dashboard/anna").param("priority", "HIGH"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openCount").value(1))
                .andExpect(jsonPath("$.next[*].title", contains("Wichtig")));
    }

    /** Ticket 4: Das Dashboard von anna zählt auch die Todos anderer Nutzer mit. */
    @Test
    void dashboard_ShouldOnlyContainTodosOfTheUser() throws Exception {
        User ben = createUser("ben");
        saveTodo(anna, "Annas Todo", today.plusDays(1), Priority.MEDIUM);
        saveTodo(ben, "Bens Todo", today.minusDays(1), Priority.MEDIUM);

        mockMvc.perform(get("/dashboard/anna"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openCount").value(1))
                .andExpect(jsonPath("$.overdueCount").value(0))
                .andExpect(jsonPath("$.next[*].title", contains("Annas Todo")));
    }

    @Test
    void dashboard_WithUnknownUser_ShouldReturnNotFound() throws Exception {
        mockMvc.perform(get("/dashboard/niemand"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Nutzer nicht gefunden: niemand"));
    }
}
