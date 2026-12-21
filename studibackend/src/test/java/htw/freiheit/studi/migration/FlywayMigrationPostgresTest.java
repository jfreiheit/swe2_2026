package htw.freiheit.studi.migration;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Spielt alle Migrationen auf eine leere PostgreSQL ein. Dass der Kontext überhaupt startet,
 * zeigt schon: Hibernate (ddl-auto=validate) findet zu jeder Entität die passende Tabelle.
 * Das Profil prod ist dasselbe wie im Betrieb; dort gibt es auch keine Beispieldaten.
 */
@SpringBootTest(properties = "app.jwt.secret=nur-fuer-diesen-test-mindestens-32-zeichen")
@ActiveProfiles("prod")
@Testcontainers(disabledWithoutDocker = true)
class FlywayMigrationPostgresTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    private Flyway flyway;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void allMigrations_ShouldBeAppliedInOrder() {
        assertThat(Arrays.stream(flyway.info().applied()).map(MigrationInfo::getVersion).map(Object::toString))
                .containsExactly("1", "2", "3");
        assertThat(flyway.info().pending()).isEmpty();
    }

    @Test
    void migrationV2_ShouldInsertRoles() {
        assertThat(jdbcTemplate.queryForList("select name from roles order by name", String.class))
                .containsExactly("ADMIN", "USER");
    }
}
