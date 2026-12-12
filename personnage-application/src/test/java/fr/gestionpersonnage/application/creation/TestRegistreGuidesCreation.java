package fr.gestionpersonnage.application.creation;

import fr.gestionpersonnage.application.RegistreSystemes;
import fr.gestionpersonnage.application.SystemeInconnu;
import fr.gestionpersonnage.application.anneauuniquev2.creation.FournisseurGuideCreationAnneauUniqueV2;
import fr.gestionpersonnage.application.dd52.creation.FournisseurGuideCreationDD52;
import fr.gestionpersonnage.domain.anneauunique2.FabriqueSysteme;
import fr.gestionpersonnage.domain.dnd52.FabriqueSystemeDD52e;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TestRegistreGuidesCreation {
    @Test
    void selectionneLeGuideSansEnumeration() {
        var systemes = new RegistreSystemes(List.of(FabriqueSysteme.INSTANCE.getSysteme()));
        var registre = new RegistreGuidesCreation(List.of(new FournisseurGuideCreationAnneauUniqueV2()), systemes);
        assertNotNull(registre.pourSysteme(FabriqueSysteme.INSTANCE.getSysteme()).oneRing());
        assertThrows(SystemeInconnu.class, () -> registre.pourSysteme(FabriqueSystemeDD52e.INSTANCE.getSysteme()));
    }

    @Test
    void refuseLesGuidesManquantsOuDupliques() {
        var systemes = new RegistreSystemes(List.of(FabriqueSystemeDD52e.INSTANCE.getSysteme()));
        assertThrows(IllegalArgumentException.class, () -> new RegistreGuidesCreation(List.of(), systemes));
        assertThrows(IllegalArgumentException.class, () -> new RegistreGuidesCreation(List.of(
                new FournisseurGuideCreationDD52(), new FournisseurGuideCreationDD52()), systemes));
    }
}
