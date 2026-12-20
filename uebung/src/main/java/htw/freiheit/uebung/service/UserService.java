package htw.freiheit.uebung.service;

import htw.freiheit.uebung.dto.UserRequestDTO;
import htw.freiheit.uebung.dto.UserResponseDTO;
import htw.freiheit.uebung.entity.Role;
import htw.freiheit.uebung.entity.User;
import htw.freiheit.uebung.repository.RoleRepository;
import htw.freiheit.uebung.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public UserService(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    public UserResponseDTO registerUser(UserRequestDTO request) {
        // orElseThrow() ohne Argument wirft eine NoSuchElementException, wenn die Rolle fehlt.
        // Darum kümmern wir uns in Übung 4a.
        Role role = roleRepository.findByName(RoleService.DEFAULT_ROLE).orElseThrow();

        User user = new User();
        user.setUsername(request.username());
        user.setPassword(request.password());
        user.setEmail(request.email());
        user.setRole(role);

        return toResponse(userRepository.save(user));
    }

    public Optional<UserResponseDTO> getUserById(Long id) {
        return userRepository.findById(id).map(this::toResponse);
    }

    /**
     * Prüft Benutzername und Passwort. Ein unbekannter Benutzername und ein falsches Passwort
     * führen zum selben Ergebnis (leeres Optional), damit die Antwort nicht verrät, was falsch war.
     */
    public Optional<UserResponseDTO> login(String username, String password) {
        return userRepository.findByUsername(username)
                .filter(user -> user.getPassword().equals(password))
                .map(this::toResponse);
    }

    private UserResponseDTO toResponse(User user) {
        return new UserResponseDTO(user.getId(), user.getUsername(), user.getEmail(), user.getRole().getName());
    }
}
