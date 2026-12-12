package fr.gestionpersonnage.application;

import fr.gestionpersonnage.domain.Systeme;
import fr.gestionpersonnage.domain.ViolationRegles;
import fr.gestionpersonnage.domain.anneauunique2.FabriqueSysteme;
import fr.gestionpersonnage.domain.dnd52.FabriqueSystemeDD52e;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TestRegistreSystemes {

    @Test
    void exposeLesSystemesEnregistresAvecLeurNomDansLOrdreFourni() {
        var supplementaire = new Systeme("JEU_TEST", "Jeu supplémentaire");
        var registre = new RegistreSystemes(List.of(supplementaire, FabriqueSystemeDD52e.INSTANCE.getSysteme(), FabriqueSysteme.INSTANCE.getSysteme()));
        assertEquals(List.of("JEU_TEST", "DND_2024", "THE_ONE_RING_2E"), registre.tous().stream().map(Systeme::identifiant).toList());
        assertSame(supplementaire, registre.pourIdentifiant("JEU_TEST"));
        assertEquals("Jeu supplémentaire", registre.pourIdentifiant("JEU_TEST").nom());
        assertFalse(registre.pourIdentifiant("DND_2024").nom().isBlank());
        // Le rejet de cette opération invalide est précisément le comportement testé.
        //noinspection DataFlowIssue
        assertThrows(UnsupportedOperationException.class, () -> registre.tous().clear());
    }

    @Test
    void refuseLesDoublonsEtLesDescriptionsInvalides() {
        assertThrows(IllegalArgumentException.class, () -> new RegistreSystemes(List.of(FabriqueSystemeDD52e.INSTANCE.getSysteme(),
                new Systeme("DND_2024", "Autre nom"))));
        assertThrows(IllegalArgumentException.class, () -> new RegistreSystemes(List.of(new Systeme("INVALIDE-!", "Nom"))));
        assertThrows(ViolationRegles.class, () -> new Systeme("JEU", " "));
    }

    @Test
    void neDeduitPasUneListeFermeeDeSystemes() {
        var registre = new RegistreSystemes(List.of());
        assertTrue(registre.tous().isEmpty());
        assertThrows(SystemeInconnu.class, () -> registre.pourIdentifiant("DND_2024"));
    }
}
