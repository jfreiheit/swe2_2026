package htw.freiheit.uebung.reminder;

/**
 * Rolle „kann Anhänge verschicken“. Nur Kanäle, die das wirklich können, implementieren sie (ISP).
 */
public interface AttachmentSender {

    void sendWithAttachment(String recipient, String subject, String text, byte[] attachment);
}
