package fr.gestionpersonnage.domain.creation;

import fr.gestionpersonnage.domain.ViolationRegles;
import fr.gestionpersonnage.domain.anneauunique2.FabriqueSysteme;
import fr.gestionpersonnage.domain.anneauunique2.NiveauDeVie;
import fr.gestionpersonnage.domain.anneauunique2.RangCompetence;
import fr.gestionpersonnage.domain.anneauunique2.Vocation;
import fr.gestionpersonnage.domain.anneauunique2.creation.*;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Set;

import static fr.gestionpersonnage.domain.anneauunique2.Competence.*;
import static org.junit.jupiter.api.Assertions.*;

class TestDonneesCreationAnneauUnique {
    private static final Instant INSTANT = Instant.parse("2026-12-11T00:00:00Z");
    private static final CatalogueCulturesCreation CULTURES = CatalogueCulturesCreation.livreDeBase();

    @Test
    void lesSixCulturesPortentLesRangsEtLesChoixNecessaires() {
        for (var culture : CULTURES.toutes()) {
            var regles = culture.reglesCulturelles();
            assertFalse(regles.avantageCulturel().isBlank());
            assertNotNull(regles.niveauDeVie());
            assertFalse(regles.langues().isEmpty());
            assertEquals(22, regles.competencesInitiales().size());
            assertEquals(2, regles.favoritesProposees().size());
            assertEquals(2, regles.combatsPrincipauxProposes().size());
            assertEquals(8, regles.particularitesProposees().size());
            // Le rejet de cette opération invalide est précisément le comportement testé.
            //noinspection DataFlowIssue
            assertThrows(UnsupportedOperationException.class, () -> regles.competencesInitiales().clear());
        }
        assertEquals(RangCompetence.ADEPTE, CULTURES.pourIdentifiant("HOBBITS").reglesCulturelles().competencesInitiales().get(DISCRETION));
        assertEquals(RangCompetence.ADEPTE, CULTURES.pourIdentifiant("DWARVES_OF_DURINS_FOLK").reglesCulturelles().competencesInitiales().get(VOYAGE));
    }

    @Test
    void lesDecisionsCumulentLesDonneesSansModifierLesInstantanesPrecedents() {
        var creation = FabriqueSysteme.INSTANCE.commencerCreation();
        creation.choisirCulture(CULTURES.pourIdentifiant("HOBBITS"), INSTANT);
        var avant = creation.donnees();
        assertEquals("Sens hobbit", avant.avantageCulturel());
        assertEquals(NiveauDeVie.COURANT, avant.niveauDeVie());
        creation.choisirAttributs(1, INSTANT);
        creation.appliquerChoix(new ChoixCompetencesCulturelles(DISCRETION, ARCS, EPEES), INSTANT);
        creation.appliquerChoix(new ChoixParticularites(Set.of("Joyeux", "Rustique")), INSTANT);
        creation.appliquerChoix(new ChoixAge(45), INSTANT);
        creation.rename("Bilbo", INSTANT);
        var donnees = creation.donnees();
        creation.choisirVocation(Vocation.WARDEN, INSTANT);
        assertSame(donnees, creation.donnees());
        assertEquals(45, donnees.age());
        assertEquals(21, donnees.caracteristiquesDerivees().enduranceMax());
        assertNotNull(donnees.seuilsReussite());
        assertEquals(17, donnees.seuilsReussite().corps());
        assertEquals(Set.of(DISCRETION), donnees.competencesFavorites());
        assertEquals(RangCompetence.APPRENTI, donnees.competences().get(ARCS));
        assertEquals(RangCompetence.NOVICE, donnees.competences().get(EPEES));
        assertEquals(Set.of("Joyeux", "Rustique"), donnees.particularites());
        assertEquals(1, donnees.vaillance());
        assertEquals(1, donnees.sagesse());
        assertNull(avant.attributs());
        assertTrue(avant.competencesFavorites().isEmpty());
        // Le rejet de cette opération invalide est précisément le comportement testé.
        //noinspection DataFlowIssue
        assertThrows(UnsupportedOperationException.class, () -> donnees.particularites().clear());
        creation.choisirAttributs(2, INSTANT);
        assertEquals(donnees.competences(), creation.donnees().competences());
        assertEquals(donnees.particularites(), creation.donnees().particularites());
        assertEquals(45, creation.donnees().age());
        creation.choisirCulture(CULTURES.pourIdentifiant("ELVES_OF_LINDON"), INSTANT);
        assertNull(creation.donnees().attributs());
        assertTrue(creation.donnees().competencesFavorites().isEmpty());
        assertTrue(creation.donnees().particularites().isEmpty());
        assertEquals("Talent elfique", creation.donnees().avantageCulturel());
        assertEquals(45, creation.donnees().age());
        assertEquals("Bilbo", creation.name());
    }

    @Test
    void lesChoixCulturelsInvalidesConserventLesDonneesEtLaVersion() {
        var creation = FabriqueSysteme.INSTANCE.commencerCreation();
        creation.choisirCulture(CULTURES.pourIdentifiant("HOBBITS"), INSTANT);
        var donnees = creation.donnees();
        var version = creation.version();
        assertThrows(ViolationRegles.class, () -> creation.choisirCompetencesCulturelles(
                new ChoixCompetencesCulturelles(ARTISANAT, ARCS, EPEES), INSTANT));
        assertThrows(ViolationRegles.class, () -> creation.choisirCompetencesCulturelles(
                new ChoixCompetencesCulturelles(DISCRETION, HACHES, ARCS), INSTANT));
        assertThrows(ViolationRegles.class, () -> creation.choisirCompetencesCulturelles(
                new ChoixCompetencesCulturelles(DISCRETION, ARCS, ARCS), INSTANT));
        assertThrows(ViolationRegles.class, () -> creation.choisirParticularites(Set.of("Joyeux", "Grand"), INSTANT));
        var particularitesAvecNull = new java.util.HashSet<String>();
        particularitesAvecNull.add("Joyeux");
        particularitesAvecNull.add(null);
        assertThrows(ViolationRegles.class, () -> creation.choisirParticularites(particularitesAvecNull, INSTANT));
        assertThrows(ViolationRegles.class, () -> creation.choisirAge(0, INSTANT));
        assertThrows(ViolationRegles.class, () -> creation.choisirAge(45, null));
        assertSame(donnees, creation.donnees());
        assertEquals(version, creation.version());
    }
}
