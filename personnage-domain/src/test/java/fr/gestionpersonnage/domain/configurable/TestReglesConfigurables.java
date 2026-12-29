package fr.gestionpersonnage.domain.configurable;

import fr.gestionpersonnage.domain.ViolationRegles;
import fr.gestionpersonnage.domain.test.TestPrepare;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TestReglesConfigurables {
    @Test
    void testD100InclutLeSeuilEtRefuseLesDesInvalides() {
        var plan = new RegleConfigurable.SousSeuil(100).preparer(55);
        assertEquals(List.of(new TestPrepare.Groupe(100, 1)), plan.groupes());
        assertTrue(plan.resoudre(List.of(List.of(55))).reussite());
        assertFalse(plan.resoudre(List.of(List.of(56))).reussite());
        assertFalse(new RegleConfigurable.SousSeuil(100).preparer(0)
                .resoudre(List.of(List.of(1))).reussite());
        assertTrue(new RegleConfigurable.SousSeuil(100).preparer(100)
                .resoudre(List.of(List.of(100))).reussite());
        assertThrows(ViolationRegles.class, () -> plan.resoudre(List.of(List.of(0))));
        assertThrows(ViolationRegles.class, () -> plan.resoudre(List.of(List.of(101))));
        assertThrows(ViolationRegles.class, () -> plan.resoudre(List.of(List.of(1, 2))));
    }

    @Test
    void genereUneValeurAvecLesTroisMeilleursDes() {
        var generation = new RegleConfigurable.GenerationDes(6, 4, 3);
        assertEquals(15, generation.calculer(List.of(2, 6, 4, 5)));
        assertEquals(3, generation.minimum());
        assertEquals(18, generation.maximum());
        assertThrows(ViolationRegles.class, () -> generation.calculer(List.of(2, 6, 4)));
        assertThrows(ViolationRegles.class, () -> generation.calculer(List.of(2, 7, 4, 5)));
    }

    @Test
    void initialiseUneValeurFixe() {
        var valeur = new RegleConfigurable.ValeurFixe(40);
        assertEquals(40, valeur.calculer(List.of()));
        assertEquals(40, valeur.minimum());
        assertEquals(40, valeur.maximum());
        assertThrows(ViolationRegles.class, () -> valeur.calculer(List.of(1)));
    }

    @Test
    void compareD20AvecValeurEtDifficulte() {
        var regle = new RegleConfigurable.ContreDifficulte(20, 15);
        var plan = regle.preparer(3, null);
        assertEquals(15, plan.resoudre(List.of(List.of(12))).total());
        assertTrue(plan.resoudre(List.of(List.of(12))).reussite());
        assertFalse(plan.resoudre(List.of(List.of(11))).reussite());
        assertFalse(regle.preparer(3, 16).resoudre(List.of(List.of(12))).reussite());
        assertThrows(ViolationRegles.class, () -> regle.preparer(Integer.MAX_VALUE, null)
                .resoudre(List.of(List.of(20))));
    }

    @Test
    void refuseLesParametresInvalides() {
        assertThrows(ViolationRegles.class, () -> new RegleConfigurable.SousSeuil(7));
        assertThrows(ViolationRegles.class, () -> new RegleConfigurable.GenerationDes(6, 0, 1));
        assertThrows(ViolationRegles.class, () -> new RegleConfigurable.GenerationDes(6, 101, 3));
        assertThrows(ViolationRegles.class, () -> new RegleConfigurable.GenerationDes(6, 4, 5));
        assertThrows(ViolationRegles.class, () -> new RegleConfigurable.GenerationDes(6, 4, 0));
    }
}
