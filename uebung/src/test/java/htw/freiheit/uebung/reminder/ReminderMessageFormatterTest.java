package htw.freiheit.uebung.reminder;

import htw.freiheit.uebung.entity.Todo;
import htw.freiheit.uebung.entity.User;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Seit dem Schritt DIP ohne Spring und ohne Datenbank testbar: Die Uhr wird übergeben.
 */
class ReminderMessageFormatterTest {

    private final Clock fixedClock = Clock.fixed(
            LocalDate.of(2027, 1, 20).atStartOfDay(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault());
    private final ReminderMessageFormatter formatter = new ReminderMessageFormatter(fixedClock);

    @Test
    void format_ShouldCountDaysAgainstTheGivenClock() {
        User anna = new User();
        anna.setUsername("anna");
        Todo todo = Todo.builder("Übung 9 abgeben", anna).dueDate(LocalDate.of(2027, 1, 15)).build();

        ReminderMessage message = formatter.format(todo);

        assertThat(message.subject()).isEqualTo("Erinnerung: Übung 9 abgeben");
        assertThat(message.text()).isEqualTo("Hallo anna, Ihr Todo \"Übung 9 abgeben\" ist seit 5 Tag(en) überfällig.");
    }
}
