package fr.gestionpersonnage.application.creation;

import fr.gestionpersonnage.application.RegistreSystemes;
import fr.gestionpersonnage.application.SystemeInconnu;
import fr.gestionpersonnage.domain.ViolationRegles;
import fr.gestionpersonnage.domain.anneauunique2.FabriqueSysteme;
import fr.gestionpersonnage.domain.anneauunique2.creation.CreationPersonnageAnneauUnique2;
import fr.gestionpersonnage.domain.anneauunique2.creation.FabriqueCreationPersonnageAnneauUnique2;
import fr.gestionpersonnage.domain.dnd52.FabriqueSystemeDD52e;
import fr.gestionpersonnage.domain.dnd52.creation.CreationPersonnageDD52;
import fr.gestionpersonnage.domain.dnd52.creation.FabriqueCreationPersonnageDD52;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TestRegistreFabriquesCreations {
    private static RegistreSystemes systemes() {
        return new RegistreSystemes(List.of(FabriqueSystemeDD52e.INSTANCE.getSysteme(), FabriqueSysteme.INSTANCE.getSysteme()));
    }

    @Test
    void selectionneLaFabriqueDuSystemeDemande() {
        var registre = new RegistreFabriquesCreations(List.of(new FabriqueCreationPersonnageDD52(), new FabriqueCreationPersonnageAnneauUnique2()), systemes());
        assertInstanceOf(CreationPersonnageDD52.class, registre.pourSysteme(FabriqueSystemeDD52e.INSTANCE.getSysteme())
                .creer(UUID.randomUUID(), "Aria", Instant.now()));
        assertInstanceOf(CreationPersonnageAnneauUnique2.class, registre.pourSysteme(FabriqueSysteme.INSTANCE.getSysteme())
                .creer(UUID.randomUUID(), "Bilbo", Instant.now()));
        // Le rejet de cette opération invalide est précisément le comportement testé.
        //noinspection DataFlowIssue
        assertThrows(ViolationRegles.class, () -> registre.pourSysteme(null));
    }

    @Test
    void refuseLesConfigurationsAvecFabriqueManquanteOuDupliquee() {
        assertThrows(IllegalArgumentException.class, () -> new RegistreFabriquesCreations(List.of(new FabriqueCreationPersonnageDD52()), systemes()));
        assertThrows(IllegalArgumentException.class, () -> new RegistreFabriquesCreations(List.of(
                new FabriqueCreationPersonnageDD52(), new FabriqueCreationPersonnageAnneauUnique2(), new FabriqueCreationPersonnageDD52()), systemes()));
    }

    @Test
    void fonctionneAvecUnSeulSystemeEnregistre() {
        var systemes = new RegistreSystemes(List.of(FabriqueSystemeDD52e.INSTANCE.getSysteme()));
        var registre = new RegistreFabriquesCreations(List.of(new FabriqueCreationPersonnageDD52()), systemes);
        assertInstanceOf(CreationPersonnageDD52.class, registre.pourSysteme(FabriqueSystemeDD52e.INSTANCE.getSysteme()).creer(UUID.randomUUID(), "Aria", Instant.now()));
        assertThrows(SystemeInconnu.class, () -> registre.pourSysteme(FabriqueSysteme.INSTANCE.getSysteme()));
    }
}
