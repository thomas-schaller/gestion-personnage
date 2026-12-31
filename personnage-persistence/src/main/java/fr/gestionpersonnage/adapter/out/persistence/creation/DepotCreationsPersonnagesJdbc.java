package fr.gestionpersonnage.adapter.out.persistence.creation;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.gestionpersonnage.application.RegistreSystemes;
import fr.gestionpersonnage.application.configurable.DepotConfigurations;
import fr.gestionpersonnage.domain.configurable.CreationPersonnageConfigurable;
import fr.gestionpersonnage.application.creation.DepotCreationsPersonnages;
import fr.gestionpersonnage.domain.Systeme;
import fr.gestionpersonnage.domain.creation.CreationPersonnage;
import fr.gestionpersonnage.domain.creation.MetadonneesCreationPersonnage;
import fr.gestionpersonnage.domain.creation.StatutCreationPersonnage;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public class DepotCreationsPersonnagesJdbc implements DepotCreationsPersonnages {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;
    private final RegistreSystemes systemes;
    private final DepotConfigurations configurations;
    private final Map<String, CodecCreationPersonnage<?, ?>> codecs;

    // Point d’entrée appelé par Spring ou Jackson via réflexion.
    @SuppressWarnings("unused")
    public DepotCreationsPersonnagesJdbc(JdbcTemplate jdbc, ObjectMapper json, RegistreSystemes systemes,
                                List<CodecCreationPersonnage<?, ?>> codecs, DepotConfigurations configurations) {
        this.jdbc = jdbc;
        this.json = json;
        this.systemes = systemes;
        this.configurations = configurations;
        var index = new HashMap<String, CodecCreationPersonnage<?, ?>>();
        for (var codec : codecs) {
            var identifiant = codec.systeme().identifiant();
            systemes.pourIdentifiant(identifiant);
            if (index.putIfAbsent(identifiant, codec) != null) {
                throw new IllegalArgumentException("Plusieurs codecs pour " + identifiant);
            }
        }
        for (var systeme : systemes.tous()) {
            if (!index.containsKey(systeme.identifiant())) {
                throw new IllegalArgumentException("Codec manquant pour " + systeme.identifiant());
            }
        }
        this.codecs = Map.copyOf(index);
    }

    @Override public void insert(CreationPersonnage sheet) {
        jdbc.update("""
                INSERT INTO character_creations (id, name, rule_system, version, status, created_at, updated_at, details, system_version)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """, sheet.id(), sheet.name(), sheet.system().identifiant(), sheet.version(), sheet.status().name(),
                OffsetDateTime.ofInstant(sheet.createdAt(), ZoneOffset.UTC),
                OffsetDateTime.ofInstant(sheet.updatedAt(), ZoneOffset.UTC), encode(sheet),
                sheet instanceof CreationPersonnageConfigurable configurable ? configurable.publication().numero() : null);
    }

    @Override public Optional<CreationPersonnage> findById(UUID id) {
        return jdbc.query("SELECT * FROM character_creations WHERE id = ?", rowMapper(), id).stream().findFirst();
    }

    @Override public List<CreationPersonnage> findAll(Systeme system, int offset, int limit) {
        if (system == null) {
            return jdbc.query("SELECT * FROM character_creations ORDER BY created_at, id LIMIT ? OFFSET ?",
                    rowMapper(), limit, offset);
        }
        return jdbc.query("SELECT * FROM character_creations WHERE rule_system = ? ORDER BY created_at, id LIMIT ? OFFSET ?",
                rowMapper(), system.identifiant(), limit, offset);
    }

    @Override public boolean update(CreationPersonnage sheet, long expectedVersion) {
        return jdbc.update("""
                UPDATE character_creations SET name = ?, version = ?, status = ?, updated_at = ?, details = ?
                WHERE id = ? AND version = ? AND rule_system = ?
                    AND (system_version = ? OR (system_version IS NULL AND CAST(? AS BIGINT) IS NULL))
                """, sheet.name(), sheet.version(), sheet.status().name(),
                OffsetDateTime.ofInstant(sheet.updatedAt(), ZoneOffset.UTC), encode(sheet),
                sheet.id(), expectedVersion, sheet.system().identifiant(), versionSysteme(sheet), versionSysteme(sheet)) == 1;
    }

    private static Long versionSysteme(CreationPersonnage sheet) {
        return sheet instanceof CreationPersonnageConfigurable configurable ? configurable.publication().numero() : null;
    }

    private record DetailsConfigurables(int schemaVersion, Map<String, List<Integer>> attributes,
                                        Map<String, List<Integer>> skills) { }

    private String encode(CreationPersonnage sheet) {
        try {
            if (sheet instanceof CreationPersonnageConfigurable configurable) {
                return json.writeValueAsString(new DetailsConfigurables(1, configurable.tiragesCaracteristiques(),
                        configurable.tiragesCompetences()));
            }
            return encoderChoix(sheet, codecs.get(sheet.system().identifiant()));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Impossible de sérialiser les choix du personnage.", exception);
        }
    }

    private CreationPersonnage decodeConfigurable(String systemId, long numero, MetadonneesCreationPersonnage metadonnees,
                                                    String valeur) {
        var systeme = configurations.systeme(systemId).orElseThrow(
                () -> new IllegalStateException("Système configurable absent : " + systemId)).systeme();
        var publication = systeme.versions().stream().filter(v -> v.numero() == numero).findFirst().orElseThrow(
                () -> new IllegalStateException("Publication configurable absente : " + numero));
        try {
            var choix = json.readValue(valeur, DetailsConfigurables.class);
            if (choix.schemaVersion() != 1) throw new IllegalStateException("Schéma de création configurable inconnu.");
            return new CreationPersonnageConfigurable(metadonnees, publication, choix.attributes(), choix.skills());
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Impossible de relire la création configurable.", exception);
        }
    }

    private CreationPersonnage decode(Systeme system, MetadonneesCreationPersonnage metadonnees, String value) {
        try {
            return decoderChoix(metadonnees, value, codecs.get(system.identifiant()));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Impossible de relire les choix du personnage.", exception);
        }
    }

    private <F extends CreationPersonnage, C> String encoderChoix(
            CreationPersonnage creation, CodecCreationPersonnage<F, C> codec) throws JsonProcessingException {
        return codec.encoder(json, codec.typeCreation().cast(creation));
    }

    private <F extends CreationPersonnage, C> F decoderChoix(
            MetadonneesCreationPersonnage metadonnees, String valeur, CodecCreationPersonnage<F, C> codec) throws JsonProcessingException {
        return codec.decoder(json, metadonnees, valeur);
    }

    private RowMapper<CreationPersonnage> rowMapper() {
        return (row, index) -> {
            var systemId = row.getString("rule_system");
            var publication = row.getObject("system_version", Long.class);
            var metadonnees = new MetadonneesCreationPersonnage(row.getObject("id", UUID.class), row.getString("name"),
                    row.getLong("version"), StatutCreationPersonnage.valueOf(row.getString("status")),
                    row.getObject("created_at", OffsetDateTime.class).toInstant(),
                    row.getObject("updated_at", OffsetDateTime.class).toInstant());
            return publication != null
                    ? decodeConfigurable(systemId, publication, metadonnees, row.getString("details"))
                    : decode(systemes.pourIdentifiant(systemId), metadonnees, row.getString("details"));
        };
    }
}
