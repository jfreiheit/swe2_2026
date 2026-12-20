package htw.freiheit.uebung.reminder.infra;

/**
 * Simuliert einen SMS-Dienst: Die SMS wird nur auf der Konsole ausgegeben.
 * Diese Klasse steht für eine fremde Bibliothek und wird nicht verändert.
 */
public class SmsGateway {

    public void sendSms(String recipient, String text) {
        System.out.println("[SMS] An: " + recipient + " | " + text);
    }
}
