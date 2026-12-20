package htw.freiheit.uebung.reminder;

import htw.freiheit.uebung.reminder.infra.SmsGateway;
import htw.freiheit.uebung.reminder.infra.SmtpMailer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * DIP: Die technischen Details werden hier einmal erzeugt und überall injiziert.
 * SmtpMailer und SmsGateway sind fremde Klassen ohne @Component, deshalb @Bean-Methoden.
 */
@Configuration
public class ReminderConfig {

    @Bean
    public SmtpMailer smtpMailer(@Value("${app.mail.host:smtp.htw-berlin.de}") String host) {
        return new SmtpMailer(host);
    }

    @Bean
    public SmsGateway smsGateway() {
        return new SmsGateway();
    }

    /** Statt LocalDate.now(): Im Test lässt sich eine feste Uhr übergeben. */
    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}
