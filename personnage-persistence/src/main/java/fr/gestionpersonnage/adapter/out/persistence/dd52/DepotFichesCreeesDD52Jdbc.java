package fr.gestionpersonnage.adapter.out.persistence.dd52;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.gestionpersonnage.application.dd52.*;
import fr.gestionpersonnage.application.creation.ConflitVersion;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;

@Repository
public class DepotFichesCreeesDD52Jdbc implements DepotFichesCreeesDD52 {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;
    // Point d’entrée appelé par Spring ou Jackson via réflexion.
    @SuppressWarnings("unused")
    public DepotFichesCreeesDD52Jdbc(JdbcTemplate jdbc, ObjectMapper json) { this.jdbc = jdbc; this.json = json; }

    /** La fiche et la clôture du parcours sont enregistrées dans la même transaction. */
    @Override @Transactional public void finaliser(FicheCreeeDD52 fiche, long versionCreation, Instant instant) {
        final String valeur;
        try { valeur = FormatSauvegardeDD52.ecrire(json, fiche); }
        catch (JsonProcessingException e) { throw new IllegalStateException("Impossible d'enregistrer la fiche.", e); }
        int modifiees = jdbc.update("UPDATE character_creations SET status = 'FINALIZED', version = version + 1, updated_at = ? WHERE id = ? AND version = ? AND status <> 'FINALIZED' AND rule_system = 'DND_2024'",
                OffsetDateTime.ofInstant(instant, ZoneOffset.UTC), fiche.id(), versionCreation);
        if (modifiees != 1) throw new ConflitVersion();
        jdbc.update("INSERT INTO dnd_character_sheets (id, details) VALUES (?, ?)", fiche.id(), valeur);
    }
    @Override public Optional<FicheCreeeDD52> trouver(UUID id) {
        return jdbc.query("SELECT details FROM dnd_character_sheets WHERE id = ?", (row, index) -> {
            try { return FormatSauvegardeDD52.lire(json, row.getString("details"), FicheCreeeDD52.class); }
            catch (JsonProcessingException e) { throw new IllegalStateException("Impossible de relire la fiche.", e); }
        }, id).stream().findFirst();
    }
}
