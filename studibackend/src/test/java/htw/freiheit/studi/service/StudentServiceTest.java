package htw.freiheit.studi.service;

import htw.freiheit.studi.dto.StudentRequestDTO;
import htw.freiheit.studi.dto.StudentResponseDTO;
import htw.freiheit.studi.entity.Student;
import htw.freiheit.studi.exception.ConflictException;
import htw.freiheit.studi.exception.ResourceNotFoundException;
import htw.freiheit.studi.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    @Test
    void update_WithOnlySemester_ShouldKeepOtherFields() {
        Student maria = new Student("Maria", "Schmidt", "s0590001", 3);
        maria.setId(1L);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(maria));
        when(studentRepository.save(any(Student.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StudentResponseDTO result = studentService.update(1L, new StudentRequestDTO(null, null, null, 4));

        assertThat(result).isEqualTo(new StudentResponseDTO(1L, "Maria", "Schmidt", "s0590001", 4));
    }

    @Test
    void update_WithTakenMatrikelnummer_ShouldThrowConflict() {
        Student maria = new Student("Maria", "Schmidt", "s0590001", 3);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(maria));
        when(studentRepository.existsByMatrikelnummerAndIdNot("s0590002", 1L)).thenReturn(true);

        assertThatThrownBy(() -> studentService.update(1L, new StudentRequestDTO(null, null, "s0590002", null)))
                .isInstanceOf(ConflictException.class);
        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    void create_WithTakenMatrikelnummer_ShouldThrowConflict() {
        when(studentRepository.existsByMatrikelnummer("s0590001")).thenReturn(true);

        assertThatThrownBy(() -> studentService.create(new StudentRequestDTO("A", "B", "s0590001", 1)))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void delete_WhenStudentDoesNotExist_ShouldThrowNotFound() {
        when(studentRepository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.delete(42L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Student nicht gefunden: 42");
    }
}
