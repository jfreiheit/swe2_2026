package htw.freiheit.uebung.controller;

import htw.freiheit.uebung.config.SecurityConfig;
import htw.freiheit.uebung.dto.UserRequestDTO;
import htw.freiheit.uebung.dto.UserResponseDTO;
import htw.freiheit.uebung.exception.AuthenticationFailedException;
import htw.freiheit.uebung.exception.ResourceNotFoundException;
import htw.freiheit.uebung.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;

@WebMvcTest(UserController.class)
@Import(SecurityConfig.class)  // dieselben Regeln wie in der laufenden Anwendung
class UserControllerWebMvcTest {

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private UserService userService;

    private final UserResponseDTO anna =
            new UserResponseDTO(1L, "anna", "anna@htw-berlin.de", "USER");

    @Test
    void registerUser_WithValidJson_ShouldReturnCreated() {
        when(userService.registerUser(any(UserRequestDTO.class))).thenReturn(anna);

        String json = """
                {
                  "username": "anna",
                  "password": "geheim123",
                  "email": "anna@htw-berlin.de"
                }
                """;

        assertThat(mvc.post().uri("/user").contentType(MediaType.APPLICATION_JSON).content(json))
                .hasStatus(HttpStatus.CREATED)
                .bodyJson()
                .doesNotHavePath("$.password")
                .extractingPath("$.username").isEqualTo("anna");

        verify(userService).registerUser(new UserRequestDTO("anna", "geheim123", "anna@htw-berlin.de"));
    }

    @Test
    void registerUser_WithInvalidJson_ShouldReturnBadRequest() {
        String json = """
                {
                  "username": "a b",
                  "password": "kurz",
                  "email": "keine-mail"
                }
                """;

        assertThat(mvc.post().uri("/user").contentType(MediaType.APPLICATION_JSON).content(json))
                .hasStatus(HttpStatus.BAD_REQUEST)
                .bodyJson()
                .hasPath("$.errors.username")
                .hasPath("$.errors.password")
                .hasPath("$.errors.email");

        verify(userService, never()).registerUser(any());
    }

    @Test
    @WithMockUser
    void getUserById_WhenUserExists_ShouldReturnUser() {
        when(userService.getUserById(1L)).thenReturn(anna);

        assertThat(mvc.get().uri("/user/{id}", 1))
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.role").isEqualTo("USER");
    }

    @Test
    @WithMockUser
    void getUserById_WhenUserDoesNotExist_ShouldReturnNotFound() {
        when(userService.getUserById(42L)).thenThrow(new ResourceNotFoundException("User", 42L));

        assertThat(mvc.get().uri("/user/{id}", 42))
                .hasStatus(HttpStatus.NOT_FOUND)
                .bodyJson()
                .extractingPath("$.title").isEqualTo("Ressource nicht gefunden");
    }

    @Test
    void login_WhenAuthenticationFails_ShouldReturnUnauthorized() {
        when(userService.login(anyString(), anyString())).thenThrow(new AuthenticationFailedException());

        String json = """
                { "username": "anna", "password": "falsch123" }
                """;

        assertThat(mvc.post().uri("/login").contentType(MediaType.APPLICATION_JSON).content(json))
                .hasStatus(HttpStatus.UNAUTHORIZED)
                .bodyJson()
                .extractingPath("$.title").isEqualTo("Anmeldung fehlgeschlagen");
    }

    @Test
    void getUserById_WithoutAuthentication_ShouldReturnUnauthorized() {
        assertThat(mvc.get().uri("/user/{id}", 1))
                .hasStatus(HttpStatus.UNAUTHORIZED)
                .hasContentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson()
                .extractingPath("$.title").isEqualTo("Nicht angemeldet");

        verify(userService, never()).getUserById(any());
    }

    @Test
    void getUserById_WithWrongCredentials_ShouldReturnProblemDetail() {
        assertThat(mvc.get().uri("/user/{id}", 1).with(httpBasic("user", "falsch")))
                .hasStatus(HttpStatus.UNAUTHORIZED)
                .hasContentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson()
                .extractingPath("$.instance").isEqualTo("/user/1");

        verify(userService, never()).getUserById(any());
    }
}
