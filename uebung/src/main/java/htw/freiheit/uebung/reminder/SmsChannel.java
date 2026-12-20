package htw.freiheit.uebung.reminder;

import htw.freiheit.uebung.reminder.infra.SmsGateway;

import java.util.List;

public class SmsChannel implements NotificationChannel {

    private static final int MAX_LENGTH = 160;

    private final SmsGateway gateway = new SmsGateway();

    @Override
    public void send(String recipient, String subject, String text) {
        if (text.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Eine SMS darf höchstens " + MAX_LENGTH + " Zeichen lang sein");
        }
        gateway.sendSms(recipient, text);   // eine SMS hat keinen Betreff
    }

    @Override
    public void sendWithAttachment(String recipient, String subject, String text, byte[] attachment) {
        throw new UnsupportedOperationException("SMS unterstützt keine Anhänge");
    }

    @Override
    public List<String> readReplies(String recipient) {
        throw new UnsupportedOperationException("Antworten auf SMS werden nicht gelesen");
    }
}
