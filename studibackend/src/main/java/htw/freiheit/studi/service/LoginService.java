package htw.freiheit.studi.service;

import htw.freiheit.studi.dto.LoginRequestDTO;
import htw.freiheit.studi.dto.LoginResponseDTO;
import htw.freiheit.studi.entity.User;
import htw.freiheit.studi.exception.InvalidCredentialsException;
import htw.freiheit.studi.repository.UserRepository;
import htw.freiheit.studi.security.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class LoginService {

    private static final Logger LOG = LoggerFactory.getLogger(LoginService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    // Hash eines zufaelligen Passworts. Gibt es den Nutzernamen nicht, wird das Passwort trotzdem
    // einmal mit BCrypt geprueft, damit die Antwortzeit nicht verraet, ob ein Nutzername existiert.
    private final String dummyHash;

    public LoginService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.dummyHash = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    public LoginResponseDTO login(LoginRequestDTO request) {
        Optional<User> user = userRepository.findByUsername(request.username());
        String hash = user.map(User::getPassword).orElse(dummyHash);
        boolean passwordMatches = request.password() != null && passwordEncoder.matches(request.password(), hash);

        if (user.isEmpty() || !passwordMatches) {
            // Kein Passwort ins Log; Zeilenumbrueche entfernen, damit niemand Logzeilen faelschen kann
            LOG.warn("Login fehlgeschlagen fuer Nutzername '{}'", sanitize(request.username()));
            throw new InvalidCredentialsException();
        }

        User found = user.get();
        String token = jwtUtil.generateToken(found.getUsername(), found.getRole().getName());
        return new LoginResponseDTO(token, found.getUsername(), found.getEmail(), "Login erfolgreich");
    }

    private static String sanitize(String value) {
        return value == null ? null : value.replaceAll("[\\r\\n]", "_");
    }
}
