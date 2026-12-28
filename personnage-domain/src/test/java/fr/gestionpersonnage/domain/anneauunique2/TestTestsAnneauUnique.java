package fr.gestionpersonnage.domain.anneauunique2;

import fr.gestionpersonnage.domain.ViolationRegles;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class TestTestsAnneauUnique {
    @Test void favoriEtGandalf() {
        var definition = TestsAnneauUnique.definition(Competence.CHASSE, true, false, false);
        var plan = TestsAnneauUnique.preparer(2, 18, definition, Map.of());
        assertEquals(2, plan.groupes().getFirst().quantity());
        var resultat = plan.resoudre(List.of(List.of(12,11),List.of(6,1)));
        assertTrue(resultat.reussite());
        assertNull(resultat.total());
        assertEquals("1", resultat.details().get("tengwars"));
    }
    @Test void epuiseEtMelancolique() {
        var definition = TestsAnneauUnique.definition(Competence.SOINS, false, true, true);
        var plan = TestsAnneauUnique.preparer(3, 10, definition, Map.of());
        var resultat = plan.resoudre(List.of(List.of(4),List.of(3,6,1)));
        assertEquals(10, resultat.total());
        assertTrue(resultat.reussite());
        assertFalse(plan.resoudre(List.of(List.of(11),List.of(6,6,6))).reussite());
    }
    @Test void defavoriseEtRangZero() {
        var definition = TestsAnneauUnique.definition(Competence.DISCRETION, false, false, false);
        var plan = TestsAnneauUnique.preparer(1, 15, definition, Map.of("mode","defavorable","desBonus","-1"));
        assertEquals(1, plan.groupes().size());
        assertEquals(0, plan.resoudre(List.of(List.of(11,10))).total());
        assertThrows(ViolationRegles.class, () -> plan.resoudre(List.of(List.of(10,12),List.of(6))));
    }
    @Test void seuilAssocieALaCompetence() {
        var seuils = new SeuilsReussite(15, 16, 17);
        assertEquals(15, TestsAnneauUnique.seuil(Competence.CHASSE, seuils));
        assertEquals(16, TestsAnneauUnique.seuil(Competence.ART_GUERRE, seuils));
        assertEquals(17, TestsAnneauUnique.seuil(Competence.EXPLORATION, seuils));
        assertThrows(ViolationRegles.class, () -> TestsAnneauUnique.seuil(Competence.ARCS, seuils));
    }
}
