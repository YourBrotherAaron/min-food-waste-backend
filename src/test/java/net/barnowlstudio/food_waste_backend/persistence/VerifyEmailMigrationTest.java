package net.barnowlstudio.food_waste_backend.persistence;

import net.barnowlstudio.food_waste_backend.AbstractIntegrationTest;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Runs V8 on a database that already has accounts, in a schema of its own. */
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class VerifyEmailMigrationTest extends AbstractIntegrationTest {
    private static final String SCHEMA = "before_email_verification";

    @Autowired
    private DataSource dataSource;

    @Test
    void migration_ShouldKeepExistingAccounts_ButAskThemToConfirmTheirAddress() throws Exception {
        migrateTo("7");
        try (Connection connection = dataSource.getConnection()) {
            JdbcTemplate jdbc = new JdbcTemplate(new SingleConnectionDataSource(connection, true));
            jdbc.execute("SET search_path TO " + SCHEMA);
            try {
                for (String email : List.of("John@Email.com", "Jane@Email.com", "jane@email.com", " Spaces@Email.com ")) {
                    jdbc.update("INSERT INTO users (email, name, password) VALUES (?, 'Name', 'hash')", email);
                }

                migrateTo("8");

                assertEquals(
                        List.of("john@email.com", "Jane@Email.com", "jane@email.com", "spaces@email.com"),
                        jdbc.queryForList("SELECT email FROM users ORDER BY id", String.class));
                assertEquals(4, jdbc.queryForObject(
                        "SELECT count(*) FROM users WHERE email_verified_at IS NULL AND password = 'hash'", Integer.class));
            } finally {
                jdbc.execute("DROP SCHEMA " + SCHEMA + " CASCADE");
                jdbc.execute("RESET search_path");
            }
        }
    }

    private void migrateTo(String version) {
        Flyway.configure().dataSource(dataSource).schemas(SCHEMA).defaultSchema(SCHEMA)
                .locations("classpath:db/migration").target(version).load().migrate();
    }
}
