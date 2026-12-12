package fr.gestionpersonnage.domain.dnd52;

import fr.gestionpersonnage.domain.ViolationRegles;
import fr.gestionpersonnage.domain.creation.*;
import fr.gestionpersonnage.domain.dnd52.creation.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static fr.gestionpersonnage.domain.dnd52.ExemplesCreationDD52.*;

class TestFinalisationDD52 {
    @Test void finaliseLesDouzeClassesAvecLesNeufEspecesEtLesSeizeHistoriques() {
        var catalogue = CatalogueCreationDD52.manuelJoueur();
        for (var classe : catalogue.classes()) for (var espece : catalogue.especes()) for (var historique : catalogue.historiques()) {
            var c = noyau(classe.identifiant(),espece.identifiant(),historique.identifiant());
            assertFalse(c.estTerminee()); assertThrows(ViolationRegles.class,c::finaliser);
            c.choisirPreparation(preparation(c),NOW);
            assertTrue(c.estTerminee()); assertNull(c.nextStep());
            var f = c.finaliser(); assertEquals(1,f.niveau()); assertEquals(0,f.experience());
            assertEquals(18,f.bonusCompetences().size()); assertEquals(6,f.jetsSauvegarde().size());
            assertEquals(10 + f.bonusCompetences().get("PERCEPTION"),f.perceptionPassive());
            assertEquals(f.pointsVie(),f.mecanique().pointsVieMaximum()); assertFalse(f.mecanique().effets().isEmpty());
            assertEquals(f.modificateurs().get(CaracteristiqueDD52.DEXTERITE) + (f.dons().contains("VIGILANT") ? 2 : 0),f.initiative());
            if (espece.identifiant().equals("DWARF")) { assertEquals(120,f.mecanique().visionDansLeNoirPieds()); assertTrue(f.resistancesActives().contains("POISON")); }
            var g = c.finaliser(); f.setPointsVie(0); assertTrue(g.pointsVie() > 0);
        }
    }
    @Test void refuseUnePreparationInvalideSansMutationPuisInvalideLesChoixDependants() {
        var c = complete("FIGHTER"); var avant = c.details(); var meta = c.metadonnees(); var p = c.donnees().preparation();
        var faux = new PreparationFicheDD52(p.identite(),p.capacites(),p.dons(),p.sorts(),"INCONNU",p.armurePortee(),p.bouclierEquipe(),p.outilEquipementClasse());
        assertThrows(ViolationRegles.class,() -> c.choisirPreparation(faux,NOW)); assertSame(avant,c.details()); assertSame(meta,c.metadonnees());
        c.choisirClasse(ClassePersonnageDD52.ROGUE,NOW);
        assertEquals(p.identite(), c.donnees().preparation().identite());
        assertEquals(p.dons(), c.donnees().preparation().dons());
        assertNull(c.donnees().preparation().equipementClasse());
        assertNull(c.donnees().preparation().capacites().styleCombat());
        assertTrue(c.donnees().preparation().capacites().bottesArmes().isEmpty());
        assertFalse(c.estTerminee());
    }
    @Test void uneCreationClotureeRefuseTouteModification() {
        var c = complete("FIGHTER"); var m = c.metadonnees();
        var fermee = new CreationPersonnageDD52(new MetadonneesCreationPersonnage(m.id(),m.name(),m.version()+1,StatutCreationPersonnage.FINALIZED,m.createdAt(),m.updatedAt()),c.details());
        assertThrows(ViolationRegles.class,() -> fermee.rename("Autre",NOW));
        assertThrows(ViolationRegles.class,() -> fermee.choisirClasse(ClassePersonnageDD52.ROGUE,NOW));
        assertThrows(ViolationRegles.class,() -> fermee.validateCore(NOW));
    }
    @Test void lesValeursDExpertiseEtLesOrdresSontAppliques() {
        var r = complete("ROGUE").finaliser();
        for (String id : r.mecanique().expertises()) assertTrue(r.bonusCompetences().get(id) >= 3);
        assertTrue(r.langues().containsAll(Set.of("ARGOT_DES_VOLEURS","ABYSSAL")));
        var c = complete("CLERIC").finaliser(); assertEquals(4,c.mecanique().magie().getFirst().toursDeMagie().size());
        int base = c.modificateurs().get(CaracteristiqueDD52.INTELLIGENCE) + Math.max(1,c.modificateurs().get(CaracteristiqueDD52.SAGESSE));
        assertEquals(base,c.bonusCompetences().get("ARCANES"));
        var d = complete("DRUID").finaliser(); assertTrue(d.sorts().contains("COMMUNICATION_AVEC_LES_ANIMAUX")); assertTrue(d.langues().contains("DRUIDIQUE"));
    }
    @Test void uneClasseSupplementaireReutiliseUnProfilSansDependreDeSonIdentifiant() {
        var c = complete("WIZARD");
        c.choisirClasse(new ClassePersonnageDD52("ARCANIST", "Arcaniste", 6, ClassePersonnageDD52.WIZARD.configuration()),NOW);
        c.choisirCompetencesClasse(Set.of("ARCANES","HISTOIRE"),NOW);
        var p = preparation(noyau("WIZARD","DWARF","CRIMINEL"));
        c.choisirPreparation(p,NOW); var f = c.finaliser();
        assertEquals("ARCANIST",f.mecanique().magie().getFirst().identifiant());
        assertEquals("Arcaniste",f.mecanique().magie().getFirst().nom());
        assertEquals(3,f.mecanique().magie().getFirst().toursDeMagie().size());
        f.lancerSort("ARCANIST","COMPREHENSION_DES_LANGUES",ModeLancementDD52.RITUEL);
        assertEquals(2,f.ressources().disponibles().get("EMPLACEMENTS_DE_SORTS"));
    }
    @Test void leNomPeutEtreChoisiApresLaPreparation() {
        var exemple = complete("FIGHTER"); var m = exemple.metadonnees();
        var sansNom = new CreationPersonnageDD52(new MetadonneesCreationPersonnage(m.id(),"",m.version(),m.status(),m.createdAt(),m.updatedAt()),exemple.details());
        assertFalse(sansNom.estTerminee()); assertEquals(EtapeCreationDD52.NOM,sansNom.nextStep());
        assertThrows(ViolationRegles.class,sansNom::finaliser); sansNom.rename("Nom final",NOW);
        assertTrue(sansNom.estTerminee()); assertEquals("Nom final",sansNom.finaliser().nom());
    }
    @Test void lesProfilsDArmesSontCompletsEtLesArtsMartiauxSontAppliques() {
        var f = complete("FIGHTER").finaliser();
        var epee = f.mecanique().attaques().stream().filter(a -> a.arme().equals("EPEE_A_DEUX_MAINS")).findFirst().orElseThrow();
        assertEquals("2d6",epee.desDegats()); assertEquals("TRANCHANTS",epee.profil().typeDegats());
        assertEquals(f.modificateurs().get(CaracteristiqueDD52.FORCE)+2,epee.bonusAttaque());
        assertTrue(f.desavantageDiscretionArmure());
        var m = complete("MONK").finaliser(); assertEquals(6,m.deArtsMartiaux("DAGUE",false));
        var dague = m.mecanique().attaques().stream().filter(a -> a.arme().equals("DAGUE")).findFirst().orElseThrow();
        assertEquals("1d6",dague.desDegats()); assertEquals(CaracteristiqueDD52.DEXTERITE,dague.caracteristique());
        assertThrows(ViolationRegles.class,() -> m.deArtsMartiaux("ARC_LONG",false));
        for (var arme : CatalogueArmesDD52.ARMES.values()) assertNotNull(arme.profil());
    }
}
