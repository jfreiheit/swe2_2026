package htw.freiheit.uebung.service;

import htw.freiheit.uebung.entity.Role;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoleService {

    // Mock: gibt die übergebene Rolle mit einer festen id zurück, speichert aber nichts
    public Role createRole(Role role) {
        role.setId(3L);
        return role;
    }

    // Mock: immer dieselben beiden Rollen
    public List<Role> getAllRoles() {
        return List.of(new Role(1L, "ADMIN"), new Role(2L, "USER"));
    }
}
