package fr.gestionpersonnage.bootstrap.creation;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;

import java.sql.DriverManager;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TestMigrationCreations {
    @Test
    void conserveLesCreationsExistantesLorsDuRenommageDeLaTable() throws Exception {
        String url = "jdbc:h2:mem:migration-" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1";
        Flyway.configure().dataSource(url, "sa", "").target("1").load().migrate();
        var id = UUID.randomUUID();
        String choix = "{\"origin\":null,\"abilities\":null}";
        try (var connection = DriverManager.getConnection(url, "sa", "");
             var insert = connection.prepareStatement("""
                     INSERT INTO character_sheets
                         (id, name, rule_system, version, status, created_at, updated_at, details)
                     VALUES (?, 'Création existante', 'DND_2024', 7, 'DRAFT', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, ?)
                     """)) {
            insert.setObject(1, id);
            insert.setString(2, choix);
            insert.executeUpdate();
        }

        Flyway.configure().dataSource(url, "sa", "").load().migrate();

        try (var connection = DriverManager.getConnection(url, "sa", "");
             var query = connection.createStatement();
             var rows = query.executeQuery("SELECT * FROM character_creations")) {
            assertThat(rows.next()).isTrue();
            assertThat(rows.getObject("id", UUID.class)).isEqualTo(id);
            assertThat(rows.getString("name")).isEqualTo("Création existante");
            assertThat(rows.getString("rule_system")).isEqualTo("DND_2024");
            assertThat(rows.getLong("version")).isEqualTo(7);
            assertThat(rows.getString("status")).isEqualTo("DRAFT");
            assertThat(rows.getString("details")).isEqualTo(choix);
            assertThat(rows.getTimestamp("created_at")).isNotNull();
            assertThat(rows.getTimestamp("updated_at")).isNotNull();
            assertThat(rows.next()).isFalse();
        }
    }
}
