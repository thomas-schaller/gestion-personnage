package fr.gestionpersonnage.adapter.out.persistence.anneauuniquev2;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.gestionpersonnage.application.anneauuniquev2.*;
import fr.gestionpersonnage.application.creation.ConflitVersion;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;

@Repository
public class DepotFichesCreeesAnneauUniqueJdbc implements DepotFichesCreeesAnneauUnique {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;
    // Point d’entrée appelé par Spring ou Jackson via réflexion.
    @SuppressWarnings("unused")
    public DepotFichesCreeesAnneauUniqueJdbc(JdbcTemplate jdbc, ObjectMapper json) { this.jdbc = jdbc; this.json = json; }

    /** La fiche et la clôture du parcours sont enregistrées dans la même transaction. */
    @Override @Transactional public void finaliser(FicheCreeeAnneauUnique fiche, long versionCreation, Instant instant) {
        final String valeur;
        try { valeur = FormatSauvegardeAnneauUnique.ecrire(json,fiche); }
        catch (JsonProcessingException e) { throw new IllegalStateException("Impossible d'enregistrer la fiche.", e); }
        int modifiees = jdbc.update("UPDATE character_creations SET status = 'FINALIZED', version = version + 1, updated_at = ? WHERE id = ? AND version = ? AND status <> 'FINALIZED' AND rule_system = 'THE_ONE_RING_2E'",
                OffsetDateTime.ofInstant(instant, ZoneOffset.UTC), fiche.id(), versionCreation);
        if (modifiees != 1) throw new ConflitVersion();
        jdbc.update("INSERT INTO one_ring_character_sheets (id, details) VALUES (?, ?)", fiche.id(), valeur);
    }
    @Override public Optional<FicheCreeeAnneauUnique> trouver(UUID id) {
        return jdbc.query("SELECT details FROM one_ring_character_sheets WHERE id = ?", (row, index) -> {
            try { return FormatSauvegardeAnneauUnique.lire(json,row.getString("details"), FicheCreeeAnneauUnique.class); }
            catch (JsonProcessingException e) { throw new IllegalStateException("Impossible de relire la fiche.", e); }
        }, id).stream().findFirst();
    }
}
