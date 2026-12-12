package fr.gestionpersonnage.domain.dnd52;

import fr.gestionpersonnage.domain.ViolationRegles;
import fr.gestionpersonnage.domain.dnd52.creation.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static fr.gestionpersonnage.domain.dnd52.ExemplesCreationDD52.*;

class TestEffetsDD52 {
    private PreparationFicheDD52 modifier(PreparationFicheDD52 p, ChoixCapacitesDD52 capacites, List<SelectionDonDD52> dons, SelectionSortsDD52 sorts) {
        return new PreparationFicheDD52(p.identite(),capacites,dons,sorts,p.equipementClasse(),p.armurePortee(),p.bouclierEquipe(),p.outilEquipementClasse());
    }
    @Test void rageConsommeLesUtilisationsAppliqueLesResistancesEtInterditLaMagie() {
        var f = complete("BARBARIAN").finaliser();
        int hp = f.pointsVie(); f.commencerRage(); assertTrue(f.avantageForce());
        assertEquals(2,f.bonusDegatsRage(true,CaracteristiqueDD52.FORCE));
        assertEquals(0,f.bonusDegatsRage(false,CaracteristiqueDD52.FORCE));
        assertEquals(2,f.subirDegats(5,"TRANCHANTS")); assertEquals(hp - 2,f.pointsVie());
        assertThrows(ViolationRegles.class,() -> f.lancerSort("X","LUMIERE",ModeLancementDD52.A_VOLONTE));
        f.terminerRage(); f.commencerRage(); assertThrows(ViolationRegles.class,f::commencerRage);
        f.reposCourt(); assertFalse(f.enRage()); assertEquals(1,f.ressources().disponibles().get("RAGE"));
        f.reposLong(); assertEquals(2,f.ressources().disponibles().get("RAGE")); assertEquals(hp,f.pointsVie());
    }
    @Test void secondSouffleEtImpositionDesMainsSoignentEtRespectentLesReserves() {
        var f = complete("FIGHTER").finaliser(); f.setPointsVie(1); assertEquals(6,f.secondSouffle(5));
        f.secondSouffle(1); assertThrows(ViolationRegles.class,() -> f.secondSouffle(1)); f.reposCourt(); assertEquals(1,f.ressources().disponibles().get("SECOND_SOUFFLE"));
        var p = complete("PALADIN").finaliser(); f.setPointsVie(0); p.imposerMains(f,3); assertEquals(3,f.pointsVie());
        assertThrows(ViolationRegles.class,p::purifierPoison); assertEquals(2,p.ressources().disponibles().get("IMPOSITION_DES_MAINS"));
        p.reposLong(); p.purifierPoison(); assertEquals(0,p.ressources().disponibles().get("IMPOSITION_DES_MAINS"));
    }
    @Test void inspirationEtPerceptionDesPierresRespectentLeReposLong() {
        var b = complete("BARD").finaliser(); assertEquals(6,b.inspirationBardique());
        assertThrows(ViolationRegles.class,b::inspirationBardique); b.reposCourt(); assertThrows(ViolationRegles.class,b::inspirationBardique);
        b.reposLong(); assertEquals(6,b.inspirationBardique());
        var n = complete("FIGHTER").finaliser(); n.perceptionPierres(); n.perceptionPierres(); assertThrows(ViolationRegles.class,n::perceptionPierres);
        n.reposLong(); n.perceptionPierres();
        var h = noyau("FIGHTER","HUMAN","CRIMINEL"); h.choisirPreparation(preparation(h),NOW); var humain = h.finaliser();
        assertFalse(humain.inspirationHeroique()); humain.reposLong(); assertTrue(humain.inspirationHeroique()); humain.depenserInspirationHeroique(); assertThrows(ViolationRegles.class,humain::depenserInspirationHeroique);
    }
    @Test void initiationMagiqueConserveSaCaracteristiqueEtSesUtilisationsPropres() {
        var c = noyau("WIZARD","DWARF","ACOLYTE"); c.choisirPreparation(preparation(c),NOW); var f = c.finaliser();
        var initiation = f.mecanique().magie().stream().filter(s -> s.identifiant().equals("INITIE_A_LA_MAGIE_CLERC")).findFirst().orElseThrow();
        assertEquals(CaracteristiqueDD52.CHARISME,initiation.caracteristique());
        assertEquals(8 + 2 + f.modificateurs().get(CaracteristiqueDD52.CHARISME),initiation.difficulteSauvegarde());
        var sort = initiation.prepares().iterator().next();
        f.lancerSort(initiation.identifiant(),sort,ModeLancementDD52.GRATUIT);
        assertThrows(ViolationRegles.class,() -> f.lancerSort(initiation.identifiant(),sort,ModeLancementDD52.GRATUIT));
        f.lancerSort(initiation.identifiant(),sort,ModeLancementDD52.EMPLACEMENT);
        assertEquals(1,f.ressources().disponibles().get("EMPLACEMENTS_DE_SORTS")); f.reposCourt();
        assertThrows(ViolationRegles.class,() -> f.lancerSort(initiation.identifiant(),sort,ModeLancementDD52.GRATUIT)); f.reposLong(); f.lancerSort(initiation.identifiant(),sort,ModeLancementDD52.GRATUIT);
    }
    @Test void sorcellerieEtMarqueDuChasseurNeDeviennentPasDesBonusPermanents() {
        var s = complete("SORCERER").finaliser(); int dd = s.difficulteSort("SORCERER");
        s.commencerSorcellerieInnee(); assertEquals(dd+1,s.difficulteSort("SORCERER")); assertTrue(s.avantageAttaqueSort("SORCERER"));
        s.terminerSorcellerieInnee(); assertEquals(dd,s.difficulteSort("SORCERER"));
        var r = complete("RANGER").finaliser(); r.lancerSort("RANGER","MARQUE_DU_CHASSEUR",ModeLancementDD52.GRATUIT); r.lancerSort("RANGER","MARQUE_DU_CHASSEUR",ModeLancementDD52.GRATUIT);
        assertThrows(ViolationRegles.class,() -> r.lancerSort("RANGER","MARQUE_DU_CHASSEUR",ModeLancementDD52.GRATUIT));
        r.lancerSort("RANGER","MARQUE_DU_CHASSEUR",ModeLancementDD52.EMPLACEMENT); assertEquals(1,r.ressources().disponibles().get("EMPLACEMENTS_DE_SORTS"));
    }
    @Test void grimoireRecuperationArcaniqueEtMagieDePacteOntDesReglesDeReposDistinctes() {
        var w = complete("WIZARD").finaliser(); String sort = w.mecanique().magie().getFirst().prepares().iterator().next();
        w.lancerSort("WIZARD",sort,ModeLancementDD52.EMPLACEMENT); assertThrows(ViolationRegles.class,w::recuperationArcanique);
        w.reposCourt(); w.recuperationArcanique(); assertEquals(2,w.ressources().disponibles().get("EMPLACEMENTS_DE_SORTS"));
        w.lancerSort("WIZARD",sort,ModeLancementDD52.EMPLACEMENT); w.reposCourt(); assertThrows(ViolationRegles.class,w::recuperationArcanique);
        w.lancerSort("WIZARD","COMPREHENSION_DES_LANGUES",ModeLancementDD52.RITUEL);
        var o = complete("WARLOCK").finaliser(); assertTrue(o.avantageConcentration());
        String pacte = o.mecanique().magie().getFirst().prepares().iterator().next(); o.lancerSort("WARLOCK",pacte,ModeLancementDD52.EMPLACEMENT);
        assertThrows(ViolationRegles.class,() -> o.lancerSort("WARLOCK",pacte,ModeLancementDD52.EMPLACEMENT)); o.reposCourt(); o.lancerSort("WARLOCK",pacte,ModeLancementDD52.EMPLACEMENT);
    }
    @Test void attaqueSournoiseEtAttaquantSauvageSontLimitesParTour() {
        var r = complete("ROGUE").finaliser(); assertThrows(ViolationRegles.class,() -> r.attaqueSournoise("MASSE_D_ARMES",true,false,false,4));
        assertEquals(4,r.attaqueSournoise("DAGUE",false,false,true,4)); assertThrows(ViolationRegles.class,() -> r.attaqueSournoise("DAGUE",true,false,false,4));
        r.nouveauTourCombat(); assertEquals(5,r.attaqueSournoise("ARC_COURT",true,false,false,5));
        var c = noyau("FIGHTER","DWARF","SOLDAT"); c.choisirPreparation(preparation(c),NOW); var f = c.finaliser();
        assertEquals(9,f.attaquantSauvage(List.of(4,5),List.of(6,1),6)); assertThrows(ViolationRegles.class,() -> f.attaquantSauvage(List.of(1),List.of(2),6));
        f.nouveauTourCombat(); assertEquals(2,f.attaquantSauvage(List.of(1),List.of(2),6));
    }
    @Test void toutesLesInvocationsDuNiveauUnEtLesStylesSontSelectionnables() {
        for (String invocation : List.of("ARMURE_D_OMBRES","ESPRIT_OCCULTE","PACTE_DE_LA_LAME","PACTE_DE_LA_CHAINE","PACTE_DU_GRIMOIRE")) {
            var c = noyau("WARLOCK","DWARF","CRIMINEL"); var p = preparation(c); var a = p.capacites();
            var capacites = new ChoixCapacitesDD52(null,null,invocation,a.expertises(),a.bottesArmes(),a.outilsClasse(),a.outilsHistorique(),a.competencesEspece(),null);
            var sorts = invocation.equals("PACTE_DU_GRIMOIRE") ? new SelectionSortsDD52(p.sorts().toursDeMagie(),p.sorts().prepares(),Set.of(),Set.of("ASSISTANCE","LUMIERE","REPARATION"),Set.of("ALARME","APPEL_DE_FAMILIER")) : p.sorts();
            c.choisirPreparation(modifier(p,capacites,p.dons(),sorts),NOW); assertTrue(c.estTerminee());
            assertTrue(c.finaliser().mecanique().effets().stream().anyMatch(e -> e.identifiant().equals(invocation)));
        }
        for (String style : List.of("TIR_A_L_ARC","DEFENSE","COMBAT_A_DEUX_MAINS","COMBAT_A_DEUX_ARMES")) {
            var c = noyau("FIGHTER","DWARF","CRIMINEL"); var p = preparation(c); var a = p.capacites();
            var capacites = new ChoixCapacitesDD52(null,style,null,a.expertises(),a.bottesArmes(),a.outilsClasse(),a.outilsHistorique(),a.competencesEspece(),null);
            c.choisirPreparation(modifier(p,capacites,p.dons(),p.sorts()),NOW); var f = c.finaliser();
            assertEquals(style.equals("DEFENSE") ? 17 : 16,f.classeArmure());
            assertEquals(style.equals("COMBAT_A_DEUX_MAINS") ? 3 : 1,f.deArmeLourde(1,true,true,true));
            assertEquals(style.equals("COMBAT_A_DEUX_ARMES") ? 3 : 0,f.bonusDeuxArmes(3,true));
            assertEquals(f.modificateurs().get(CaracteristiqueDD52.DEXTERITE)+2+(style.equals("TIR_A_L_ARC")?2:0),f.bonusAttaqueArme("ARC_COURT",CaracteristiqueDD52.DEXTERITE));
        }
    }
    @Test void refuseLesDonsNonRepetablesEtLesSortsOuInvocationsInaccessibles() {
        var c = noyau("FIGHTER","HUMAN","CRIMINEL"); var p = preparation(c);
        assertThrows(ViolationRegles.class,() -> c.choisirPreparation(modifier(p,p.capacites(),List.of(don("VIGILANT"),don("VIGILANT")),p.sorts()),NOW));
        assertThrows(ViolationRegles.class,() -> c.choisirPreparation(modifier(p,p.capacites(),List.of(don("VIGILANT"),don("DON_INCONNU")),p.sorts()),NOW));
        var w = noyau("WIZARD","DWARF","CRIMINEL"); var wp = preparation(w);
        var faux = new SelectionSortsDD52(Set.of("LUMIERE","ASSISTANCE","REPARATION"),wp.sorts().prepares(),wp.sorts().grimoire(),Set.of(),Set.of());
        assertThrows(ViolationRegles.class,() -> w.choisirPreparation(modifier(wp,wp.capacites(),wp.dons(),faux),NOW));
        assertFalse(w.estTerminee());
    }
    @Test void lePacteDeLameEtArmureDesOmbresAppliquentLeursEffetsLocaux() {
        for (String invocation : List.of("PACTE_DE_LA_LAME","ARMURE_D_OMBRES")) {
            var c = noyau("WARLOCK","DWARF","CRIMINEL"); var p = preparation(c); var a = p.capacites();
            var capacites = new ChoixCapacitesDD52(null,null,invocation,Set.of(),Set.of(),a.outilsClasse(),a.outilsHistorique(),Set.of(),null);
            c.choisirPreparation(new PreparationFicheDD52(p.identite(),capacites,p.dons(),p.sorts(),"A","AUCUNE",false,null),NOW); var f = c.finaliser();
            if (invocation.equals("PACTE_DE_LA_LAME")) {
                assertThrows(ViolationRegles.class,() -> f.bonusAttaqueArme("EPEE_A_DEUX_MAINS",CaracteristiqueDD52.CHARISME));
                f.lierArmePacte("EPEE_A_DEUX_MAINS"); assertEquals(f.modificateurs().get(CaracteristiqueDD52.CHARISME)+2,f.bonusAttaqueArme("EPEE_A_DEUX_MAINS",CaracteristiqueDD52.CHARISME));
                assertThrows(ViolationRegles.class,() -> f.lierArmePacte("ARC_LONG")); f.terminerPacteArme();
            } else {
                int ca = f.classeArmure(); f.lancerSort("WARLOCK","ARMURE_DU_MAGE",ModeLancementDD52.A_VOLONTE);
                assertEquals(ca+3,f.classeArmure()); assertEquals(1,f.ressources().disponibles().get("EMPLACEMENTS_DE_PACTE"));
                f.terminerArmureMage(); assertEquals(ca,f.classeArmure());
            }
        }
    }
    @Test void lesDeuxInitiationsMagiquesDUnHumainOntDesSourcesEtDesReservesDistinctes() {
        var c = noyau("FIGHTER","HUMAN","SAGE"); var p = preparation(c);
        c.choisirPreparation(modifier(p,p.capacites(),List.of(don("INITIE_A_LA_MAGIE_MAGICIEN"),don("INITIE_A_LA_MAGIE_CLERC")),p.sorts()),NOW);
        var f = c.finaliser(); assertEquals(2,f.mecanique().magie().size());
        for (var source : f.mecanique().magie()) f.lancerSort(source.identifiant(),source.prepares().iterator().next(),ModeLancementDD52.GRATUIT);
        assertEquals(0,f.ressources().disponibles().get("INITIE_A_LA_MAGIE_0")); assertEquals(0,f.ressources().disponibles().get("INITIE_A_LA_MAGIE_1"));
        assertThrows(ViolationRegles.class,() -> f.lancerSort("INITIE_A_LA_MAGIE_CLERC",f.mecanique().magie().get(1).prepares().iterator().next(),ModeLancementDD52.EMPLACEMENT));
    }
}
