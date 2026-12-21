package htw.freiheit.studi.service;

import htw.freiheit.studi.dto.StudentRequestDTO;
import htw.freiheit.studi.dto.StudentResponseDTO;
import htw.freiheit.studi.entity.Student;
import htw.freiheit.studi.exception.ConflictException;
import htw.freiheit.studi.exception.ResourceNotFoundException;
import htw.freiheit.studi.repository.StudentRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public List<StudentResponseDTO> findAll() {
        return studentRepository.findAll(Sort.by("nachname", "vorname")).stream()
                .map(StudentResponseDTO::from)
                .toList();
    }

    public StudentResponseDTO findById(Long id) {
        return StudentResponseDTO.from(getStudentOrThrow(id));
    }

    public StudentResponseDTO create(StudentRequestDTO request) {
        if (studentRepository.existsByMatrikelnummer(request.matrikelnummer())) {
            throw new ConflictException("matrikelnummer bereits vergeben: " + request.matrikelnummer());
        }
        Student student = new Student(request.vorname(), request.nachname(), request.matrikelnummer(),
                request.semester() == null ? 1 : request.semester());
        return StudentResponseDTO.from(studentRepository.save(student));
    }

    /**
     * Ändert nur die Felder, die im Request gesetzt sind (PATCH).
     */
    public StudentResponseDTO update(Long id, StudentRequestDTO request) {
        Student student = getStudentOrThrow(id);
        if (request.matrikelnummer() != null) {
            if (studentRepository.existsByMatrikelnummerAndIdNot(request.matrikelnummer(), id)) {
                throw new ConflictException("matrikelnummer bereits vergeben: " + request.matrikelnummer());
            }
            student.setMatrikelnummer(request.matrikelnummer());
        }
        if (request.vorname() != null) {
            student.setVorname(request.vorname());
        }
        if (request.nachname() != null) {
            student.setNachname(request.nachname());
        }
        if (request.semester() != null) {
            student.setSemester(request.semester());
        }
        return StudentResponseDTO.from(studentRepository.save(student));
    }

    public void delete(Long id) {
        studentRepository.delete(getStudentOrThrow(id));
    }

    private Student getStudentOrThrow(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", id));
    }
}
