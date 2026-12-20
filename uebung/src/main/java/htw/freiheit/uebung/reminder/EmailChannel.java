package htw.freiheit.uebung.reminder;

import htw.freiheit.uebung.reminder.infra.SmtpMailer;

import java.util.List;

public class EmailChannel implements NotificationChannel {

    private final SmtpMailer mailer = new SmtpMailer("smtp.htw-berlin.de");

    @Override
    public void send(String recipient, String subject, String text) {
        mailer.sendMail(recipient, subject, text);
    }

    @Override
    public void sendWithAttachment(String recipient, String subject, String text, byte[] attachment) {
        mailer.sendMail(recipient, subject, text + " [Anhang: " + attachment.length + " Bytes]");
    }

    @Override
    public List<String> readReplies(String recipient) {
        return List.of();
    }
}
