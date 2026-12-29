package fr.gestionpersonnage.bootstrap.configurable;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.gestionpersonnage.adapter.out.persistence.configurable.DepotConfigurationsJdbc;
import fr.gestionpersonnage.application.RegistreSystemes;
import fr.gestionpersonnage.application.configurable.GestionConfigurations;
import fr.gestionpersonnage.application.configurable.ConflitConfiguration;
import fr.gestionpersonnage.domain.Systeme;
import fr.gestionpersonnage.domain.ViolationRegles;
import fr.gestionpersonnage.domain.configurable.ConfigurationSysteme;
import fr.gestionpersonnage.domain.configurable.RegleConfigurable;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TestConfigurationsJdbc {
    private DriverManagerDataSource source;
    private GestionConfigurations gestion;

    @BeforeEach
    void initialiser() {
        String url = "jdbc:h2:mem:config-" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1";
        Flyway.configure().dataSource(url, "sa", "").load().migrate();
        source = new DriverManagerDataSource(url, "sa", "");
        gestion = nouveauService();
    }

    private GestionConfigurations nouveauService() {
        return new GestionConfigurations(nouveauDepot(),
                new RegistreSystemes(List.of(new Systeme("DND_2024", "D&D"))));
    }

    private DepotConfigurationsJdbc nouveauDepot() {
        return new DepotConfigurationsJdbc(new JdbcTemplate(source), new ObjectMapper(),
                new DataSourceTransactionManager(source));
    }

    private static RegleConfigurable regle(String id, RegleConfigurable.Mecanique mecanique) {
        return new RegleConfigurable(id, id, mecanique);
    }

    private static ConfigurationSysteme configuration(String nom) {
        return new ConfigurationSysteme(new Systeme("DEMO", nom),
                List.of(new ConfigurationSysteme.Champ("FORCE", "Force", 3, 18, "GEN", "D20")),
                List.of(new ConfigurationSysteme.Champ("EXPLORATION", "Exploration", 0, 100, "FIXE", "D100")));
    }

    private void catalogue() {
        gestion.creerRegle(regle("GEN", new RegleConfigurable.GenerationDes(6, 4, 3)));
        gestion.creerRegle(regle("FIXE", new RegleConfigurable.ValeurFixe(40)));
        gestion.creerRegle(regle("D20", new RegleConfigurable.ContreDifficulte(20, 15)));
        gestion.creerRegle(regle("D100", new RegleConfigurable.SousSeuil(100)));
    }

    @Test
    void conserveLesPublicationsIndependammentDuCatalogueEtDuBrouillon() {
        catalogue();
        gestion.creerSysteme(configuration("Démo"));
        assertEquals(1, gestion.publier("DEMO", 0).numero());
        for (int i = 0; i < 10; i++) {
            gestion.modifierRegle(regle("FIXE", new RegleConfigurable.ValeurFixe(41 + i)), i);
            gestion.modifierSysteme(configuration("Démo " + i), i + 1);
        }
        gestion = nouveauService();
        var courant = gestion.systeme("DEMO");
        assertEquals(11, courant.versionTechnique());
        assertEquals(1, courant.systeme().versions().size());
        assertEquals(2, gestion.publier("DEMO", 11).numero());
        assertThrows(ViolationRegles.class, () -> gestion.supprimerRegle("FIXE", 10));
        gestion.modifierSysteme(new ConfigurationSysteme(new Systeme("DEMO", "Démo"), List.of(), List.of()), 12);
        gestion.supprimerRegle("FIXE", 10);
        gestion = nouveauService();
        var versions = gestion.systeme("DEMO").systeme().versions();
        assertEquals(2, versions.size());
        assertEquals(new RegleConfigurable.ValeurFixe(40), versions.get(0).regles().get("FIXE").mecanique());
        assertEquals(new RegleConfigurable.ValeurFixe(50), versions.get(1).regles().get("FIXE").mecanique());
        assertEquals(new RegleConfigurable.GenerationDes(6, 4, 3), versions.get(0).regles().get("GEN").mecanique());
        assertEquals(new RegleConfigurable.ContreDifficulte(20, 15), versions.get(0).regles().get("D20").mecanique());
        assertEquals(new RegleConfigurable.SousSeuil(100), versions.get(0).regles().get("D100").mecanique());
        assertEquals("Démo", versions.get(0).configuration().systeme().nom());
        assertEquals("Démo 9", versions.get(1).configuration().systeme().nom());
        assertEquals(3, gestion.regles().size());
    }

    @Test
    void refuseLesEcrituresObsoletesEtLesPublicationsInvalides() {
        catalogue();
        gestion.creerSysteme(configuration("Démo"));
        gestion.modifierRegle(regle("FIXE", new RegleConfigurable.ValeurFixe(101)), 0);
        assertThrows(ConflitConfiguration.class, () -> gestion.modifierRegle(
                regle("FIXE", new RegleConfigurable.ValeurFixe(41)), 0));
        assertThrows(ViolationRegles.class, () -> gestion.publier("DEMO", 0));
        assertEquals(0, gestion.systeme("DEMO").versionTechnique());
        assertTrue(gestion.systeme("DEMO").systeme().versions().isEmpty());
        gestion.modifierRegle(regle("FIXE", new RegleConfigurable.ValeurFixe(41)), 1);
        assertEquals(1, gestion.publier("DEMO", 0).numero());
        assertThrows(ConflitConfiguration.class, () -> gestion.publier("DEMO", 0));
        gestion.archiver("DEMO", 1);
        gestion = nouveauService();
        assertTrue(gestion.systeme("DEMO").systeme().estArchive());
        assertEquals(1, gestion.systeme("DEMO").systeme().versions().size());
        assertThrows(ViolationRegles.class, () -> gestion.publier("DEMO", 2));
        assertThrows(ViolationRegles.class, () -> gestion.creerSysteme(new ConfigurationSysteme(
                new Systeme("DND_2024", "Doublon"), List.of(), List.of())));
    }

    @Test
    void uneReglePartageeResteProtegeeEtLesAssociationsInconnuesSontRefusees() {
        catalogue();
        gestion.creerSysteme(configuration("Démo"));
        var autre = new ConfigurationSysteme(new Systeme("AUTRE", "Autre"),
                configuration("Démo").caracteristiques(), configuration("Démo").competences());
        gestion.creerSysteme(autre);
        gestion.modifierSysteme(new ConfigurationSysteme(new Systeme("DEMO", "Démo"), List.of(), List.of()), 0);
        assertThrows(ViolationRegles.class, () -> gestion.supprimerRegle("FIXE", 0));
        gestion.archiver("AUTRE", 0);
        assertThrows(ViolationRegles.class, () -> gestion.supprimerRegle("FIXE", 0));

        var inconnue = new ConfigurationSysteme(new Systeme("INCONNU", "Inconnu"),
                List.of(new ConfigurationSysteme.Champ("FORCE", "Force", 0, 20, "ABSENTE", null)),
                List.of());
        assertThrows(ViolationRegles.class, () -> gestion.creerSysteme(inconnue));
        assertEquals(2, gestion.systemes().size());
    }

    @Test
    void annuleLaPublicationSiLinsertionDeLInstantaneEchoue() {
        catalogue();
        gestion.creerSysteme(configuration("Démo"));
        var jdbc = new JdbcTemplate(source);
        jdbc.execute("ALTER TABLE configurable_system_versions ADD CONSTRAINT test_echec CHECK (version > 1)");
        assertThrows(org.springframework.dao.DataIntegrityViolationException.class,
                () -> gestion.publier("DEMO", 0));
        assertEquals(0, gestion.systeme("DEMO").versionTechnique());
        assertTrue(gestion.systeme("DEMO").systeme().versions().isEmpty());
        jdbc.execute("ALTER TABLE configurable_system_versions DROP CONSTRAINT test_echec");
        assertEquals(1, gestion.publier("DEMO", 0).numero());
    }

    @Test
    void annuleToutesLesEcrituresDeLaTransactionEnCasDEchec() {
        var depot = nouveauDepot();
        assertThrows(IllegalStateException.class, () -> depot.dansTransaction(() -> {
            depot.insererRegle(regle("TEMP", new RegleConfigurable.ValeurFixe(1)));
            throw new IllegalStateException("échec");
        }));
        assertTrue(gestion.regles().isEmpty());
    }
}
