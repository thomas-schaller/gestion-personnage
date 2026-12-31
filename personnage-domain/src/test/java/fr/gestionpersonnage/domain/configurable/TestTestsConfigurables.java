package fr.gestionpersonnage.domain.configurable;

import fr.gestionpersonnage.domain.Systeme;
import fr.gestionpersonnage.domain.ViolationRegles;
import fr.gestionpersonnage.domain.test.TestPrepare;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TestTestsConfigurables {
    private static SystemeConfigurable systeme() {
        return new SystemeConfigurable(new ConfigurationSysteme(new Systeme("DEMO", "Démo"),
                List.of(new ConfigurationSysteme.Champ("FORCE", "Force", 3, 18, "ATTR", "D20")),
                List.of(new ConfigurationSysteme.Champ("FORCE", "Forcer", 0, 100, "SKILL", "D100"))));
    }

    private static Map<String, RegleConfigurable> catalogue(int faces, int difficulte) {
        return Map.of(
                "ATTR", new RegleConfigurable("ATTR", "Valeur", new RegleConfigurable.ValeurFixe(3)),
                "SKILL", new RegleConfigurable("SKILL", "Valeur", new RegleConfigurable.ValeurFixe(55)),
                "D20", new RegleConfigurable("D20", "Difficulté", new RegleConfigurable.ContreDifficulte(faces, difficulte)),
                "D100", new RegleConfigurable("D100", "Sous seuil", new RegleConfigurable.SousSeuil(100)));
    }

    private static FichePersonnageConfigurable fiche(SystemeConfigurable.VersionPubliee publication) {
        var maintenant = Instant.parse("2026-12-31T12:00:00Z");
        return CreationPersonnageConfigurable.demarrer(UUID.randomUUID(), "Arthur", publication, maintenant)
                .cloturer(maintenant.plusSeconds(1));
    }

    @Test
    void exposeDesIdentifiantsDistinctsEtLesOptionsDeLaPublication() {
        var fiche = fiche(systeme().publier(catalogue(20, 15)));
        var tests = TestsConfigurables.disponibles(fiche);
        assertEquals(List.of("caracteristique:FORCE", "competence:FORCE"), tests.stream().map(t -> t.id()).toList());
        assertEquals("Force", tests.getFirst().libelle());
        assertEquals("Forcer", tests.getLast().libelle());
        assertEquals("15", tests.getFirst().options().getFirst().defaut());
        assertTrue(tests.getLast().options().isEmpty());
    }

    @Test
    void resoutLesDeuxFamillesAvecLeursValeursEtDesBruts() {
        var fiche = fiche(systeme().publier(catalogue(20, 15)));
        var attribut = TestsConfigurables.preparer(fiche, "caracteristique:FORCE", Map.of());
        assertEquals(List.of(new TestPrepare.Groupe(20, 1)), attribut.groupes());
        var resultat = attribut.resoudre(List.of(List.of(12)));
        assertEquals(15, resultat.total());
        assertTrue(resultat.reussite());
        assertEquals("3", resultat.details().get("bonusFiche"));
        assertFalse(attribut.resoudre(List.of(List.of(11))).reussite());
        assertFalse(TestsConfigurables.preparer(fiche, "caracteristique:FORCE", Map.of("difficulte", "16"))
                .resoudre(List.of(List.of(12))).reussite());
        var competence = TestsConfigurables.preparer(fiche, "competence:FORCE", Map.of());
        assertEquals(List.of(new TestPrepare.Groupe(100, 1)), competence.groupes());
        assertTrue(competence.resoudre(List.of(List.of(55))).reussite());
        assertFalse(competence.resoudre(List.of(List.of(56))).reussite());
        assertThrows(ViolationRegles.class, () -> competence.resoudre(List.of(List.of(101))));
        assertThrows(ViolationRegles.class, () -> competence.resoudre(List.of()));
        assertThrows(ViolationRegles.class, () -> attribut.resoudre(List.of(List.of(0))));
    }

    @Test
    void refuseLesTestsEtOptionsNonPublies() {
        var fiche = fiche(systeme().publier(catalogue(20, 15)));
        assertThrows(ViolationRegles.class, () -> TestsConfigurables.preparer(fiche, "sauvegarde:FORCE", Map.of()));
        assertThrows(ViolationRegles.class, () -> TestsConfigurables.preparer(fiche, "competence:INCONNUE", Map.of()));
        for (String valeur : List.of("none", "1.5", "2147483648")) {
            assertThrows(ViolationRegles.class, () -> TestsConfigurables.preparer(fiche, "caracteristique:FORCE", Map.of("difficulte", valeur)));
        }
        assertThrows(ViolationRegles.class, () -> TestsConfigurables.preparer(fiche, "competence:FORCE", Map.of("difficulte", "20")));
    }

    @Test
    void republicationEtArchivageNeChangentPasLaFiche() {
        var systeme = systeme();
        var ancienne = fiche(systeme.publier(catalogue(20, 15)));
        var preparation = TestsConfigurables.preparer(ancienne, "caracteristique:FORCE", Map.of());
        var nouvelle = fiche(systeme.publier(catalogue(100, 50)));
        systeme.archiver();
        var resolution = TestsConfigurables.preparer(ancienne, "caracteristique:FORCE", Map.of());
        assertEquals(preparation.groupes(), resolution.groupes());
        assertEquals(preparation.resoudre(List.of(List.of(12))), resolution.resoudre(List.of(List.of(12))));
        assertEquals(List.of(new TestPrepare.Groupe(100, 1)),
                TestsConfigurables.preparer(nouvelle, "caracteristique:FORCE", Map.of()).groupes());
        assertFalse(TestsConfigurables.preparer(nouvelle, "caracteristique:FORCE", Map.of()).resoudre(List.of(List.of(12))).reussite());
    }
}
