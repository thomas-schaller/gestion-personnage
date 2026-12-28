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
        var sansDD = TestsDD52.preparer(3, definition, Map.of("mode","desavantage"));
        var resultat = sansDD.resoudre(List.of(List.of(20,1)));
        assertEquals(4, resultat.total());
        assertNull(resultat.reussite());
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
