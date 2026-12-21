package htw.freiheit.uebung.controller;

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
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@WithMockUser
class TodoControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TodoRepository todoRepository;

    private User anna;

    @BeforeEach
    void setUp() {
        Role role = roleRepository.findByName("USER").orElseGet(() -> roleRepository.save(new Role("USER")));
        anna = new User();
        anna.setUsername("anna");
        anna.setPassword("geheim123");
        anna.setEmail("anna@htw-berlin.de");
        anna.setRole(role);
        userRepository.save(anna);
    }

    private void saveTodo(String title, Priority priority, boolean done) {
        todoRepository.save(Todo.builder(title, anna).priority(priority).done(done).build());
    }

    @Test
    void getTodos_ShouldReturnFirstPageWithMetadata() throws Exception {
        for (int i = 1; i <= 5; i++) {
            saveTodo("Todo " + i, Priority.MEDIUM, false);
        }

        mockMvc.perform(get("/todo").param("size", "2").param("sort", "title,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].title", contains("Todo 5", "Todo 4")))
                .andExpect(jsonPath("$.page.size").value(2))
                .andExpect(jsonPath("$.page.number").value(0))
                .andExpect(jsonPath("$.page.totalElements").value(5))
                .andExpect(jsonPath("$.page.totalPages").value(3));
    }

    @Test
    void getTodos_WithFilters_ShouldReturnOnlyMatchingTodos() throws Exception {
        saveTodo("offen und wichtig", Priority.HIGH, false);
        saveTodo("erledigt und wichtig", Priority.HIGH, true);
        saveTodo("offen und unwichtig", Priority.LOW, false);

        mockMvc.perform(get("/todo").param("done", "false").param("priority", "HIGH"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].title", contains("offen und wichtig")));
        mockMvc.perform(get("/todo").param("done", "false"))
                .andExpect(jsonPath("$.page.totalElements").value(2));
    }

    @Test
    void getTodos_WithTooLargePageSize_ShouldBeLimitedTo100() throws Exception {
        mockMvc.perform(get("/todo").param("size", "5000"))
                .andExpect(jsonPath("$.page.size").value(100));
    }

    @Test
    void getTodos_WithUnknownOrForbiddenSortField_ShouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/todo").param("sort", "passwort"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(
                        "Nach passwort kann nicht sortiert werden. Erlaubt: id, title, dueDate, priority, done"));
        mockMvc.perform(get("/todo").param("sort", "creator.password"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createTodo_ShouldReturnCreatedWithLocationOfNewTodo() throws Exception {
        mockMvc.perform(post("/todo").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"Kapitel REST lesen\", \"creatorId\": " + anna.getId() + "}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location",
                        "http://localhost/todo/" + todoRepository.findAll().getFirst().getId()));
    }
}
