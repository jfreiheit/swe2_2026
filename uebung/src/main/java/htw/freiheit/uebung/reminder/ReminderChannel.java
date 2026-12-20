package htw.freiheit.uebung.reminder;

import htw.freiheit.uebung.entity.Priority;
import htw.freiheit.uebung.entity.User;

/**
 * Ein Kanal, über den Erinnerungen verschickt werden (ISP: nur das, was der TodoReminderService braucht).
 *
 * <p>Vertrag (LSP): {@code send} akzeptiert jede Nachricht, unabhängig von ihrer Länge. Ein Kanal mit
 * technischen Grenzen (z.B. SMS) muss die Nachricht selbst anpassen und darf keine Exception werfen.
 */
public interface ReminderChannel {

    /** Die Priorität, für deren Todos dieser Kanal zuständig ist (OCP: ein neuer Kanal ist eine neue Klasse). */
    Priority priority();

    void send(User recipient, ReminderMessage message);
}
