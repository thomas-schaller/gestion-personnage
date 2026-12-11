package fr.gestionpersonnage.bootstrap;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.DriverManager;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = GestionPersonnageApplication.class)
class LocalDatabaseTest {
    private static final Path DATABASE_DIRECTORY = createDatabaseDirectory();
    private static final String DATABASE_URL = "jdbc:h2:file:"
            + DATABASE_DIRECTORY.resolve("characters") + ";DB_CLOSE_ON_EXIT=FALSE";

    @Autowired JdbcTemplate jdbc;
    @Autowired Environment environment;

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> DATABASE_URL);
    }

    @Test
    void defaultProfileUsesH2AndCanReadAndWrite() {
        assertThat(environment.getDefaultProfiles()).containsExactly("local");
        assertThat(environment.getProperty("spring.datasource.driver-class-name"))
                .isEqualTo("org.h2.Driver");
        jdbc.execute("CREATE TABLE connection_check (id INTEGER PRIMARY KEY, name VARCHAR(100))");
        jdbc.update("INSERT INTO connection_check (id, name) VALUES (?, ?)", 1, "Bilbo");
        assertThat(jdbc.queryForObject("SELECT name FROM connection_check WHERE id = 1", String.class))
                .isEqualTo("Bilbo");
    }

    @Test
    void fileDatabasePersistsAfterClosingAllConnections() throws Exception {
        String url = "jdbc:h2:file:" + DATABASE_DIRECTORY.resolve("persistence");
        try (var connection = DriverManager.getConnection(url, "sa", "");
             var statement = connection.createStatement()) {
            statement.execute("CREATE TABLE saved_value (stored_number INTEGER)");
            statement.execute("INSERT INTO saved_value VALUES (42)");
        }
        try (var connection = DriverManager.getConnection(url, "sa", "");
             var statement = connection.createStatement();
             var result = statement.executeQuery("SELECT stored_number FROM saved_value")) {
            assertThat(result.next()).isTrue();
            assertThat(result.getInt(1)).isEqualTo(42);
        }
    }

    private static Path createDatabaseDirectory() {
        try {
            return Files.createTempDirectory("gestion-personnage-test-");
        } catch (java.io.IOException exception) {
            throw new java.io.UncheckedIOException(exception);
        }
    }
}
