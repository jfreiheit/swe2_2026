package htw.freiheit.uebung.reminder;

import htw.freiheit.uebung.entity.User;
import htw.freiheit.uebung.reminder.infra.SmsGateway;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class SmsChannelTest {

    private final SmsGateway gateway = mock(SmsGateway.class);
    private final SmsChannel channel = new SmsChannel(gateway);

    private User anna() {
        User anna = new User();
        anna.setUsername("anna");
        return anna;
    }

    @Test
    void send_WithLongText_ShouldShortenInsteadOfThrowing() {
        String longText = "x".repeat(500);

        assertThatCode(() -> channel.send(anna(), new ReminderMessage("Betreff", longText)))
                .doesNotThrowAnyException();

        verify(gateway).sendSms(eq("anna"), eq("x".repeat(159) + "…"));
    }

    @Test
    void shorten_ShouldKeepShortTextsUnchanged() {
        assertThat(SmsChannel.shorten("kurz")).isEqualTo("kurz");
        assertThat(SmsChannel.shorten("y".repeat(160))).hasSize(160);
        assertThat(SmsChannel.shorten("y".repeat(161))).hasSize(160).endsWith("…");
    }
}
