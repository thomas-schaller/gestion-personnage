package fr.gestionpersonnage.domain.configurable;

import fr.gestionpersonnage.domain.Systeme;
import fr.gestionpersonnage.domain.ViolationRegles;
import fr.gestionpersonnage.domain.creation.StatutCreationPersonnage;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static fr.gestionpersonnage.domain.configurable.CreationPersonnageConfigurable.Groupe.*;
import static org.junit.jupiter.api.Assertions.*;

class TestCreationPersonnageConfigurable {
    private static final Instant DEBUT = Instant.parse("2026-12-29T10:00:00Z");
    private static final Instant SUITE = DEBUT.plusSeconds(1);

    private static RegleConfigurable regle(String id, RegleConfigurable.Mecanique mecanique) {
        return new RegleConfigurable(id, id, mecanique);
    }

    private static SystemeConfigurable systeme() {
        return new SystemeConfigurable(new ConfigurationSysteme(new Systeme("DEMO", "Démo"),
                List.of(new ConfigurationSysteme.Champ("FORCE", "Force", 3, 18, "GEN", "D20")),
                List.of(new ConfigurationSysteme.Champ("EXPLORATION", "Exploration", 0, 100, "FIXE", "D100"),
                        new ConfigurationSysteme.Champ("FORCE", "Compétence homonyme", 0, 100, "GEN", "D100"))));
    }

    private static Map<String, RegleConfigurable> catalogue(int fixe) {
        return Map.of("GEN", regle("GEN", new RegleConfigurable.GenerationDes(6, 4, 3)),
                "FIXE", regle("FIXE", new RegleConfigurable.ValeurFixe(fixe)),
                "D20", regle("D20", new RegleConfigurable.ContreDifficulte(20, 15)),
                "D100", regle("D100", new RegleConfigurable.SousSeuil(100)));
    }

    private static CreationPersonnageConfigurable creation(SystemeConfigurable.VersionPubliee publication) {
        return CreationPersonnageConfigurable.demarrer(UUID.randomUUID(), "Arthur", publication, DEBUT);
    }

    @Test
    void lesValeursFixesSontAutomatiquesEtLesPlansSontDistinctsParCategorie() {
        var creation = creation(systeme().publier(catalogue(40)));
        assertEquals(Map.of("EXPLORATION", 40), creation.competences());
        assertTrue(creation.caracteristiques().isEmpty());
        assertEquals(List.of(
                new CreationPersonnageConfigurable.PlanGeneration(CARACTERISTIQUES, "FORCE", "Force", 6, 4),
                new CreationPersonnageConfigurable.PlanGeneration(COMPETENCES, "FORCE", "Compétence homonyme", 6, 4)
        ), creation.plansGeneration());
        assertEquals(CreationPersonnageConfigurable.Etape.CARACTERISTIQUES, creation.nextStep());
        assertFalse(creation.noyauComplet());
        creation.appliquerChoix(new CreationPersonnageConfigurable.ChoixTirage(CARACTERISTIQUES, "FORCE",
                List.of(2, 6, 4, 5)), SUITE);
        assertEquals(Map.of("FORCE", 15), creation.caracteristiques());
        assertEquals(1, creation.version());
        assertEquals(CreationPersonnageConfigurable.Etape.COMPETENCES, creation.nextStep());
        creation.appliquerChoix(new CreationPersonnageConfigurable.ChoixTirage(COMPETENCES, "FORCE",
                List.of(1, 2, 3, 4)), SUITE);
        assertEquals(Map.of("EXPLORATION", 40, "FORCE", 9), creation.competences());
        assertTrue(creation.estTerminee());
        assertEquals(CreationPersonnageConfigurable.Etape.FINALISATION, creation.nextStep());
    }

    @Test
    void rejetteLesTiragesInvalidesLesChampsInconnusEtLesValeursFixesSansMutation() {
        var creation = creation(systeme().publier(catalogue(40)));
        for (var des : List.of(List.of(1, 2, 3), List.of(1, 2, 3, 7), List.of(0, 2, 3, 4))) {
            assertThrows(ViolationRegles.class, () -> creation.appliquerChoix(
                    new CreationPersonnageConfigurable.ChoixTirage(CARACTERISTIQUES, "FORCE", des), SUITE));
        }
        assertThrows(ViolationRegles.class, () -> creation.appliquerChoix(
                new CreationPersonnageConfigurable.ChoixTirage(COMPETENCES, "EXPLORATION", List.of(1)), SUITE));
        assertThrows(ViolationRegles.class, () -> creation.appliquerChoix(
                new CreationPersonnageConfigurable.ChoixTirage(CARACTERISTIQUES, "ABSENT", List.of(1, 2, 3, 4)), SUITE));
        assertEquals(0, creation.version());
        assertEquals(DEBUT, creation.updatedAt());
        assertTrue(creation.caracteristiques().isEmpty());
        assertThrows(ViolationRegles.class, creation::finaliser);
    }

