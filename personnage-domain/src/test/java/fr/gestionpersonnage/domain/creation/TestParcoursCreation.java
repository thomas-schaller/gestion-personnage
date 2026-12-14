package fr.gestionpersonnage.domain.creation;

import fr.gestionpersonnage.domain.ViolationRegles;
import fr.gestionpersonnage.domain.anneauunique2.Vocation;
import fr.gestionpersonnage.domain.anneauunique2.creation.CatalogueCulturesCreation;
import fr.gestionpersonnage.domain.dnd52.ClassePersonnageDD52;
import fr.gestionpersonnage.domain.dnd52.EspeceDD52;
import fr.gestionpersonnage.domain.dnd52.HistoriqueDD52;
import fr.gestionpersonnage.domain.dnd52.creation.EtapeCreationDD52;
import fr.gestionpersonnage.domain.dnd52.creation.FabriqueCreationPersonnageDD52;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TestParcoursCreation {
    private static final CatalogueCulturesCreation CULTURES = CatalogueCulturesCreation.livreDeBase();
    private static final Instant INSTANT = Instant.parse("2026-12-11T00:00:00Z");

    @Test
    void chaqueJeuExposeSonOrdreEtSaHierarchie() {
        assertEquals(List.of("CLASSE", "ORIGINES", "CARACTERISTIQUES", "ALIGNEMENT", "FINALISATION"),
                EtapeCreationDD52.parcours().stream().map(EtapeCreation::identifiant).toList());
        assertEquals(List.of(EtapeCreationDD52.NIVEAU_EXPERIENCE, EtapeCreationDD52.FORMATIONS_ARMURES),
                EtapeCreationDD52.CLASSE.sousEtapes());
        assertTrue(EtapeCreationDD52.HISTORIQUE.sousEtapes().contains(EtapeCreationDD52.LANGUES));
        assertEquals(List.of("CULTURE", "AVANTAGE_CULTUREL", "ATTRIBUTS", "SEUILS_REUSSITE", "CARACTERISTIQUES_DERIVEES",
                        "RANGS_COMPETENCES", "PARTICULARITES", "NOM_AGE", "VOCATION", "EXPERIENCE_ACQUISE",
                        "EQUIPEMENT_DEPART", "LANGUES_OPTIONNELLES", "MONTURE", "VAILLANCE_SAGESSE"),
                fr.gestionpersonnage.domain.anneauunique2.creation.EtapeCreation.parcours().stream().map(EtapeCreation::identifiant).toList());
        assertTrue(EtapeCreationDD52.CLASSE.priseEnCharge());
        assertTrue(EtapeCreationDD52.FINALISATION.priseEnCharge());
        assertTrue(fr.gestionpersonnage.domain.anneauunique2.creation.EtapeCreation.VAILLANCE_SAGESSE.priseEnCharge());
        assertEquals(List.of(fr.gestionpersonnage.domain.anneauunique2.creation.EtapeCreation.RANGS_INITIAUX, fr.gestionpersonnage.domain.anneauunique2.creation.EtapeCreation.RECOMPENSE,
                fr.gestionpersonnage.domain.anneauunique2.creation.EtapeCreation.VERTU), fr.gestionpersonnage.domain.anneauunique2.creation.EtapeCreation.VAILLANCE_SAGESSE.sousEtapes());
        // Le rejet de cette opération invalide est précisément le comportement testé.
        //noinspection DataFlowIssue
        assertThrows(UnsupportedOperationException.class, () -> EtapeCreationDD52.parcours().clear());
    }

    @Test
    void laClasseSeChoisitAvantLesOriginesAuNiveauUnSansExperience() {
        var debut = new FabriqueCreationPersonnageDD52().creer(UUID.randomUUID(), null, INSTANT);
        assertEquals("", debut.name());
        assertEquals(EtapeCreationDD52.CLASSE, debut.nextStep());
        assertThrows(ViolationRegles.class, () -> debut.choisirHistorique(HistoriqueDD52.SOLDAT, INSTANT));
        var classe = debut.choisirClasse(ClassePersonnageDD52.FIGHTER, INSTANT);
        assertEquals(1, classe.niveau());
        assertEquals(0, classe.experience());
        assertNull(classe.details().origin().background());
        assertNull(classe.details().origin().species());
        assertEquals(EtapeCreationDD52.HISTORIQUE, classe.nextStep());
        assertFalse(classe.noyauComplet());
        var historique = classe.choisirHistorique(HistoriqueDD52.SOLDAT, INSTANT);
        var espece = historique.choisirEspece(EspeceDD52.HUMAN, INSTANT);
        assertEquals(HistoriqueDD52.SOLDAT, espece.details().origin().background());
        assertEquals(EspeceDD52.HUMAN, espece.details().origin().species());
        var nouvelleClasse = espece.choisirClasse(ClassePersonnageDD52.WIZARD, INSTANT);
        assertEquals(HistoriqueDD52.SOLDAT, nouvelleClasse.details().origin().background());
        assertEquals(EspeceDD52.HUMAN, nouvelleClasse.details().origin().species());
        assertSame(debut, nouvelleClasse);
        assertEquals(4, debut.version());
    }

    @Test
    void lesAttributsCulturelsEtLesCalculsPrecedentLaVocation() {
        var debut = new fr.gestionpersonnage.domain.anneauunique2.creation.FabriqueCreationPersonnageAnneauUnique2().creer(UUID.randomUUID(), null, INSTANT);
        assertEquals(fr.gestionpersonnage.domain.anneauunique2.creation.EtapeCreation.CULTURE, debut.nextStep());
        var culture = debut.choisirCulture(CULTURES.pourIdentifiant("HOBBITS"), INSTANT);
        var attributs = culture.choisirAttributs(1, INSTANT);
        assertNull(attributs.details().origin().calling());
        assertEquals(21, attributs.calculerValeurs().endurance());
        assertEquals(17, attributs.calculerValeurs().targetNumbers().corps());
        assertFalse(attributs.noyauComplet());
        assertThrows(ViolationRegles.class, () -> attributs.validateCore(INSTANT));
        var vocation = attributs.choisirVocation(Vocation.WARDEN, INSTANT);
        assertEquals(attributs.details().attributeSet(), vocation.details().attributeSet());
        assertEquals(attributs.calculerValeurs(), vocation.calculerValeurs());
        var noyauValide = vocation.validateCore(INSTANT);
        assertEquals(fr.gestionpersonnage.domain.anneauunique2.creation.EtapeCreation.RANGS_COMPETENCES, noyauValide.nextStep());
        assertTrue(noyauValide.nextStep().priseEnCharge());
        var autreCulture = vocation.choisirCulture(CULTURES.pourIdentifiant("BARDINGS"), INSTANT);
        assertNull(autreCulture.details().attributeSet());
        assertNull(autreCulture.details().origin().calling());
        assertNull(autreCulture.calculerValeurs());
    }
    @Test
    void leDonImposeParHistoriqueEstAcquisSansEtapeManuelle() {
        var creation = new FabriqueCreationPersonnageDD52().creer(UUID.randomUUID(), "Aria", INSTANT)
                .choisirClasse(ClassePersonnageDD52.FIGHTER, INSTANT)
                .choisirHistorique(HistoriqueDD52.SOLDAT, INSTANT);
        assertEquals("ATTAQUANT_SAUVAGE", creation.donnees().preparation().dons().getFirst().identifiant());
        assertEquals(EtapeCreationDD52.MAITRISES_HISTORIQUE, creation.nextStep());
        creation.choisirHistorique(HistoriqueDD52.CRIMINEL, INSTANT);
        assertEquals("VIGILANT", creation.donnees().preparation().dons().getFirst().identifiant());
        assertEquals(EtapeCreationDD52.EQUIPEMENT_HISTORIQUE, creation.nextStep());
        creation.choisirHistorique(HistoriqueDD52.SAGE, INSTANT);
        assertTrue(creation.donnees().preparation().dons().isEmpty());
        assertEquals(EtapeCreationDD52.DON_HISTORIQUE, creation.nextStep());
    }

}
