package fr.gestionpersonnage.domain.creation;

import fr.gestionpersonnage.domain.ViolationRegles;
import fr.gestionpersonnage.domain.dnd52.*;
import fr.gestionpersonnage.domain.dnd52.creation.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import static fr.gestionpersonnage.domain.dnd52.CaracteristiqueDD52.*;
import static org.junit.jupiter.api.Assertions.*;

class TestCatalogueCreationDD52 {
    @Test void uneExtensionPeutAjouterUneClasseUneEspeceEtUnHistoriqueEtParticiperAuxCalculs() {
        var classe = new ClassePersonnageDD52("TEST_CLASS", "Classe supplémentaire", 8);
        var espece = new EspeceDD52("TEST_SPECIES", "Espèce supplémentaire", 2);
        var historique = new HistoriqueDD52("TEST_BACKGROUND", "Historique supplémentaire", Set.of(FORCE, DEXTERITE, CONSTITUTION));
        var catalogue = new CatalogueCreationDD52(List.of(classe), List.of(espece), List.of(historique));
        var origine = new OrigineDD52(catalogue.classe("TEST_CLASS"), catalogue.espece("TEST_SPECIES"), catalogue.historique("TEST_BACKGROUND"));
        var choix = new ChoixDD52(origine, new CaracteristiquesDD52(Map.of(FORCE, 15, DEXTERITE, 14, CONSTITUTION, 13,
                INTELLIGENCE, 12, SAGESSE, 10, CHARISME, 8), Map.of(FORCE, 2, CONSTITUTION, 1)));
        var valeurs = DonjonsEtDragons.calculate(choix);
        assertEquals(12, valeurs.baseHitPoints());
        assertEquals(8, valeurs.hitDie());
        var options = DonjonsEtDragons.options(catalogue);
        assertEquals(List.of("TEST_CLASS"), options.classes());
        assertEquals(List.of("TEST_SPECIES"), options.species());
        assertEquals(historique.abilities(), options.backgroundBonuses().get("TEST_BACKGROUND"));
        assertEquals(List.of(classe), options.classDefinitions());
    }
    @Test void lesRegistresRefusentLesDoublonsEtProtegentLeursCollections() {
        var classes = new ArrayList<>(List.of(ClassePersonnageDD52.FIGHTER));
        var catalogue = new CatalogueCreationDD52(classes, List.of(EspeceDD52.HUMAN), List.of(HistoriqueDD52.SOLDAT));
        classes.clear();
        assertSame(ClassePersonnageDD52.FIGHTER, catalogue.classe("FIGHTER"));
        // Le rejet de cette opération invalide est précisément le comportement testé.
        //noinspection DataFlowIssue
        assertThrows(UnsupportedOperationException.class, () -> catalogue.classes().clear());
        assertThrows(OptionCreationDD52Inconnue.class, () -> catalogue.espece("UNKNOWN"));
        assertThrows(ViolationRegles.class, () -> new CatalogueCreationDD52(
                List.of(ClassePersonnageDD52.FIGHTER, new ClassePersonnageDD52("FIGHTER", "Doublon", 6)), List.of(), List.of()));
        assertThrows(ViolationRegles.class, () -> new CatalogueCreationDD52(List.of(), List.of(EspeceDD52.HUMAN, EspeceDD52.HUMAN), List.of()));
        assertThrows(ViolationRegles.class, () -> new CatalogueCreationDD52(List.of(), List.of(), List.of(HistoriqueDD52.SOLDAT, HistoriqueDD52.SOLDAT)));
        assertThrows(ViolationRegles.class, () -> new ClassePersonnageDD52("", "Invalide", 8));
        assertThrows(ViolationRegles.class, () -> new EspeceDD52("TEST", "Invalide", -1));
        assertThrows(ViolationRegles.class, () -> new HistoriqueDD52("TEST", "Invalide", Set.of(FORCE)));
    }
}
