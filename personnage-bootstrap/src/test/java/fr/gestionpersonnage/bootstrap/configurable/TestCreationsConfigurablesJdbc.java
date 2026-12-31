package fr.gestionpersonnage.bootstrap.configurable;

import fr.gestionpersonnage.application.configurable.GestionConfigurations;
import fr.gestionpersonnage.application.configurable.ServiceCreationsConfigurables;
import fr.gestionpersonnage.application.creation.ConflitVersion;
import fr.gestionpersonnage.application.creation.DepotCreationsPersonnages;
import fr.gestionpersonnage.domain.Systeme;
import fr.gestionpersonnage.domain.ViolationRegles;
import fr.gestionpersonnage.domain.configurable.ConfigurationSysteme;
import fr.gestionpersonnage.domain.configurable.CreationPersonnageConfigurable;
import fr.gestionpersonnage.domain.configurable.RegleConfigurable;
import fr.gestionpersonnage.domain.creation.StatutCreationPersonnage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static fr.gestionpersonnage.domain.configurable.CreationPersonnageConfigurable.Groupe.CARACTERISTIQUES;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:creations-configurables;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa", "spring.datasource.password="
})
class TestCreationsConfigurablesJdbc {
    @Autowired GestionConfigurations configurations;
    @Autowired ServiceCreationsConfigurables creations;
    @Autowired DepotCreationsPersonnages depot;
    @Autowired JdbcTemplate jdbc;

    @Test
    void conserveLaPublicationEtLesTiragesApresSauvegardeFinalisationEtArchivage() {
        configurations.creerRegle(new RegleConfigurable("GEN", "Génération", new RegleConfigurable.GenerationDes(6, 4, 3)));
        configurations.creerRegle(new RegleConfigurable("FIXE", "Fixe", new RegleConfigurable.ValeurFixe(40)));
        configurations.creerRegle(new RegleConfigurable("D20", "D20", new RegleConfigurable.ContreDifficulte(20, 15)));
        configurations.creerRegle(new RegleConfigurable("D100", "D100", new RegleConfigurable.SousSeuil(100)));
        configurations.creerSysteme(new ConfigurationSysteme(new Systeme("DEMO", "Démo"),
                List.of(new ConfigurationSysteme.Champ("FORCE", "Force", 3, 18, "GEN", "D20")),
                List.of(new ConfigurationSysteme.Champ("EXPLORATION", "Exploration", 0, 100, "FIXE", "D100"))));
        assertThrows(ViolationRegles.class, () -> creations.creer("DEMO", "Avant publication"));
        configurations.publier("DEMO", 0);
        var creation = creations.creer("DEMO", "Arthur");
        var id = creation.id();
        assertEquals(1L, jdbc.queryForObject("SELECT system_version FROM character_creations WHERE id = ?", Long.class, id));
        assertEquals(40, creations.consulter(id).competences().get("EXPLORATION"));
        assertThrows(ViolationRegles.class, () -> creations.finaliser(id, 0));
        assertThrows(ViolationRegles.class, () -> creations.enregistrerTirage(id, 0,
                new CreationPersonnageConfigurable.ChoixTirage(CARACTERISTIQUES, "FORCE", List.of(1, 2, 3, 7))));
        assertEquals(0, creations.consulter(id).version());
        creations.enregistrerTirage(id, 0, new CreationPersonnageConfigurable.ChoixTirage(
                CARACTERISTIQUES, "FORCE", List.of(2, 6, 4, 5)));
        assertThrows(ConflitVersion.class, () -> creations.renommer(id, 0, "Périmé"));
        assertEquals(15, creations.consulter(id).caracteristiques().get("FORCE"));
        assertEquals(List.of(2, 6, 4, 5), creations.consulter(id).tiragesCaracteristiques().get("FORCE"));

        configurations.modifierRegle(new RegleConfigurable("FIXE", "Fixe", new RegleConfigurable.ValeurFixe(60)), 0);
        configurations.publier("DEMO", 1);
        var autre = creations.creer("DEMO", "Autre");
        assertEquals(2, autre.publication().numero());
        assertEquals(60, autre.competences().get("EXPLORATION"));
        assertEquals(40, creations.consulter(id).competences().get("EXPLORATION"));
        creations.renommer(id, 1, "Arthur II");
        var fiche = creations.finaliser(id, 2);
        assertEquals(40, fiche.competences().get("EXPLORATION"));
        assertEquals("Arthur II", fiche.nom());
        assertEquals(StatutCreationPersonnage.FINALIZED, creations.consulter(id).status());
        assertEquals(3, creations.consulter(id).version());
        assertThrows(ConflitVersion.class, () -> creations.renommer(id, 3, "Après clôture"));

        configurations.archiver("DEMO", 2);
        assertThrows(ViolationRegles.class, () -> creations.creer("DEMO", "Interdit"));
        assertEquals(1, creations.fiche(id).publication().numero());
        assertEquals(15, creations.fiche(id).caracteristiques().get("FORCE"));
        assertTrue(depot.findAll(new Systeme("DEMO", "Démo"), 0, 10).stream().anyMatch(c -> c.id().equals(id)));
    }
}
