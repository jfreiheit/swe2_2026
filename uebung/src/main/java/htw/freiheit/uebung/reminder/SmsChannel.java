package htw.freiheit.uebung.reminder;

import htw.freiheit.uebung.entity.Priority;
import htw.freiheit.uebung.entity.User;
import htw.freiheit.uebung.reminder.infra.SmsGateway;
import org.springframework.stereotype.Component;

@Component
public class SmsChannel implements ReminderChannel {

    static final int MAX_LENGTH = 160;

    private final SmsGateway gateway;

    public SmsChannel(SmsGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public Priority priority() {
        return Priority.HIGH;
    }

    /**
     * LSP: Statt bei langen Texten eine Exception zu werfen (strengere Vorbedingung als im Vertrag
     * von ReminderChannel), kürzt der Kanal den Text selbst. Eine SMS hat keinen Betreff.
     */
    @Override
    public void send(User recipient, ReminderMessage message) {
        gateway.sendSms(recipient.getUsername(), shorten(message.text()));
    }

    static String shorten(String text) {
        return text.length() <= MAX_LENGTH ? text : text.substring(0, MAX_LENGTH - 1) + "…";
    }
}
