package htw.freiheit.uebung.reminder;

/**
 * Inhalt einer Erinnerung, unabhängig vom Kanal.
 */
public record ReminderMessage(String subject, String text) {
}
