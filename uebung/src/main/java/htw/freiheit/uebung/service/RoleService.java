package htw.freiheit.uebung.service;

import htw.freiheit.uebung.entity.Role;
import htw.freiheit.uebung.exception.ConflictException;
import htw.freiheit.uebung.repository.RoleRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoleService {

    /** Name der Rolle, die jeder neu registrierte Nutzer bekommt. */
    public static final String DEFAULT_ROLE = "USER";

    private final RoleRepository roleRepository;

    public RoleService(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    public Role createRole(Role role) {
        if (roleRepository.existsByName(role.getName())) {
            throw new ConflictException("Rolle existiert bereits: " + role.getName());
        }
        return roleRepository.save(role);
    }

    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }
}
