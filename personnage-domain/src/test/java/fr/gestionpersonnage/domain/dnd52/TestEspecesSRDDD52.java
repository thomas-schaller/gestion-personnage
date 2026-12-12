package fr.gestionpersonnage.domain.dnd52;

import fr.gestionpersonnage.domain.ViolationRegles;
import fr.gestionpersonnage.domain.dnd52.creation.*;
import org.junit.jupiter.api.Test;
import java.time.*;
import java.util.*;
import static fr.gestionpersonnage.domain.dnd52.ExemplesCreationDD52.*;
import static org.junit.jupiter.api.Assertions.*;

class TestEspecesSRDDD52 {
    private CreationPersonnageDD52 creation(String espece, String heritage) {
        var c = noyau("FIGHTER",espece,"CRIMINEL"); var p = preparation(c);
        if (heritage != null) {
            var h = c.donnees().espece().configuration().heritages().get(heritage);
            p = new PreparationFicheDD52(p.identite(),p.capacites(),p.dons(),p.sorts(),p.equipementClasse(),p.armurePortee(),p.bouclierEquipe(),p.outilEquipementClasse(),
                    new SelectionHeritageDD52(heritage,h.caracteristiqueMagieAuChoix() ? CaracteristiqueDD52.SAGESSE : null));
        }
        c.choisirPreparation(p,NOW); return c;
    }
    @Test void leCatalogueCouvreToutesLesOriginesDuSrdEtTousLesHeritagesSontFinalisables() {
        var catalogue = CatalogueCreationDD52.srd();
        assertEquals(Set.of("DRAGONBORN","DWARF","ELF","GNOME","GOLIATH","HALFELIN","HUMAN","ORC","TIEFLING"),new HashSet<>(catalogue.especes().stream().map(EspeceDD52::identifiant).toList()));
        assertEquals(Set.of("ACOLYTE","CRIMINEL","SAGE","SOLDAT"),new HashSet<>(catalogue.historiques().stream().map(HistoriqueDD52::identifiant).toList()));
        int heritages = 0;
        for (var espece : catalogue.especes()) for (var h : espece.configuration().heritages().values()) {
            var c = creation(espece.identifiant(),h.identifiant()); assertTrue(c.estTerminee()); var f = c.finaliser();
            assertEquals(h.identifiant(),f.mecanique().heritage().identifiant());
            assertTrue(f.resistancesActives().containsAll(h.resistances()));
            assertTrue(f.sorts().containsAll(h.toursDeMagie()));
            assertTrue(f.sorts().containsAll(h.sortsPrepares()));
            assertFalse(f.aptitudesClasse().contains("DRACONIC_FLIGHT"));
            assertTrue(f.mecanique().effets().stream().noneMatch(e -> Set.of("DRACONIC_FLIGHT","LARGE_FORM").contains(e.identifiant())));
            heritages++;
        }
        assertEquals(24,heritages);
    }
    @Test void leSouffleDraconiqueEtSesResistancesDependentDeLAscendance() {
        var f = creation("DRAGONBORN","NOIR").finaliser(); assertTrue(f.resistancesActives().contains("ACIDE"));
        var souffle = f.souffleDraconique("CONE_15",7); assertEquals("ACIDE",souffle.typeDegats()); assertEquals(3,souffle.degatsSiSauvegardeReussie());
        assertEquals(10+f.modificateurs().get(CaracteristiqueDD52.CONSTITUTION),souffle.difficulteDexterite());
        f.souffleDraconique("LIGNE_30_5",1); assertThrows(ViolationRegles.class,() -> f.souffleDraconique("CONE_15",1));
        f.reposCourt(); assertThrows(ViolationRegles.class,() -> f.souffleDraconique("CONE_15",1)); f.reposLong(); f.souffleDraconique("CONE_15",1);
        var rouge = creation("DRAGONBORN","ROUGE").finaliser(); assertTrue(rouge.resistancesActives().contains("FEU"));
    }
    @Test void lesTroisLigneesElfiquesOntLeursValeursEtLaTranse() {
        var drow = creation("ELF","DROW").finaliser(); assertEquals(120,drow.mecanique().visionDansLeNoirPieds()); assertTrue(drow.sorts().contains("LUMIERES_DANSANTES"));
        assertTrue(drow.immuniteSommeilMagique()); assertEquals(4,drow.dureeReposLongHeures());
        assertTrue(drow.avantageSauvegarde(CaracteristiqueDD52.SAGESSE,"CHARME"));
        var bois = creation("ELF","ELFE_SYLVESTRE").finaliser(); assertTrue(bois.sorts().contains("DRUIDISME"));
        // Force 8 : cotte de mailles -10 pieds, appliqué après les 35 pieds de la lignée.
        assertEquals(25,bois.mecanique().vitessePieds());
        var haut = creation("ELF","HAUT_ELFE").finaliser(); assertTrue(haut.sorts().contains("PRESTIDIGITATION"));
        assertThrows(ViolationRegles.class,() -> haut.remplacerTourHautElfe("TRAIT_DE_FEU"));
        haut.reposLong(); haut.remplacerTourHautElfe("TRAIT_DE_FEU"); assertTrue(haut.sorts().contains("TRAIT_DE_FEU")); assertFalse(haut.sorts().contains("PRESTIDIGITATION"));
        haut.lancerSort("MAGIE_ESPECE_ELF","TRAIT_DE_FEU",ModeLancementDD52.A_VOLONTE);
        assertThrows(ViolationRegles.class,() -> haut.remplacerTourHautElfe("REPARATION"));
    }
    @Test void lesGnomesOntLeurMagieEtLeursSauvegardes() {
        var f = creation("GNOME","GNOME_DES_FORETS").finaliser(); assertEquals("PETITE",f.mecanique().taille());
        for (var car : Set.of(CaracteristiqueDD52.INTELLIGENCE,CaracteristiqueDD52.SAGESSE,CaracteristiqueDD52.CHARISME)) assertTrue(f.avantageSauvegarde(car,null));
        assertFalse(f.avantageSauvegarde(CaracteristiqueDD52.CONSTITUTION,null));
        f.lancerSort("MAGIE_ESPECE_GNOME","COMMUNICATION_AVEC_LES_ANIMAUX",ModeLancementDD52.GRATUIT); f.lancerSort("MAGIE_ESPECE_GNOME","COMMUNICATION_AVEC_LES_ANIMAUX",ModeLancementDD52.GRATUIT);
        assertThrows(ViolationRegles.class,() -> f.lancerSort("MAGIE_ESPECE_GNOME","COMMUNICATION_AVEC_LES_ANIMAUX",ModeLancementDD52.GRATUIT));
        f.lancerSort("MAGIE_ESPECE_GNOME","COMMUNICATION_AVEC_LES_ANIMAUX",ModeLancementDD52.RITUEL);
        f.reposCourt(); assertEquals(0,f.ressources().disponibles().get("MAGIE_ESPECE")); f.reposLong(); assertEquals(2,f.ressources().disponibles().get("MAGIE_ESPECE"));
        assertEquals(CaracteristiqueDD52.SAGESSE,f.mecanique().magie().getFirst().caracteristique());
    }
    @Test void lesMecanismesGnomesRespectentLaLimiteEtLExpiration() {
        var f = creation("GNOME","GNOME_DES_ROCHES").finaliser();
        var premier = f.creerMecanisme("Jouet","Effet visuel inoffensif",NOW); f.creerMecanisme("Briquet","Allumer une bougie",NOW); f.creerMecanisme("Musique","Son inoffensif",NOW);
        assertEquals(5,premier.classeArmure()); assertEquals(1,premier.pointsVie());
        assertThrows(ViolationRegles.class,() -> f.creerMecanisme("Quatrième","Son",NOW));
        f.demonterMecanisme(premier.id()); f.creerMecanisme("Autre","Son",NOW);
        assertTrue(f.mecanismes(NOW.plus(Duration.ofHours(8))).isEmpty()); f.creerMecanisme("Après expiration","Son",NOW.plus(Duration.ofHours(8)));
    }
    @Test void chaqueAscendanceDeGeantPossedeSonPouvoirEtSaReserve() {
        var nuages = creation("GOLIATH","NUAGES").finaliser(); assertThrows(ViolationRegles.class,() -> nuages.enjambeeGeantNuages(31,true));
        nuages.enjambeeGeantNuages(30,true); nuages.enjambeeGeantNuages(0,true); assertThrows(ViolationRegles.class,() -> nuages.enjambeeGeantNuages(1,true));
        nuages.reposCourt(); assertEquals(0,nuages.ressources().disponibles().get("ASCENDANCE_GIGANTE")); nuages.reposLong(); assertEquals(2,nuages.ressources().disponibles().get("ASCENDANCE_GIGANTE"));
        assertTrue(nuages.avantageFinAgrippe()); assertEquals(240,nuages.capaciteChargeLivres());
        assertEquals(7,creation("GOLIATH","FEU").finaliser().brulureGeantFeu(7));
        assertEquals(5,creation("GOLIATH","GIVRE").finaliser().froidGeantGivre(5));
        var collines = creation("GOLIATH","COLLINES").finaliser(); assertThrows(ViolationRegles.class,() -> collines.culbuteGeantCollines(false)); collines.culbuteGeantCollines(true);
        var pierre = creation("GOLIATH","PIERRE").finaliser(); assertEquals(6+pierre.modificateurs().get(CaracteristiqueDD52.CONSTITUTION),pierre.enduranceGeantPierre(6));
        var tempete = creation("GOLIATH","TEMPETE").finaliser(); assertThrows(ViolationRegles.class,() -> tempete.tonnerreGeantTempete(4,61)); assertEquals(4,tempete.tonnerreGeantTempete(4,60));
    }
    @Test void leHalfelinEtLOrcOntLeursTraitsActifs() {
        var h = creation("HALFELIN",null).finaliser(); assertEquals(15,h.relancerChance(1,15)); assertThrows(ViolationRegles.class,() -> h.relancerChance(2,15));
        assertTrue(h.avantageSauvegarde(CaracteristiqueDD52.SAGESSE,"EFFRAYE"));
        var o = creation("ORC",null).finaliser(); o.adrenaline(); o.adrenaline(); assertEquals(2,o.pointsVieTemporaires());
        assertThrows(ViolationRegles.class,o::adrenaline); o.reposCourt(); assertEquals(2,o.ressources().disponibles().get("POUSSEE_D_ADRENALINE"));
        int pv = o.pointsVie(); o.subirDegats(3,"FEU"); assertEquals(pv-1,o.pointsVie()); assertEquals(0,o.pointsVieTemporaires());
        o.subirDegats(o.pointsVie(),"FEU"); assertThrows(ViolationRegles.class,() -> o.enduranceImplacable(true)); o.enduranceImplacable(false); assertEquals(1,o.pointsVie());
        o.subirDegats(1,"FEU"); assertThrows(ViolationRegles.class,() -> o.enduranceImplacable(false)); o.reposLong(); assertEquals(1,o.ressources().disponibles().get("ACHARNEMENT"));
    }
    @Test void unHeritageManquantOuUneCompetenceElfiqueHorsListeNeModifiePasLaCreation() {
        var c = noyau("FIGHTER","ELF","CRIMINEL"); var p = preparation(c); var avant = c.details(); var meta = c.metadonnees();
        var sansHeritage = new PreparationFicheDD52(p.identite(),p.capacites(),p.dons(),p.sorts(),p.equipementClasse(),p.armurePortee(),p.bouclierEquipe(),p.outilEquipementClasse());
        assertThrows(ViolationRegles.class,() -> c.choisirPreparation(sansHeritage,NOW));
        var a = p.capacites(); var faux = new ChoixCapacitesDD52(a.ordre(),a.styleCombat(),a.invocation(),a.expertises(),a.bottesArmes(),a.outilsClasse(),a.outilsHistorique(),Set.of("ARCANES"),a.langueRoublard());
        assertThrows(ViolationRegles.class,() -> c.choisirPreparation(new PreparationFicheDD52(p.identite(),faux,p.dons(),p.sorts(),p.equipementClasse(),p.armurePortee(),p.bouclierEquipe(),p.outilEquipementClasse(),p.heritage()),NOW));
        assertThrows(ViolationRegles.class,() -> c.choisirPreparation(new PreparationFicheDD52(p.identite(),a,p.dons(),p.sorts(),p.equipementClasse(),p.armurePortee(),p.bouclierEquipe(),p.outilEquipementClasse(),new SelectionHeritageDD52("DROW",CaracteristiqueDD52.FORCE)),NOW));
        assertSame(avant,c.details()); assertSame(meta,c.metadonnees());
    }
    @Test void lesTroisHeritagesFielonsAccordentLeurResistanceEtLeursDeuxToursAuNiveauUn() {
        var types = Map.of("ABYSSAL","POISON","CHTONIEN","NECROTIQUES","INFERNAL","FEU");
        var tours = Map.of("ABYSSAL","BOUFFEE_DE_POISON","CHTONIEN","CONTACT_GLACIAL","INFERNAL","TRAIT_DE_FEU");
        for (String id : types.keySet()) {
            var f = creation("TIEFLING",id).finaliser();
            assertTrue(f.resistancesActives().contains(types.get(id))); assertTrue(f.sorts().containsAll(Set.of("THAUMATURGIE",tours.get(id))));
            f.lancerSort("MAGIE_ESPECE_TIEFLING",tours.get(id),ModeLancementDD52.A_VOLONTE);
            assertThrows(ViolationRegles.class,() -> f.lancerSort("MAGIE_ESPECE_TIEFLING","REPRESAILLES_INFERNALES",ModeLancementDD52.GRATUIT));
        }
    }
}
