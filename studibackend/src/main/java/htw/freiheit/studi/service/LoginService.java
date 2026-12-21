package htw.freiheit.studi.service;

import htw.freiheit.studi.dto.LoginRequestDTO;
import htw.freiheit.studi.dto.LoginResponseDTO;
import htw.freiheit.studi.entity.User;
import htw.freiheit.studi.exception.InvalidCredentialsException;
import htw.freiheit.studi.repository.UserRepository;
import htw.freiheit.studi.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class LoginService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public LoginService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public LoginResponseDTO login(LoginRequestDTO request) {
        User user = userRepository.findByUsername(request.username())
                .filter(found -> request.password() != null
                        && passwordEncoder.matches(request.password(), found.getPassword()))
                .orElseThrow(InvalidCredentialsException::new);
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().getName());
        return new LoginResponseDTO(token, user.getUsername(), user.getEmail(), "Login erfolgreich");
    }
}
