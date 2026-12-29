package fr.gestionpersonnage.adapter.out.persistence.configurable;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.gestionpersonnage.application.configurable.DepotConfigurations;
import fr.gestionpersonnage.domain.configurable.ConfigurationSysteme;
import fr.gestionpersonnage.domain.configurable.RegleConfigurable;
import fr.gestionpersonnage.domain.configurable.SystemeConfigurable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Stream;

@Repository
public class DepotConfigurationsJdbc implements DepotConfigurations {
    private final JdbcTemplate jdbc;
    private final CodecConfigurations codec;
    private final TransactionTemplate transaction;

    public DepotConfigurationsJdbc(JdbcTemplate jdbc, ObjectMapper json, PlatformTransactionManager transactions) {
        this.jdbc = jdbc;
        this.codec = new CodecConfigurations(json);
        this.transaction = new TransactionTemplate(transactions);
    }

    @Override public <T> T dansTransaction(Supplier<T> operation) {
        return transaction.execute(statut -> {
            // Les écritures d'administration sont peu fréquentes. Ce verrou commun
            // empêche la suppression/modification d'une règle pendant une publication.
            jdbc.queryForObject("SELECT id FROM configurable_admin_lock WHERE id = 1 FOR UPDATE", Integer.class);
            return operation.get();
        });
    }

    @Override public List<RegleVersionnee> regles() {
        return jdbc.query("SELECT * FROM configurable_rules ORDER BY id", (row, index) -> {
            var regle = codec.decoderRegle(row.getString("definition"));
            if (!row.getString("id").equals(regle.identifiant())) {
                throw new IllegalStateException("Identifiant de règle stocké incohérent.");
            }
            return new RegleVersionnee(regle, row.getLong("technical_version"));
        });
    }

    @Override public List<SystemeVersionne> systemes() {
        return jdbc.query("SELECT * FROM configurable_systems ORDER BY id", ligneSysteme())
                .stream().map(this::restaurer).toList();
    }

    @Override public Optional<SystemeVersionne> systeme(String identifiant) {
        return jdbc.query("SELECT * FROM configurable_systems WHERE id = ?", ligneSysteme(), identifiant)
                .stream().findFirst().map(this::restaurer);
    }

    @Override public boolean regleReferencee(String identifiant) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM configurable_system_rules WHERE rule_id = ?",
                Long.class, identifiant) > 0;
    }

    @Override public boolean identifiantRegleUtilise(String identifiant) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM configurable_rule_identifiers WHERE id = ?",
                Long.class, identifiant) > 0;
    }

    @Override public void insererRegle(RegleConfigurable regle) {
        jdbc.update("INSERT INTO configurable_rule_identifiers (id) VALUES (?)", regle.identifiant());
        jdbc.update("INSERT INTO configurable_rules (id, technical_version, definition) VALUES (?, 0, ?)",
                regle.identifiant(), codec.encoderRegle(regle));
    }

    @Override public boolean modifierRegle(RegleConfigurable regle, long versionAttendue) {
        return jdbc.update("""
                UPDATE configurable_rules SET definition = ?, technical_version = technical_version + 1
                WHERE id = ? AND technical_version = ?
                """, codec.encoderRegle(regle), regle.identifiant(), versionAttendue) == 1;
    }

    @Override public boolean supprimerRegle(String identifiant, long versionAttendue) {
        return jdbc.update("DELETE FROM configurable_rules WHERE id = ? AND technical_version = ?",
                identifiant, versionAttendue) == 1;
    }

    @Override public void insererSysteme(SystemeConfigurable systeme) {
        jdbc.update("""
                INSERT INTO configurable_systems (id, technical_version, archived, published_version, configuration)
                VALUES (?, 0, FALSE, 0, ?)
                """, systeme.travail().systeme().identifiant(), codec.encoderConfiguration(systeme.travail()));
        actualiserReferences(systeme.travail());
    }

    @Override public boolean modifierSysteme(SystemeConfigurable systeme, long versionAttendue,
                                             Optional<SystemeConfigurable.VersionPubliee> publication) {
        var id = systeme.travail().systeme().identifiant();
        long numero = systeme.versions().size();
        long numeroPrecedent = publication.isPresent() ? numero - 1 : numero;
        boolean modifie = jdbc.update("""
                UPDATE configurable_systems
                SET technical_version = technical_version + 1, archived = ?, published_version = ?, configuration = ?
                WHERE id = ? AND technical_version = ? AND published_version = ?
                """, systeme.estArchive(), numero, codec.encoderConfiguration(systeme.travail()),
                id, versionAttendue, numeroPrecedent) == 1;
        if (modifie) actualiserReferences(systeme.travail());
        if (modifie && publication.isPresent()) {
            var instantane = publication.orElseThrow();
            jdbc.update("INSERT INTO configurable_system_versions (system_id, version, snapshot) VALUES (?, ?, ?)",
                    id, instantane.numero(), codec.encoderPublication(instantane));
        }
        return modifie;
    }

    private void actualiserReferences(ConfigurationSysteme configuration) {
        var id = configuration.systeme().identifiant();
        jdbc.update("DELETE FROM configurable_system_rules WHERE system_id = ?", id);
        Stream.concat(configuration.caracteristiques().stream(), configuration.competences().stream())
                .flatMap(champ -> Stream.of(champ.regleCreation(), champ.regleTest()))
                .filter(Objects::nonNull).distinct()
                .forEach(regle -> jdbc.update(
                        "INSERT INTO configurable_system_rules (system_id, rule_id) VALUES (?, ?)", id, regle));
    }

    private record LigneSysteme(String id, long revision, boolean archive, long publication, String configuration) { }
    private record LignePublication(long numero, String snapshot) { }

    private RowMapper<LigneSysteme> ligneSysteme() {
        return (row, index) -> new LigneSysteme(row.getString("id"), row.getLong("technical_version"),
                row.getBoolean("archived"), row.getLong("published_version"), row.getString("configuration"));
    }

    private SystemeVersionne restaurer(LigneSysteme ligne) {
        var travail = codec.decoderConfiguration(ligne.configuration());
        if (!ligne.id().equals(travail.systeme().identifiant())) {
            throw new IllegalStateException("Identifiant de système stocké incohérent.");
        }
        var systeme = new SystemeConfigurable(travail);
        // Une lecture concurrente ne doit pas intégrer une publication postérieure
        // à la révision technique lue dans la ligne du système.
        var publications = jdbc.query("""
                SELECT version, snapshot FROM configurable_system_versions
                WHERE system_id = ? AND version <= ? ORDER BY version
                """, (row, index) -> new LignePublication(row.getLong("version"), row.getString("snapshot")),
                ligne.id(), ligne.publication());
        for (var publication : publications) {
            var instantane = codec.decoderPublication(publication.snapshot());
            systeme.modifier(instantane.configuration());
            var restauree = systeme.publier(instantane.regles());
            if (restauree.numero() != publication.numero() || !restauree.regles().equals(instantane.regles())) {
                throw new IllegalStateException("Historique de publications incohérent.");
            }
        }
        if (systeme.versions().size() != ligne.publication()) {
            throw new IllegalStateException("Historique de publications incomplet.");
        }
        systeme.modifier(travail);
        if (ligne.archive()) systeme.archiver();
        return new SystemeVersionne(systeme, ligne.revision());
    }
}
