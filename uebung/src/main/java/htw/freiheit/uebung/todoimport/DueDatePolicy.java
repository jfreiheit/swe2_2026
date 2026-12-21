package htw.freiheit.uebung.todoimport;

import java.time.LocalDate;

/** Welche Fälligkeitsdaten ein Import akzeptiert. Ersetzt das Flag-Argument f im Code. */
public enum DueDatePolicy {

    FUTURE_ONLY {
        @Override
        boolean accepts(LocalDate dueDate, LocalDate today) {
            return dueDate == null || !dueDate.isBefore(today);
        }
    },

    ALLOW_PAST {
        @Override
        boolean accepts(LocalDate dueDate, LocalDate today) {
            return true;
        }
    };

    abstract boolean accepts(LocalDate dueDate, LocalDate today);
}
