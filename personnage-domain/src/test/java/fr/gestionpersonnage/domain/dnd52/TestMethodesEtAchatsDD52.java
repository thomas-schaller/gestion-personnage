package fr.gestionpersonnage.domain.dnd52;

import fr.gestionpersonnage.domain.ViolationRegles;
import fr.gestionpersonnage.domain.dnd52.creation.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static fr.gestionpersonnage.domain.dnd52.CaracteristiqueDD52.*;
import static fr.gestionpersonnage.domain.dnd52.ExemplesCreationDD52.*;

class TestMethodesEtAchatsDD52 {
    private Map<CaracteristiqueDD52,Integer> scores(int... valeurs) {
        var resultat = new EnumMap<CaracteristiqueDD52,Integer>(CaracteristiqueDD52.class);
        for (int i=0;i<6;i++) resultat.put(CaracteristiqueDD52.values()[i],valeurs[i]); return resultat;
    }
    @Test void achatDePointsRespecteLesCoutsNonLineairesEtLesBornesAvantBonus() {
        var c = noyau("FIGHTER","DWARF","CRIMINEL");
        c.choisirCaracteristiques(new CaracteristiquesDD52(scores(15,15,15,8,8,8),Map.of(DEXTERITE,2,INTELLIGENCE,1),MethodeCaracteristiquesDD52.ACHAT_DE_POINTS,null),NOW);
        assertEquals(17,c.donnees().valeursCalculees().scores().get(DEXTERITE));
        for (var valeurs : List.of(scores(15,15,15,9,8,8), scores(16,8,8,8,8,8), scores(7,8,8,8,8,8)))
            assertThrows(ViolationRegles.class,() -> new CaracteristiquesDD52(valeurs,Map.of(DEXTERITE,2,INTELLIGENCE,1),MethodeCaracteristiquesDD52.ACHAT_DE_POINTS,null));
    }
    @Test void accepteLesDesDuCarnetEtValideLeurRepartition() {
        var c = noyau("FIGHTER","DWARF","CRIMINEL");
        var tirages = List.of(List.of(1,2,3,4),List.of(6,6,6,1),List.of(1,1,1,1),List.of(4,4,4,4),List.of(5,5,5,5),List.of(2,2,2,2));
        var choix = new CaracteristiquesDD52(scores(9,18,3,12,15,6),Map.of(DEXTERITE,2,INTELLIGENCE,1),MethodeCaracteristiquesDD52.TIRAGE_AUX_DES,tirages);
        c.choisirCaracteristiques(choix,NOW);
        assertEquals(tirages, c.donnees().tiragesCaracteristiques());
        assertEquals(20,c.donnees().valeursCalculees().scores().get(DEXTERITE));
        var autres = TiragesCaracteristiquesDD52.generer(new Random(27)); c.tirerCaracteristiques(autres,NOW);
        assertNull(c.details().abilities()); assertNull(c.donnees().valeursCalculees());
        c.choisirCaracteristiques(choix,NOW);
        assertEquals(tirages, c.donnees().tiragesCaracteristiques());
        assertThrows(ViolationRegles.class,() -> new CaracteristiquesDD52(scores(9,18,3,12,15,7),Map.of(DEXTERITE,2,INTELLIGENCE,1),MethodeCaracteristiquesDD52.TIRAGE_AUX_DES,tirages));
        assertThrows(ViolationRegles.class,() -> TiragesCaracteristiquesDD52.copier(List.of(List.of(7,2,3,4))));
    }
    private PreparationFicheDD52 panier(CreationPersonnageDD52 c, String lot, String armure, boolean bouclier, AchatEquipementDD52... achats) {
        var p = preparation(c);
        return new PreparationFicheDD52(p.identite(),p.capacites(),p.dons(),p.sorts(),lot,armure,bouclier,p.outilEquipementClasse(),p.heritage(),p.outilEquipementHistorique(),List.of(achats));
    }
    @Test void acheteDesArmesEtDesLotsDeMunitionsEtConserveLaPetiteMonnaie() {
        var c = noyau("FIGHTER","DWARF","CRIMINEL"); c.choisirEquipementHistorique("B",NOW);
        var p = panier(c,"C","AUCUNE",false,new AchatEquipementDD52("DAGUE",2),new AchatEquipementDD52("BILLES_DE_FRONDE",2),new AchatEquipementDD52("TORCHE",1));
        c.choisirPreparation(p,NOW); var f = c.finaliser();
        assertEquals(List.of("Dague (2)","Bille de fronde (40)","Torche"),f.equipement());
        assertEquals(409,ReglesAchatsDD52.calculer(c.donnees()).depensesCuivre());
        assertEquals(ReglesAchatsDD52.calculer(c.donnees()).soldeCuivre(),f.mecanique().soldeCuivre());
        assertEquals(91,f.mecanique().soldeCuivre()%100); assertTrue(f.mecanique().attaques().stream().anyMatch(a -> a.arme().equals("DAGUE")));
        c.sauvegarderPreparation(p,NOW); assertEquals(f.mecanique().soldeCuivre(),c.finaliser().mecanique().soldeCuivre());
        assertEquals(3,f.mecanique().achats().size());
    }
    @Test void lesAchatsDArmuresCalculentLaCaLaDiscretionEtLaPenaliteDeForce() {
        var c = noyau("FIGHTER","DWARF","CRIMINEL"); c.choisirEquipementHistorique("B",NOW);
        c.choisirPreparation(panier(c,"C","COTTE_DE_MAILLES",true,new AchatEquipementDD52("COTTE_DE_MAILLES",1),new AchatEquipementDD52("BOUCLIER",1)),NOW);
        var f = c.finaliser(); assertEquals(19,f.classeArmure()); assertEquals(20,f.mecanique().vitessePieds()); assertTrue(f.desavantageDiscretionArmure());
        assertEquals(18,CatalogueArmuresDD52.armure("HARNOIS").calculerClasseArmure(-3));
        assertEquals(13,CatalogueArmuresDD52.armure("ECAILLES").calculerClasseArmure(-1));
        assertEquals(16,CatalogueArmuresDD52.armure("ECAILLES").calculerClasseArmure(4));
    }
    @Test void refuseLeDepassementLesArticlesInconnusEtLesQuantitesInvalidesSansMutation() {
        var c = noyau("FIGHTER","DWARF","CRIMINEL"); var avant = c.details();
        for (var achat : List.of(new AchatEquipementDD52("HARNOIS",1),new AchatEquipementDD52("INCONNU",1)))
            assertThrows(ViolationRegles.class,() -> c.sauvegarderPreparation(panier(c,"A","AUCUNE",false,achat),NOW));
        assertSame(avant,c.details());
        assertThrows(ViolationRegles.class,() -> new AchatEquipementDD52("DAGUE",0));
        assertThrows(ViolationRegles.class,() -> panier(c,"A","AUCUNE",false,new AchatEquipementDD52("DAGUE",1),new AchatEquipementDD52("DAGUE",2)));
    }
    @Test void appliqueLaRemiseDuFaconneurEtPeutViderLePanierSansDoubleDebit() {
        var c = noyau("FIGHTER","DWARF","ARTISAN"); c.choisirEquipementHistorique("B",NOW);
        c.sauvegarderPreparation(panier(c,"C","AUCUNE",false,new AchatEquipementDD52("DAGUE",1),new AchatEquipementDD52("TORCHE",3)),NOW);
        var bilan = ReglesAchatsDD52.calculer(c.donnees()); assertEquals(20,bilan.reductionPourcent()); assertEquals(163,bilan.depensesCuivre());
        c.sauvegarderPreparation(panier(c,"C","AUCUNE",false),NOW);
        assertEquals(bilan.budgetCuivre(),ReglesAchatsDD52.calculer(c.donnees()).soldeCuivre());
    }
}
