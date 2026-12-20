package htw.freiheit.uebung.controller;

import htw.freiheit.uebung.dto.RoleRequestDTO;
import htw.freiheit.uebung.dto.RoleResponseDTO;
import htw.freiheit.uebung.exception.ConflictException;
import htw.freiheit.uebung.service.RoleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebMvcTest(RoleController.class)
class RoleControllerWebMvcTest {

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private RoleService roleService;

    @Test
    void createRole_WithValidName_ShouldReturnCreated() {
        when(roleService.createRole(new RoleRequestDTO("TUTOR"))).thenReturn(new RoleResponseDTO(3L, "TUTOR"));

        assertThat(mvc.post().uri("/role").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"TUTOR\"}"))
                .hasStatus(HttpStatus.CREATED)
                .bodyJson()
                .extractingPath("$.id").isEqualTo(3);
    }

    @Test
    void createRole_WithLowercaseLetters_ShouldReturnBadRequest() {
        assertThat(mvc.post().uri("/role").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Tutor\"}"))
                .hasStatus(HttpStatus.BAD_REQUEST)
                .bodyJson()
                .extractingPath("$.errors.name[0]").isEqualTo("Rollenname darf nur Großbuchstaben enthalten");

        verify(roleService, never()).createRole(any());
    }

    @Test
    void createRole_WithExistingName_ShouldReturnConflict() {
        when(roleService.createRole(any())).thenThrow(new ConflictException("Rolle existiert bereits: ADMIN"));

        assertThat(mvc.post().uri("/role").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"ADMIN\"}"))
                .hasStatus(HttpStatus.CONFLICT);
    }

    @Test
    void getAllRoles_ShouldReturnAllRoles() {
        when(roleService.getAllRoles()).thenReturn(List.of(new RoleResponseDTO(1L, "ADMIN"), new RoleResponseDTO(2L, "USER")));

        assertThat(mvc.get().uri("/role"))
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$[1].name").isEqualTo("USER");
    }
}
