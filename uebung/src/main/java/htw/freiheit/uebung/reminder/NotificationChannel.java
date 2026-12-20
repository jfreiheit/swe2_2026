package htw.freiheit.uebung.reminder;

import java.util.List;

public interface NotificationChannel {

    void send(String recipient, String subject, String text);

    void sendWithAttachment(String recipient, String subject, String text, byte[] attachment);

    List<String> readReplies(String recipient);
}
