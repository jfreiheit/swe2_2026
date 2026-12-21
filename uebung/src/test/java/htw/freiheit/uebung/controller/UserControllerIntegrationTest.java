package htw.freiheit.uebung.controller;

import com.jayway.jsonpath.JsonPath;
import htw.freiheit.uebung.dto.LoginRequestDTO;
import htw.freiheit.uebung.dto.UserRequestDTO;
import htw.freiheit.uebung.entity.Role;
import htw.freiheit.uebung.repository.RoleRepository;
import htw.freiheit.uebung.repository.UserRepository;
import htw.freiheit.uebung.service.RoleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import static htw.freiheit.uebung.controller.UserTestData.aUser;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class UserControllerIntegrationTest {

    private final MockMvc mockMvc;
    private final JsonMapper jsonMapper;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    @Autowired
    UserControllerIntegrationTest(MockMvc mockMvc, JsonMapper jsonMapper,
                                  UserRepository userRepository, RoleRepository roleRepository) {
        this.mockMvc = mockMvc;
        this.jsonMapper = jsonMapper;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    @BeforeEach
    void setUp() {
        // Die Standardrolle muss existieren, sonst scheitert jede Registrierung.
        if (!roleRepository.existsByName(RoleService.DEFAULT_ROLE)) {
            roleRepository.save(new Role(RoleService.DEFAULT_ROLE));
        }
    }

    private ResultActions postUser(UserRequestDTO request) throws Exception {
        return mockMvc.perform(post("/user")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request)));
    }

    private ResultActions postLogin(LoginRequestDTO request) throws Exception {
        return mockMvc.perform(post("/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request)));
    }

    @Test
    void registerUser_WithValidData_ShouldReturnCreated() throws Exception {
        postUser(aUser().build())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.username", is("anna")))
                .andExpect(jsonPath("$.email", is("anna@htw-berlin.de")))
                .andExpect(jsonPath("$.role", is("USER")))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(header().string("Location",
                        "http://localhost/user/" + userRepository.findAll().getFirst().getId()));

        assertThat(userRepository.count()).isEqualTo(1);
    }

    @Test
    void registerUser_WithExistingUsername_ShouldReturnConflict() throws Exception {
        postUser(aUser().build())
                .andExpect(status().isCreated());

        postUser(aUser().withEmail("andere@htw-berlin.de").build())
                .andExpect(status().isConflict());
    }

    @Test
    void registerUser_WithExistingEmail_ShouldReturnConflict() throws Exception {
        postUser(aUser().build())
                .andExpect(status().isCreated());

        postUser(aUser().withUsername("bert").build())
                .andExpect(status().isConflict());
    }

    @Test
    void registerUser_WithInvalidData_ShouldReturnBadRequest() throws Exception {
        postUser(aUser().withEmail("keine-mail").build())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists());

        assertThat(userRepository.count()).isZero();
    }

    @Test
    @WithMockUser  // GET /user/{id} verlangt seit Übung 8b eine Anmeldung
    void getUserById_WithExistingId_ShouldReturnUser() throws Exception {
        MvcResult result = postUser(aUser().build())
                .andExpect(status().isCreated())
                .andReturn();
        Integer id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(get("/user/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username", is("anna")));
    }

    @Test
    @WithMockUser
    void getUserById_WithUnknownId_ShouldReturnNotFound() throws Exception {
        mockMvc.perform(get("/user/{id}", 999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title", is("Ressource nicht gefunden")));
    }

    @Test
    void login_WithValidCredentials_ShouldReturnOk() throws Exception {
        postUser(aUser().build())
                .andExpect(status().isCreated());

        postLogin(new LoginRequestDTO("anna", "geheim123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username", is("anna")))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void login_WithWrongPassword_ShouldReturnUnauthorized() throws Exception {
        postUser(aUser().build())
                .andExpect(status().isCreated());

        postLogin(new LoginRequestDTO("anna", "falsch123"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title", is("Anmeldung fehlgeschlagen")));
    }
}
