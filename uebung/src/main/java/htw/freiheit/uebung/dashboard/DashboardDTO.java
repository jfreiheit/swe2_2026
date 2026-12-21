package htw.freiheit.uebung.dashboard;

import htw.freiheit.uebung.dto.TodoResponseDTO;

import java.util.List;

/** Überblick für einen Nutzer: offene und überfällige Todos, dazu die nächsten fälligen. */
public record DashboardDTO(String username, int openCount, long overdueCount, List<TodoResponseDTO> next) {
}
