package htw.freiheit.uebung.reminder;

import htw.freiheit.uebung.repository.TodoRepository;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

class TodoReminderServiceFailFastTest {

    @Test
    void constructor_WithoutChannelForEveryPriority_ShouldFailImmediately() {
        List<ReminderChannel> onlyConsole = List.of(new ConsoleChannel());

        assertThatThrownBy(() -> new TodoReminderService(mock(TodoRepository.class),
                new ReminderMessageFormatter(Clock.systemDefaultZone()), onlyConsole, Clock.systemDefaultZone()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageStartingWith("Kein Kanal für Priorität");
    }
}
