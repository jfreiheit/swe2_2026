package htw.freiheit.uebung.service;

import htw.freiheit.uebung.dto.UserRequestDTO;
import htw.freiheit.uebung.dto.UserResponseDTO;
import htw.freiheit.uebung.entity.Role;
import htw.freiheit.uebung.entity.User;
import htw.freiheit.uebung.exception.AuthenticationFailedException;
import htw.freiheit.uebung.exception.ConflictException;
import htw.freiheit.uebung.exception.ResourceNotFoundException;
import htw.freiheit.uebung.repository.RoleRepository;
import htw.freiheit.uebung.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public UserService(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    public UserResponseDTO registerUser(UserRequestDTO request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new ConflictException("username bereits vergeben: " + request.username());
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("email bereits vergeben: " + request.email());
        }
        // Fehlt die Standardrolle, ist die Datenbank falsch eingerichtet: kein Fehler des Clients (-> 500)
        Role role = roleRepository.findByName(RoleService.DEFAULT_ROLE)
                .orElseThrow(() -> new IllegalStateException("Standardrolle fehlt: " + RoleService.DEFAULT_ROLE));

        User user = new User();
        user.setUsername(request.username());
        user.setPassword(request.password());
        user.setEmail(request.email());
        user.setRole(role);

        return toResponse(userRepository.save(user));
    }

    public UserResponseDTO getUserById(Long id) {
        return userRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    /**
     * Prüft Benutzername und Passwort. Ein unbekannter Benutzername und ein falsches Passwort
     * führen zur selben Exception, damit die Antwort nicht verrät, was falsch war.
     */
    public UserResponseDTO login(String username, String password) {
        return userRepository.findByUsername(username)
                .filter(user -> user.getPassword().equals(password))
                .map(this::toResponse)
                .orElseThrow(AuthenticationFailedException::new);
    }

    private UserResponseDTO toResponse(User user) {
        return new UserResponseDTO(user.getId(), user.getUsername(), user.getEmail(), user.getRole().getName());
    }
}
