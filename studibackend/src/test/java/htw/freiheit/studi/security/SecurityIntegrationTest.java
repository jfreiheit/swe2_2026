package htw.freiheit.studi.security;

import htw.freiheit.studi.entity.Role;
import htw.freiheit.studi.entity.Student;
import htw.freiheit.studi.entity.User;
import htw.freiheit.studi.repository.RoleRepository;
import htw.freiheit.studi.repository.StudentRepository;
import htw.freiheit.studi.repository.UserRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Prüft Login und Zugriffsregeln mit echten Tokens, so wie das Frontend sie schickt.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SecurityIntegrationTest {

    private static final String STUDENT_JSON = """
            {"vorname": "Maria", "nachname": "Schmidt", "matrikelnummer": "s0599999", "semester": 3}
            """;

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        saveUser("anna", "geheim123", "USER");
        studentRepository.save(new Student("Jonas", "Müller", "s0599998", 1));
    }

    @Test
    void login_WithValidCredentials_ShouldReturnTokenWithRole() throws Exception {
        MvcTestResult result = mvc.post().uri("/user/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"username": "anna", "password": "geheim123"}
                        """)
                .exchange();

        assertThat(result).hasStatusOk();
        assertThat(result).bodyJson().extractingPath("$.username").isEqualTo("anna");
        assertThat(result).bodyJson().extractingPath("$.email").isEqualTo("anna@htw-berlin.de");
        String token = JsonPath.read(
                result.getResponse().getContentAsString(), "$.token");
        assertThat(jwtUtil.getClaims(token).get(JwtUtil.ROLE_CLAIM, String.class)).isEqualTo("USER");
    }

    @Test
    void login_WithWrongPassword_ShouldReturn401() {
        assertThat(mvc.post().uri("/user/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"username": "anna", "password": "falsch"}
                        """))
                .hasStatus(HttpStatus.UNAUTHORIZED)
                .bodyJson().extractingPath("$.detail").isEqualTo("Ungültige Zugangsdaten");
    }

    @Test
    void login_WithUnknownUser_ShouldReturn401() {
        assertThat(mvc.post().uri("/user/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"username": "niemand", "password": "geheim123"}
                        """))
                .hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void health_WithoutToken_ShouldBeUp() {
        assertThat(mvc.get().uri("/actuator/health"))
                .hasStatusOk()
                .bodyJson().extractingPath("$.status").isEqualTo("UP");
    }

    @Test
    void getStudents_WithoutToken_ShouldReturn401() {
        assertThat(mvc.get().uri("/student")).hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void getStudents_WithInvalidToken_ShouldReturn401() {
        assertThat(mvc.get().uri("/student").header(HttpHeaders.AUTHORIZATION, "Bearer kaputt"))
                .hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void getStudents_AsUser_ShouldReturnList() {
        assertThat(mvc.get().uri("/student").header(HttpHeaders.AUTHORIZATION, bearer("USER")))
                .hasStatusOk()
                .bodyJson().extractingPath("$[0].matrikelnummer").isEqualTo("s0599998");
    }

    @Test
    void createStudent_AsUser_ShouldReturn403() {
        assertThat(mvc.post().uri("/student")
                .header(HttpHeaders.AUTHORIZATION, bearer("USER"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(STUDENT_JSON))
                .hasStatus(HttpStatus.FORBIDDEN);
    }

    @Test
    void createStudent_AsAdmin_ShouldReturn201WithLocation() {
        MvcTestResult result = mvc.post().uri("/student")
                .header(HttpHeaders.AUTHORIZATION, bearer("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(STUDENT_JSON)
                .exchange();

        assertThat(result).hasStatus(HttpStatus.CREATED);
        assertThat(result).headers().containsHeader(HttpHeaders.LOCATION);
    }

    @Test
    void createStudent_WithInvalidData_ShouldReturn400WithFieldErrors() {
        assertThat(mvc.post().uri("/student")
                .header(HttpHeaders.AUTHORIZATION, bearer("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"vorname": "Maria", "matrikelnummer": "x", "semester": -3}
                        """))
                .hasStatus(HttpStatus.BAD_REQUEST)
                .bodyJson().extractingPath("$.errors")
                .asMap().containsOnlyKeys("nachname", "matrikelnummer", "semester");
    }

    @Test
    void updateStudent_WithEmptyBody_ShouldKeepValues() {
        Long id = studentRepository.findAll().getFirst().getId();
        assertThat(mvc.patch().uri("/student/{id}", id)
                .header(HttpHeaders.AUTHORIZATION, bearer("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .hasStatusOk()
                .bodyJson().extractingPath("$.nachname").isEqualTo("Müller");
    }

    @Test
    void login_WithTooLongPassword_ShouldReturn400() {
        assertThat(mvc.post().uri("/user/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\": \"anna\", \"password\": \"" + "x".repeat(100) + "\"}"))
                .hasStatus(HttpStatus.BAD_REQUEST);
    }

    @Test
    void getUsers_AsUser_ShouldReturn403() {
        assertThat(mvc.get().uri("/user").header(HttpHeaders.AUTHORIZATION, bearer("USER")))
                .hasStatus(HttpStatus.FORBIDDEN);
    }

    @Test
    void preflight_FromFrontendOrigin_ShouldBeAllowed() {
        assertThat(mvc.options().uri("/student")
                .header(HttpHeaders.ORIGIN, "http://localhost:4200")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "PATCH")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "Authorization"))
                .hasStatusOk()
                .headers().hasValue(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:4200");
    }

    @Test
    void preflight_FromOtherOrigin_ShouldBeRejected() {
        assertThat(mvc.options().uri("/student")
                .header(HttpHeaders.ORIGIN, "http://boese.example")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
                .hasStatus(HttpStatus.FORBIDDEN);
    }

    private String bearer(String role) {
        return "Bearer " + jwtUtil.generateToken("anna", role);
    }

    private void saveUser(String username, String password, String roleName) {
        Role role = roleRepository.findByName(roleName).orElseThrow();
        User user = new User();
        user.setUsername(username);
        user.setEmail(username + "@htw-berlin.de");
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        userRepository.save(user);
    }
}
