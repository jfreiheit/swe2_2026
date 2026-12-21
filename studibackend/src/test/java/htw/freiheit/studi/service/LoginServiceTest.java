package htw.freiheit.studi.service;

import htw.freiheit.studi.dto.LoginRequestDTO;
import htw.freiheit.studi.exception.InvalidCredentialsException;
import htw.freiheit.studi.repository.UserRepository;
import htw.freiheit.studi.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LoginServiceTest {

    @Test
    void login_WithUnknownUser_ShouldStillCheckPassword() {
        // Arrange: echter BCrypt-Encoder als Spy, damit wir sehen, ob matches() aufgerufen wird
        UserRepository userRepository = mock(UserRepository.class);
        PasswordEncoder passwordEncoder = spy(new BCryptPasswordEncoder());
        LoginService loginService = new LoginService(userRepository, passwordEncoder, mock(JwtUtil.class));
        when(userRepository.findByUsername("niemand")).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> loginService.login(new LoginRequestDTO("niemand", "geheim123")))
                .isInstanceOf(InvalidCredentialsException.class);
        // Auch fuer unbekannte Nutzer wird BCrypt gerechnet: gleiche Antwortzeit
        verify(passwordEncoder).matches(eq("geheim123"), anyString());
    }
}
