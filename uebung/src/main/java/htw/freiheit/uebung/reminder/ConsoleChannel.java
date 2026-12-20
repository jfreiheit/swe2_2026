package htw.freiheit.uebung.reminder;

import htw.freiheit.uebung.entity.Priority;
import htw.freiheit.uebung.entity.User;
import org.springframework.stereotype.Component;

@Component
public class ConsoleChannel implements ReminderChannel {

    @Override
    public Priority priority() {
        return Priority.LOW;
    }

    @Override
    public void send(User recipient, ReminderMessage message) {
        System.out.println("[KONSOLE] " + message.text());
    }
}
