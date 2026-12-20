package htw.freiheit.uebung.service;

import htw.freiheit.uebung.dto.RoleRequestDTO;
import htw.freiheit.uebung.dto.RoleResponseDTO;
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

    public RoleResponseDTO createRole(RoleRequestDTO request) {
        if (roleRepository.existsByName(request.name())) {
            throw new ConflictException("Rolle existiert bereits: " + request.name());
        }
        return toResponse(roleRepository.save(new Role(request.name())));
    }

    public List<RoleResponseDTO> getAllRoles() {
        return roleRepository.findAll().stream().map(this::toResponse).toList();
    }

    private RoleResponseDTO toResponse(Role role) {
        return new RoleResponseDTO(role.getId(), role.getName());
    }
}
