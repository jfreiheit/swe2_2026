package htw.freiheit.uebung.reminder;

import htw.freiheit.uebung.entity.Todo;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * SRP: Ändert sich der Text einer Erinnerung, ändert sich nur diese Klasse.
 */
@Component
public class ReminderMessageFormatter {

    private final Clock clock;

    public ReminderMessageFormatter(Clock clock) {
        this.clock = clock;
    }

    public ReminderMessage format(Todo todo) {
        long days = ChronoUnit.DAYS.between(todo.getDueDate(), LocalDate.now(clock));
        String text = "Hallo " + todo.getCreator().getUsername() + ", Ihr Todo \"" + todo.getTitle()
                + "\" ist seit " + days + " Tag(en) überfällig.";
        if (todo.getDescription() != null && !todo.getDescription().isBlank()) {
            text = text + " Beschreibung: " + todo.getDescription();
        }
        return new ReminderMessage("Erinnerung: " + todo.getTitle(), text);
    }
}