    @Test
    void unePublicationUlterieureNeChangePasLeBrouillonNiLaFiche() {
        var systeme = systeme();
        var v1 = systeme.publier(catalogue(40));
        var creation = creation(v1);
        var v2 = systeme.publier(catalogue(60));
        assertEquals(40, creation.competences().get("EXPLORATION"));
        assertEquals(60, creation(v2).competences().get("EXPLORATION"));
        creation.appliquerChoix(new CreationPersonnageConfigurable.ChoixTirage(CARACTERISTIQUES, "FORCE", List.of(2, 6, 4, 5)), SUITE);
        creation.appliquerChoix(new CreationPersonnageConfigurable.ChoixTirage(COMPETENCES, "FORCE", List.of(1, 2, 3, 4)), SUITE);
        var fiche = creation.cloturer(SUITE);
        assertEquals(StatutCreationPersonnage.FINALIZED, creation.status());
        assertEquals(3, creation.version());
        assertEquals(1, fiche.publication().numero());
        assertEquals(40, fiche.competences().get("EXPLORATION"));
        assertEquals(15, fiche.caracteristiques().get("FORCE"));
        assertEquals(creation.system(), fiche.systeme());
        assertNull(creation.nextStep());
        assertThrows(ViolationRegles.class, () -> creation.rename("Autre", SUITE));
        assertThrows(ViolationRegles.class, () -> creation.appliquerChoix(
                new CreationPersonnageConfigurable.ChoixTirage(CARACTERISTIQUES, "FORCE", List.of(1, 1, 1, 1)), SUITE));
        assertThrows(ViolationRegles.class, () -> creation.cloturer(SUITE));
        assertEquals(3, creation.version());
    }

    @Test
    void lesValeursFixesNeDemandentPasDeTirageMaisLeNomResteObligatoire() {
        var systeme = new SystemeConfigurable(new ConfigurationSysteme(new Systeme("FIXE", "Fixe"),
                List.of(new ConfigurationSysteme.Champ("FORCE", "Force", 0, 100, "FIXE", "D20")),
                List.of(new ConfigurationSysteme.Champ("EXPLORATION", "Exploration", 0, 100, "FIXE", "D100"))));
        var creation = CreationPersonnageConfigurable.demarrer(UUID.randomUUID(), "", systeme.publier(catalogue(40)), DEBUT);
        assertTrue(creation.plansGeneration().isEmpty());
        assertTrue(creation.noyauComplet());
        assertFalse(creation.estTerminee());
        assertEquals(CreationPersonnageConfigurable.Etape.IDENTITE, creation.nextStep());
        assertThrows(ViolationRegles.class, creation::finaliser);
        creation.rename("Arthur", SUITE);
        assertTrue(creation.estTerminee());
        assertEquals(40, creation.cloturer(SUITE).caracteristiques().get("FORCE"));
    }

    @Test
    void restaureLesTiragesValidesEtAutoriseUneRelanceExpliciteAvantFinalisation() {
        var publication = systeme().publier(catalogue(40));
        var creation = creation(publication);
        var des = new java.util.ArrayList<>(List.of(2, 6, 4, 5));
        creation.appliquerChoix(new CreationPersonnageConfigurable.ChoixTirage(CARACTERISTIQUES, "FORCE", des), SUITE);
        des.set(0, 100);
        var restauree = new CreationPersonnageConfigurable(creation.metadonnees(), publication,
                creation.tiragesCaracteristiques(), creation.tiragesCompetences());
        assertEquals(creation.caracteristiques(), restauree.caracteristiques());
        assertEquals(1, restauree.version());
        assertThrows(UnsupportedOperationException.class, () -> restauree.tiragesCaracteristiques().get("FORCE").clear());
        restauree.appliquerChoix(new CreationPersonnageConfigurable.ChoixTirage(CARACTERISTIQUES, "FORCE",
                List.of(1, 1, 1, 1)), SUITE);
        assertEquals(3, restauree.caracteristiques().get("FORCE"));
        assertEquals(2, restauree.version());
        assertEquals(15, creation.caracteristiques().get("FORCE"));
        assertThrows(ViolationRegles.class, () -> new CreationPersonnageConfigurable(creation.metadonnees(),
                publication, Map.of("FORCE", List.of(9, 9, 9, 9)), Map.of()));
    }
}
