package htw.freiheit.uebung.controller;

import htw.freiheit.uebung.entity.Role;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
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

    @Test
    void createTodo_ShouldReturnCreatedWithLocationOfNewTodo() throws Exception {
        mockMvc.perform(post("/todo").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"Kapitel REST lesen\", \"creatorId\": " + anna.getId() + "}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location",
                        "http://localhost/todo/" + todoRepository.findAll().getFirst().getId()));
    }
}
