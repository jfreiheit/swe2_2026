package htw.freiheit.uebung.todoimport;

import htw.freiheit.uebung.entity.Priority;
import htw.freiheit.uebung.entity.Role;
import htw.freiheit.uebung.entity.Todo;
import htw.freiheit.uebung.entity.User;
import htw.freiheit.uebung.repository.RoleRepository;
import htw.freiheit.uebung.repository.TodoRepository;
import htw.freiheit.uebung.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Charakterisierungstest für POST /todo/import. Er hielt das Verhalten VOR dem Umbau fest, auch die
 * Fehler, und blieb beim Refactoring unverändert grün. Die Fehler wurden danach in fix-Commits behoben.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@WithMockUser
class TodoImportCharacterizationTest {

    private static final String HEADER = "title;creator;dueDate;priority\n";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TodoRepository todoRepository;

    @BeforeEach
    void setUp() {
        Role role = roleRepository.findByName("USER").orElseGet(() -> roleRepository.save(new Role("USER")));
        User anna = new User();
        anna.setUsername("anna");
        anna.setPassword("geheim123");
        anna.setEmail("anna@htw-berlin.de");
        anna.setRole(role);
        userRepository.save(anna);
    }

    private ResultActions importCsv(String csv, String... params) throws Exception {
        var request = post("/todo/import").contentType(MediaType.TEXT_PLAIN).content(csv);
        for (int i = 0; i < params.length; i += 2) {
            request.param(params[i], params[i + 1]);
        }
        return mockMvc.perform(request);
    }

    private String exampleCsv() throws Exception {
        return new ClassPathResource("import/todos.csv").getContentAsString(StandardCharsets.UTF_8);
    }

    private Todo savedTodo(String title) {
        return todoRepository.findAll().stream()
                .filter(todo -> todo.getTitle().equals(title))
                .findFirst().orElseThrow();
    }

    @Test
    void importCsv_WithExampleFile_ShouldImportValidLinesAndReportTheOthers() throws Exception {
        importCsv(exampleCsv())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imported").value(2))
                .andExpect(jsonPath("$.errors", contains(
                        "Zeile 4: Titel zu kurz",
                        "Zeile 5: Nutzer niemand unbekannt",
                        "Zeile 6: Datum liegt in der Vergangenheit")));

        Todo exercise = savedTodo("Übung 10 bearbeiten");
        assertThat(exercise.getDueDate()).isEqualTo(LocalDate.of(2099, 1, 15));
        assertThat(exercise.getPriority()).isEqualTo(Priority.HIGH);
        Todo slides = savedTodo("Folien lesen");
        assertThat(slides.getDueDate()).isNull();
        assertThat(slides.getPriority()).isEqualTo(Priority.LOW);
    }

    @Test
    void importCsv_WithF_ShouldAlsoImportPastDueDates() throws Exception {
        importCsv(exampleCsv(), "f", "true")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imported").value(3))
                .andExpect(jsonPath("$.errors", contains(
                        "Zeile 4: Titel zu kurz",
                        "Zeile 5: Nutzer niemand unbekannt")));

        assertThat(savedTodo("Alte Aufgabe").getDueDate()).isEqualTo(LocalDate.of(2020, 1, 1));
    }

    @Test
    void importCsv_WithEmptyBody_ShouldImportNothing() throws Exception {
        importCsv(HEADER)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imported").value(0))
                .andExpect(jsonPath("$.errors", empty()));
    }

    // Die folgenden Tests hielten zunächst Fehler fest. Nach dem Refactoring wurden sie
    // in eigenen fix-Commits auf das gewünschte Verhalten geändert.

    @Test
    void importCsv_WithWindowsLineEndings_ShouldKeepThePriority() throws Exception {
        importCsv(exampleCsv().replace("\n", "\r\n"))
                .andExpect(jsonPath("$.imported").value(2));

        assertThat(savedTodo("Übung 10 bearbeiten").getPriority()).isEqualTo(Priority.HIGH);
        assertThat(savedTodo("Folien lesen").getPriority()).isEqualTo(Priority.LOW);
    }

    @Test
    void importCsv_WithMissingColumn_ShouldReportTheLine() throws Exception {
        importCsv(HEADER + "Nur ein Titel\nFolien lesen;anna\n")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imported").value(1))
                .andExpect(jsonPath("$.errors", contains(
                        "Zeile 2: zu wenige Spalten, erwartet title;creator;dueDate;priority")));
    }

    @Test
    void importCsv_WithInvalidDate_ShouldReportTheLine() throws Exception {
        importCsv(HEADER + "Termin;anna;15.01.2099;2\n")
                .andExpect(jsonPath("$.imported").value(0))
                .andExpect(jsonPath("$.errors", contains(
                        "Zeile 2: ungültiges Datum 15.01.2099, erwartet JJJJ-MM-TT")));
    }

    @Test
    void importCsv_WithInvalidPriority_ShouldReportTheLine() throws Exception {
        importCsv(HEADER + "Wichtig;anna;;hoch\n")
                .andExpect(jsonPath("$.imported").value(0))
                .andExpect(jsonPath("$.errors", contains(
                        "Zeile 2: ungültige Priorität hoch, erlaubt sind 1, 2 oder 3")));
    }

    @Test
    void importCsv_WithTitleLongerThan100_ShouldReportTheLine() throws Exception {
        String longTitle = "x".repeat(101);
        importCsv(HEADER + longTitle + ";anna;;2\n" + "x".repeat(100) + ";anna;;2\n")
                .andExpect(jsonPath("$.imported").value(1))
                .andExpect(jsonPath("$.errors", contains("Zeile 2: Titel zu lang")));
    }
}
