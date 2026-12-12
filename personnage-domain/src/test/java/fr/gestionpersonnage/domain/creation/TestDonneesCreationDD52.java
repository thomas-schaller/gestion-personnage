package fr.gestionpersonnage.domain.creation;

import fr.gestionpersonnage.domain.ViolationRegles;
import fr.gestionpersonnage.domain.dnd52.*;
import fr.gestionpersonnage.domain.dnd52.creation.*;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.*;
import static fr.gestionpersonnage.domain.dnd52.CaracteristiqueDD52.*;
import static org.junit.jupiter.api.Assertions.*;

class TestDonneesCreationDD52 {
    private static final Instant NOW = Instant.parse("2026-12-12T00:00:00Z");
    private CaracteristiquesDD52 caracteristiques() {
        return new CaracteristiquesDD52(Map.of(FORCE,15,DEXTERITE,14,CONSTITUTION,13,INTELLIGENCE,12,SAGESSE,10,CHARISME,8), Map.of(FORCE,2,CONSTITUTION,1));
    }
    private CreationPersonnageDD52 creation() {
        return new FabriqueCreationPersonnageDD52().creer(UUID.randomUUID(), "Aria", NOW)
                .choisirOrigine(new OrigineDD52(ClassePersonnageDD52.FIGHTER, EspeceDD52.HUMAN, HistoriqueDD52.SOLDAT), NOW)
                .choisirCaracteristiques(caracteristiques(), NOW);
    }
    @Test void lesConfigurationsInitialesDecriventLesDouzeClassesQuatreHistoriquesEtDeuxEspeces() {
        for (var c : CatalogueCreationDD52.srd().classes()) {
            var config = c.configuration();
            assertEquals(2, config.sauvegardesMaitrisees().size()); assertTrue(config.nombreCompetences() >= 2);
            assertFalse(config.aptitudesNiveau1().isEmpty()); assertTrue(config.equipementsProposes().size() >= 2);
            assertThrows(UnsupportedOperationException.class, () -> config.formationsArmures().clear());
        }
        assertTrue(ClassePersonnageDD52.MONK.configuration().formationsArmures().isEmpty());
        assertTrue(ClassePersonnageDD52.WIZARD.configuration().competencesProposees().contains("NATURE"));
        assertEquals(Set.of("OUTILS_DE_VOLEUR"), ClassePersonnageDD52.ROGUE.configuration().outilsMaitrises());
        assertEquals(3, ClassePersonnageDD52.BARD.configuration().choixOutils().nombre());
        for (var h : CatalogueCreationDD52.srd().historiques()) {
            assertNotNull(h.configuration().donOrigine()); assertEquals(2, h.configuration().competencesMaitrisees().size());
            assertEquals(2, h.configuration().equipementsProposes().size());
        }
        assertEquals(1, HistoriqueDD52.SOLDAT.configuration().choixOutils().nombre());
        assertTrue(EspeceDD52.HUMAN.configuration().donOrigineAuChoix());
        assertEquals(120, EspeceDD52.DWARF.configuration().visionDansLeNoirPieds());
        assertEquals(Set.of("POISON"), EspeceDD52.DWARF.configuration().resistances());
    }
    @Test void lesChoixSeCumulentEtLeChangementEspeceConserveLaRepartitionEtLesAutresChoix() {
        var c = creation();
        c.appliquerChoix(new ChoixCompetencesClasseDD52(Set.of("PERCEPTION", "INTUITION")), NOW);
        c.appliquerChoix(new ChoixLanguesDD52(Set.of("ELFIQUE", "NAIN")), NOW);
        c.appliquerChoix(new ChoixEquipementHistoriqueDD52("B"), NOW);
        var avant = c.donnees(); var carac = c.details().abilities();
        assertEquals(12, avant.valeursCalculees().baseHitPoints());
        assertEquals(5, avant.jetsSauvegarde().get(FORCE)); assertEquals(4, avant.jetsSauvegarde().get(CONSTITUTION));
        c.choisirEspece(EspeceDD52.DWARF, NOW);
        assertSame(carac, c.details().abilities()); assertEquals(13, c.calculerValeurs().baseHitPoints());
        assertEquals(avant.competences(), c.donnees().competences());
        assertEquals(Set.of("COMMUN", "ELFIQUE", "NAIN"), c.donnees().langues());
        assertEquals(50, c.donnees().equipementHistorique().piecesOr());
        assertEquals(Set.of("ATTAQUANT_SAUVAGE"), c.donnees().donsOrigine());
        assertTrue(c.donnees().traitsEspece().contains("VISION_DANS_LE_NOIR"));
        assertEquals(12, avant.valeursCalculees().baseHitPoints());
        assertThrows(UnsupportedOperationException.class, () -> c.donnees().scoresInitiaux().clear());
        assertThrows(UnsupportedOperationException.class, () -> c.donnees().valeursCalculees().scores().clear());
    }
    @Test void unHistoriqueIncompatibleEffaceLesBonusMaisConserveLesScoresInitiauxEtLesChoixIndependants() {
        var c = creation();
        c.choisirCompetencesClasse(Set.of("PERCEPTION", "INTUITION"), NOW);
        c.choisirLangues(Set.of("ELFIQUE", "NAIN"), NOW); c.choisirEquipementHistorique("B", NOW);
        var scores = c.donnees().scoresInitiaux();
        c.choisirHistorique(HistoriqueDD52.CRIMINEL, NOW);
        assertNull(c.details().abilities()); assertNull(c.calculerValeurs()); assertEquals(scores, c.donnees().scoresInitiaux());
        assertEquals(Set.of("PERCEPTION", "INTUITION"), c.donnees().competencesClasse());
        assertEquals(2, c.donnees().languesChoisies().size()); assertNull(c.donnees().equipementHistorique());
        assertEquals(Set.of("VIGILANT"), c.donnees().donsOrigine()); assertEquals(Set.of("OUTILS_DE_VOLEUR"), c.donnees().outilsMaitrises());
        var nouvelles = new CaracteristiquesDD52(scores, Map.of(DEXTERITE,2,CONSTITUTION,1));
        c.choisirCaracteristiques(nouvelles, NOW); assertTrue(c.noyauComplet());
    }
    @Test void changerClasseConserveOriginesEtAttributsMaisRedemandeSesCompetences() {
        var c = creation(); c.choisirCompetencesClasse(Set.of("PERCEPTION", "INTUITION"), NOW);
        c.choisirEquipementHistorique("B", NOW);
        var carac = c.details().abilities(); c.choisirClasse(ClassePersonnageDD52.WIZARD, NOW);
        assertSame(carac, c.details().abilities()); assertEquals(HistoriqueDD52.SOLDAT, c.donnees().historique());
        assertEquals(EspeceDD52.HUMAN, c.donnees().espece()); assertEquals(50, c.donnees().equipementHistorique().piecesOr());
        assertEquals(8, c.calculerValeurs().baseHitPoints()); assertTrue(c.donnees().competencesClasse().isEmpty());
        assertTrue(c.donnees().formationsArmures().isEmpty()); assertEquals(3, c.donnees().jetsSauvegarde().get(FORCE));
    }
    @Test void lesChoixInvalidesNeModifientNiLaVersionNiLesDonnees() {
        var c = creation(); var avant = c.donnees(); long version = c.version();
        assertThrows(ViolationRegles.class, () -> c.choisirCompetencesClasse(Set.of("ARCANES", "INTUITION"), NOW));
        assertThrows(ViolationRegles.class, () -> c.choisirCompetencesClasse(Set.of("ATHLETISME", "PERCEPTION"), NOW));
        assertThrows(ViolationRegles.class, () -> c.choisirLangues(Set.of("ELFIQUE", "UNKNOWN"), NOW));
        assertThrows(ViolationRegles.class, () -> c.choisirEquipementHistorique("UNKNOWN", NOW));
        assertThrows(ViolationRegles.class, () -> c.choisirCompetencesClasse(Set.of("INTUITION", "PERCEPTION"), null));
        assertSame(avant, c.donnees()); assertEquals(version, c.version());
    }
}
