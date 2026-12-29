package fr.gestionpersonnage.domain.configurable;

import fr.gestionpersonnage.domain.Systeme;
import fr.gestionpersonnage.domain.ViolationRegles;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TestPublicationSysteme {
    private static RegleConfigurable regle(String id, RegleConfigurable.Mecanique mecanique) {
        return new RegleConfigurable(id, id, mecanique);
    }

    private static Map<String, RegleConfigurable> catalogue() {
        return new HashMap<>(Map.of(
                "GEN", regle("GEN", new RegleConfigurable.GenerationDes(6, 4, 3)),
                "FIXE", regle("FIXE", new RegleConfigurable.ValeurFixe(40)),
                "D20", regle("D20", new RegleConfigurable.ContreDifficulte(20, 15)),
                "D100", regle("D100", new RegleConfigurable.SousSeuil(100))));
    }

    private static ConfigurationSysteme configuration(String nom) {
        return new ConfigurationSysteme(new Systeme("DEMO", nom),
                List.of(new ConfigurationSysteme.Champ("FORCE", "Force", 3, 18, "GEN", "D20")),
                List.of(new ConfigurationSysteme.Champ("EXPLORATION", "Exploration", 0, 100, "FIXE", "D100")));
    }

    @Test
    void dixModificationsNePublientAucuneVersionEtUnePublicationEnCreeUneSeule() {
        var catalogue = catalogue();
        var systeme = new SystemeConfigurable(configuration("Démo"));
        assertTrue(systeme.versions().isEmpty());
        var v1 = systeme.publier(catalogue);
        assertEquals(1L, v1.numero());
        for (int i = 0; i < 10; i++) {
            catalogue.put("FIXE", regle("FIXE", new RegleConfigurable.ValeurFixe(41 + i)));
            systeme.modifier(configuration("Démo " + i));
        }
        catalogue.put("AUTRE", regle("AUTRE", new RegleConfigurable.ValeurFixe(1)));
        assertEquals(1, systeme.versions().size());
        var v2 = systeme.publier(catalogue);
        assertEquals(2L, v2.numero());
        assertEquals(2, systeme.versions().size());
        assertEquals(new RegleConfigurable.ValeurFixe(40), v1.regles().get("FIXE").mecanique());
        assertEquals(new RegleConfigurable.ValeurFixe(50), v2.regles().get("FIXE").mecanique());
        assertFalse(v2.regles().containsKey("AUTRE"));
        assertEquals("Démo", v1.configuration().systeme().nom());
        assertEquals("Démo 9", v2.configuration().systeme().nom());
        catalogue.clear();
        assertEquals(new RegleConfigurable.ValeurFixe(40), v1.regles().get("FIXE").mecanique());
        assertThrows(UnsupportedOperationException.class, () -> v1.regles().clear());
        assertThrows(UnsupportedOperationException.class, () -> v1.configuration().competences().clear());
        assertThrows(UnsupportedOperationException.class, () -> systeme.versions().clear());
    }

    @Test
    void publicationInvalideNeConsommePasDeNumero() {
        var systeme = new SystemeConfigurable(configuration("Démo"));
        var catalogue = catalogue();
        systeme.publier(catalogue);
        catalogue.remove("D100");
        assertThrows(ViolationRegles.class, () -> systeme.publier(catalogue));
        catalogue.put("D100", regle("D100", new RegleConfigurable.ContreDifficulte(20, 15)));
        assertThrows(ViolationRegles.class, () -> systeme.publier(catalogue));
        catalogue.put("D100", regle("D100", new RegleConfigurable.SousSeuil(100)));
        catalogue.put("FIXE", regle("FIXE", new RegleConfigurable.ValeurFixe(101)));
        assertThrows(ViolationRegles.class, () -> systeme.publier(catalogue));
        assertEquals(1, systeme.versions().size());
        assertEquals(2L, systeme.publier(catalogue()).numero());
    }

    @Test
    void brouillonIncompletNonPubliableEtIdentifiantStable() {
        var systeme = new SystemeConfigurable(new ConfigurationSysteme(
                new Systeme("DEMO", "Démo"), List.of(), List.of()));
        assertThrows(ViolationRegles.class, () -> systeme.publier(catalogue()));
        assertThrows(ViolationRegles.class, () -> systeme.modifier(new ConfigurationSysteme(
                new Systeme("AUTRE", "Autre"), List.of(), List.of())));
        assertTrue(systeme.versions().isEmpty());
    }

    @Test
    void archiveConserveLesVersionsEtInterditUneNouvellePublication() {
        var systeme = new SystemeConfigurable(configuration("Démo"));
        var v1 = systeme.publier(catalogue());
        systeme.archiver();
        assertTrue(systeme.estArchive());
        assertEquals(List.of(v1), systeme.versions());
        assertThrows(ViolationRegles.class, () -> systeme.publier(catalogue()));
    }
}
