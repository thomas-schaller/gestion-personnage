package fr.gestionpersonnage.domain.creation;

import fr.gestionpersonnage.domain.ViolationRegles;
import fr.gestionpersonnage.domain.anneauunique2.Attributs;
import fr.gestionpersonnage.domain.anneauunique2.CaracteristiquesDerivees;
import fr.gestionpersonnage.domain.anneauunique2.Culture;
import fr.gestionpersonnage.domain.anneauunique2.creation.CatalogueCulturesCreation;
import fr.gestionpersonnage.domain.anneauunique2.creation.Choix;
import fr.gestionpersonnage.domain.anneauunique2.creation.CultureCreation;
import fr.gestionpersonnage.domain.anneauunique2.creation.CultureCreationInconnue;
import fr.gestionpersonnage.domain.anneauunique2.creation.Origine;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TestCulturesCreationAnneauUnique {
    @ParameterizedTest
    @CsvSource({
            "BARDINGS, Bardides, 20, 8, 12",
            "DWARVES_OF_DURINS_FOLK, Nains du peuple de Durin, 22, 8, 10",
            "ELVES_OF_LINDON, Elfes de Lindon, 20, 8, 12",
            "HOBBITS, Hobbits de la Comté, 18, 10, 12",
            "MEN_OF_BREE, Hommes de Bree, 20, 10, 10",
            "RANGERS_OF_THE_NORTH, Rôdeurs du Nord, 20, 6, 14"
    })
    void leLivreDeBaseExposeSixCulturesAvecLeursBasesEtSixProfils(
            String identifiant, String nom, int endurance, int espoir, int parade) {
        var catalogue = CatalogueCulturesCreation.livreDeBase();
        assertEquals(6, catalogue.toutes().size());
        var culture = catalogue.pourIdentifiant(identifiant);
        assertEquals(nom, culture.culture().nom());
        assertEquals(endurance, culture.enduranceBase());
        assertEquals(espoir, culture.espoirBase());
        assertEquals(parade, culture.paradeBase());
        assertEquals(6, culture.presets().size());
        assertEquals(6, culture.presets().stream().distinct().count());
        for (var profil : culture.presets()) {
            assertEquals(14, profil.corps() + profil.coeur() + profil.esprit());
        }
    }

    @Test
    void lesMemesAttributsDonnentDesMaximaDifferentsSelonLaConfigurationDeCulture() {
        var catalogue = CatalogueCulturesCreation.livreDeBase();
        var attributs = new Attributs(3, 6, 5);
        assertEquals(new CaracteristiquesDerivees(21, 16, 17),
                catalogue.pourIdentifiant("HOBBITS").calculerCaracteristiques(attributs));
        assertEquals(new CaracteristiquesDerivees(23, 14, 17),
                catalogue.pourIdentifiant("BARDINGS").calculerCaracteristiques(attributs));
        // Le rejet de cette opération invalide est précisément le comportement testé.
        //noinspection DataFlowIssue
        assertThrows(ViolationRegles.class, () -> catalogue.pourIdentifiant("HOBBITS").calculerCaracteristiques(null));
    }

    @Test
    void uneCultureEtSaConfigurationPeuventEtreAjouteesSansModifierUneEnumeration() {
        var culture = new Culture("Culture de test");
        var profils = new ArrayList<>(List.of(new Attributs(4, 6, 4), new Attributs(5, 5, 4)));
        var configuration = new CultureCreation("TEST", culture, 22, 8, 10, profils, CatalogueCulturesCreation.livreDeBase().pourIdentifiant("HOBBITS").reglesCulturelles());
        var catalogue = new CatalogueCulturesCreation(List.of(configuration));
        profils.clear();
        assertSame(configuration, catalogue.pourIdentifiant("TEST"));
        assertSame(culture, configuration.culture());
        assertEquals("Culture de test", culture.nom());
        assertEquals(2, configuration.presets().size());
        assertEquals(new CaracteristiquesDerivees(26, 14, 14),
                configuration.calculerCaracteristiques(configuration.presets().getFirst()));
        var origine = new Origine(configuration, null);
        assertDoesNotThrow(() -> new Choix(origine, 2));
        assertThrows(ViolationRegles.class, () -> new Choix(origine, 3));
        // Le rejet de cette opération invalide est précisément le comportement testé.
        //noinspection DataFlowIssue
        assertThrows(UnsupportedOperationException.class, () -> configuration.presets().clear());
    }

    @Test
    void leCatalogueRefuseLesIdentifiantsDupliquesEtLesCulturesInconnues() {
        var culture = CatalogueCulturesCreation.livreDeBase().pourIdentifiant("HOBBITS");
        assertThrows(IllegalArgumentException.class, () -> new CatalogueCulturesCreation(List.of(culture, culture)));
        var vide = new CatalogueCulturesCreation(List.of());
        assertThrows(CultureCreationInconnue.class, () -> vide.pourIdentifiant("HOBBITS"));
        assertThrows(ViolationRegles.class, () -> new Culture(" "));
        assertThrows(ViolationRegles.class, () -> new CultureCreation("TEST", culture.culture(), 18, 10, 12, List.of(), culture.reglesCulturelles()));
    }
}
