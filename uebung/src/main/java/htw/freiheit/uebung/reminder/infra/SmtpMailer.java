package htw.freiheit.uebung.reminder.infra;

/**
 * Simuliert einen Mailserver: Die Mail wird nur auf der Konsole ausgegeben.
 * Diese Klasse steht für eine fremde Bibliothek und wird nicht verändert.
 */
public class SmtpMailer {

    private final String host;

    public SmtpMailer(String host) {
        this.host = host;
    }

    public void sendMail(String to, String subject, String body) {
        System.out.println("[MAIL " + host + "] An: " + to + " | Betreff: " + subject + " | " + body);
    }
}
