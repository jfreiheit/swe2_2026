package htw.freiheit.uebung.service;

import htw.freiheit.uebung.entity.Role;
import htw.freiheit.uebung.entity.User;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    // Mock: neue Nutzer bekommen immer die Rolle USER und eine feste id
    public User registerUser(User user) {
        user.setId(1L);
        user.setRole(new Role(2L, "USER"));
        return user;
    }

    // Mock: liefert für jede id einen Beispielnutzer
    public User getUserById(Long id) {
        User user = new User();
        user.setId(id);
        user.setUsername("anna");
        user.setPassword("geheim123");
        user.setEmail("anna@htw-berlin.de");
        user.setRole(new Role(2L, "USER"));
        return user;
    }
}
