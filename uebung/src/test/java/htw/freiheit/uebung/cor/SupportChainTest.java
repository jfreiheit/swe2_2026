package htw.freiheit.uebung.cor;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SupportChainTest {

    private TicketLogger logger;
    private SupportHandler kette;

    @BeforeEach
    void setUp() {
        // TicketLogger -> FaqBot -> Level1 -> Level2 -> Level3
        logger = new TicketLogger();
        SupportHandler faqBot = new FaqBot();
        SupportHandler level1 = new Level1Support();
        SupportHandler level2 = new Level2Support();
        SupportHandler level3 = new Level3Support();
        logger.setNext(faqBot);
        faqBot.setNext(level1);
        level1.setNext(level2);
        level2.setNext(level3);
        kette = logger;   // Requests gehen immer an das erste Glied
    }

    @Test
    void ticketsWerdenVomZustaendigenGliedGeloest() {
        assertThat(kette.handleRequest("Öffnungszeiten", 0)).isEqualTo("FaqBot");
        assertThat(kette.handleRequest("Passwort Reset", 1)).isEqualTo("Level1Support");
        assertThat(kette.handleRequest("Datenbank gecrasht", 3)).isEqualTo("Level3Support");
    }

    @Test
    void unloesbaresTicketLaeuftDurchDieGanzeKette() {
        assertThat(kette.handleRequest("Weltfrieden", 99)).isNull();
    }

    @Test
    void loggerProtokolliertJedesTicketUndGibtEsWeiter() {
        kette.handleRequest("Passwort Reset", 1);
        kette.handleRequest("Weltfrieden", 99);

        assertThat(logger.getProtokoll()).containsExactly("Passwort Reset (Grad 1)", "Weltfrieden (Grad 99)");
    }
}
