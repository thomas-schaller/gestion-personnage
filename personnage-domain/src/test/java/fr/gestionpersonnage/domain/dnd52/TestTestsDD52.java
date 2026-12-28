package fr.gestionpersonnage.domain.dnd52;

import fr.gestionpersonnage.domain.ViolationRegles;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class TestTestsDD52 {
    private final fr.gestionpersonnage.domain.test.DefinitionTest definition = TestsDD52.definition("sauvegarde:FORCE", "Force", "Sauvegardes");
    @Test void avantageEtBonusDeFiche() {
        var plan = TestsDD52.preparer(5, definition, Map.of("mode","avantage","difficulte","18","modificateur","-1"));
        assertEquals(2, plan.groupes().getFirst().quantity());
        var resultat = plan.resoudre(List.of(List.of(3,14)));
        assertEquals(18, resultat.total());
        assertTrue(resultat.reussite());
    }
    @Test void naturelNeGarantitPasLeSuccesEtDdFacultatif() {
        var plan = TestsDD52.preparer(-1, definition, Map.of("difficulte","20"));
        assertFalse(plan.resoudre(List.of(List.of(20))).reussite());
        var sansDD = TestsDD52.preparer(3, definition, Map.of("mode","desavantage","difficulte","none"));
        var resultat = sansDD.resoudre(List.of(List.of(20,1)));
        assertEquals(4, resultat.total());
        assertNull(resultat.reussite());
    }
    @Test void catalogueProposeLesDdEtLeBonusAvance() {
        var dd = definition.options().get(1);
        assertEquals(List.of("5", "10", "15", "20", "25", "30"), dd.choix().stream().map(c -> c.valeur()).toList());
        assertEquals("15", dd.defaut());
        assertFalse(TestsDD52.preparer(0, definition, Map.of()).resoudre(List.of(List.of(14))).reussite());
        assertTrue(TestsDD52.preparer(0, definition, Map.of()).resoudre(List.of(List.of(15))).reussite());
        assertTrue(definition.options().get(2).avancee());
        assertTrue(TestsDD52.preparer(0, definition, Map.of("difficulte", "0")).resoudre(List.of(List.of(1))).reussite());
    }
    @Test void refuseOptionsEtDesInvalides() {
        assertThrows(ViolationRegles.class, () -> TestsDD52.preparer(2, definition, Map.of("mode","inconnu")));
        assertThrows(ViolationRegles.class, () -> TestsDD52.preparer(2, definition, Map.of("bonusFiche","100")));
        var plan = TestsDD52.preparer(2, definition, Map.of());
        assertThrows(ViolationRegles.class, () -> plan.resoudre(List.of(List.of(0))));
        assertThrows(ViolationRegles.class, () -> plan.resoudre(List.of(List.of(21))));
        assertThrows(ViolationRegles.class, () -> plan.resoudre(List.of(List.of(2, 3))));
    }
}
