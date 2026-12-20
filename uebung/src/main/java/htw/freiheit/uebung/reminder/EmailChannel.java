package htw.freiheit.uebung.reminder;

import htw.freiheit.uebung.entity.Priority;
import htw.freiheit.uebung.entity.User;
import htw.freiheit.uebung.reminder.infra.SmtpMailer;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class EmailChannel implements ReminderChannel, AttachmentSender, ReplyReader {

    private final SmtpMailer mailer;

    // DIP: Der Mailer wird übergeben statt mit new erzeugt (Host steht in der Konfiguration)
    public EmailChannel(SmtpMailer mailer) {
        this.mailer = mailer;
    }

    @Override
    public Priority priority() {
        return Priority.MEDIUM;
    }

    @Override
    public void send(User recipient, ReminderMessage message) {
        mailer.sendMail(recipient.getEmail(), message.subject(), message.text());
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
