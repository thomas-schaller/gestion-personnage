package fr.gestionpersonnage.domain.dnd52;

import fr.gestionpersonnage.domain.ViolationRegles;
import fr.gestionpersonnage.domain.dnd52.creation.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import static fr.gestionpersonnage.domain.dnd52.ExemplesCreationDD52.*;
import static org.junit.jupiter.api.Assertions.*;

class TestProgressionDD52 {
    @Test void conserveLesChoixIndependantsQuandLesAutresEtapesEvoluent() {
        var c = complete("FIGHTER"); var p = c.donnees().preparation();
        c.choisirEquipementHistorique("B", NOW);
        assertEquals(p.identite(), c.donnees().preparation().identite());
        assertEquals(p.dons(), c.donnees().preparation().dons()); assertTrue(c.estTerminee());
        c.choisirLangues(Set.of("GIGANT", "GNOME"), NOW); assertTrue(c.estTerminee());
        c.choisirCompetencesClasse(Set.of("DRESSAGE", "HISTOIRE"), NOW); assertTrue(c.estTerminee());
        c.choisirClasse(ClassePersonnageDD52.WIZARD, NOW);
        assertEquals(p.identite(), c.donnees().preparation().identite());
        assertEquals(p.dons(), c.donnees().preparation().dons());
        assertNull(c.donnees().preparation().equipementClasse()); assertNull(c.donnees().preparation().armurePortee());
        assertEquals(SelectionSortsDD52.vide(), c.donnees().preparation().sorts());
        assertEquals(EtapeCreationDD52.MAITRISES_ORIGINES, c.nextStep());
        c.choisirCompetencesClasse(Set.of("ARCANES", "HISTOIRE"), NOW);
        assertEquals(EtapeCreationDD52.EQUIPEMENT_ORIGINES, c.nextStep());
        c.choisirHistorique(HistoriqueDD52.ACOLYTE, NOW);
        assertEquals(p.identite(), c.donnees().preparation().identite());
        assertTrue(c.donnees().preparation().dons().isEmpty());
        assertEquals(EtapeCreationDD52.MAITRISES_ORIGINES, c.nextStep());
    }

    @Test void neReinitialiseQueLesChoixDOrigineLorsDuChangementEspece() {
        var c = complete("FIGHTER"); var p = c.donnees().preparation();
        c.choisirEspece(EspeceDD52.GNOME, NOW);
        assertEquals(p.identite().personnalite(), c.donnees().preparation().identite().personnalite());
        assertEquals(p.identite().age(), c.donnees().preparation().identite().age());
        assertNull(c.donnees().preparation().identite().taille());
        assertNull(c.donnees().preparation().heritage());
        assertEquals(p.capacites().styleCombat(), c.donnees().preparation().capacites().styleCombat());
        assertEquals(p.capacites().bottesArmes(), c.donnees().preparation().capacites().bottesArmes());
        assertEquals(EtapeCreationDD52.HERITAGE_ESPECE, c.nextStep());
    }

    @Test void refuseUneCompetenceDEspeceDejaMaitrisee() {
        var c = noyau("ROGUE", "HUMAN", "CRIMINEL");
        var choix = c.donnees().competencesClasse().iterator().next();
        var capacites = new ChoixCapacitesDD52(null, null, null, null, null, null, null, Set.of(choix), null);
        var preparation = new PreparationFicheDD52(null, capacites, null, null, null, null, false, null);
        var avant = c.details();
        var erreur = assertThrows(ViolationRegles.class, () -> c.sauvegarderPreparation(preparation, NOW));
        assertTrue(erreur.getMessage().contains("déjà maîtrisées"));
        assertSame(avant, c.details());
    }

    @Test void unBrouillonNePeutPasEtreFinaliseEtLesChoixInvalidesNeModifientPasLaCreation() {
        var c = new FabriqueCreationPersonnageDD52().creer(UUID.randomUUID(), "Brouillon", NOW);
        assertThrows(ViolationRegles.class, () -> c.sauvegarderPreparation(PreparationFicheDD52.vide(), NOW));
        c.choisirClasse(ClassePersonnageDD52.FIGHTER, NOW);
        c.sauvegarderPreparation(PreparationFicheDD52.vide(), NOW);
        assertFalse(c.estTerminee()); assertThrows(ViolationRegles.class, c::finaliser);
        var avant = c.details(); var meta = c.metadonnees();
        var faux = new PreparationFicheDD52(null, null, null, null, "INCONNU", null, false, null);
        assertThrows(ViolationRegles.class, () -> c.sauvegarderPreparation(faux, NOW));
        assertSame(avant, c.details()); assertSame(meta, c.metadonnees());
    }
}
