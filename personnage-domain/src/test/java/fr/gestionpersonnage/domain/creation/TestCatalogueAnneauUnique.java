package fr.gestionpersonnage.domain.creation;
import fr.gestionpersonnage.domain.anneauunique2.*;
import fr.gestionpersonnage.domain.anneauunique2.creation.*;
import fr.gestionpersonnage.domain.ViolationRegles;
import java.time.Instant;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TestCatalogueAnneauUnique {
    private static final Instant NOW=Instant.parse("2026-12-12T10:00:00Z");
    private CreationPersonnageAnneauUnique2 creation(String id) { return new TestFinalisationAnneauUnique().creation(id); }
    private ChoixEquipement selection(String armure,String bouclier,String... armes) {
        return new ChoixEquipement(null,List.of("Corde","Pipe"),new SelectionEquipement(List.of(armes),armure,null,bouclier));
    }
    @Test void leServeurResoutLesValeursEtRefuseLesFalsificationsAvantTouteMutation() {
        var c=creation("HOBBITS"); var avant=c.details(); var version=c.version();
        var faux=new Arme("Arc",Competence.ARCS,99,14,2,Set.of("DISTANCE","DEUX_MAINS"));
        assertThrows(ViolationRegles.class,()->c.appliquerChoix(new ChoixEquipement(new EquipementCombat(List.of(faux),null,null,null),List.of("Corde","Pipe")),NOW));
        assertThrows(ViolationRegles.class,()->c.appliquerChoix(selection(null,null,"ARC","FAUX"),NOW));
        assertThrows(ViolationRegles.class,()->c.appliquerChoix(selection(null,null,"ARC","GRAND_ARC","EPEE_COURTE"),NOW));
        assertSame(avant,c.details()); assertEquals(version,c.version());
        c.appliquerChoix(selection("CHEMISE_DE_MAILLES","BOUCLIER","ARC","EPEE_COURTE"),NOW);
        assertEquals(2,c.donnees().preparation().equipement().armes().getFirst().charge());
        assertEquals(3,c.donnees().preparation().equipement().armure().protection());
        assertEquals(2,c.donnees().preparation().equipement().bouclier().bonusParade());
    }
    @Test void controleLesSeuilsDeRichesseEtLesRestrictionsCulturelles() {
        var hobbit=creation("HOBBITS");
        assertThrows(ViolationRegles.class,()->hobbit.appliquerChoix(selection("COTTE_DE_MAILLES",null,"ARC","EPEE_COURTE"),NOW));
        assertThrows(ViolationRegles.class,()->hobbit.appliquerChoix(selection(null,null,"GRAND_ARC","EPEE_COURTE"),NOW));
        var elfe=creation("ELVES_OF_LINDON");
        assertThrows(ViolationRegles.class,()->elfe.appliquerChoix(new ChoixEquipement(null,List.of("Pipe"),new SelectionEquipement(List.of("ARC","EPEE_COURTE"),"CHEMISE_DE_MAILLES",null,null)),NOW));
        var bardide=creation("BARDINGS");
        bardide.appliquerChoix(new ChoixEquipement(null,List.of("Corde","Pipe","Lampe"),new SelectionEquipement(List.of("ARC","EPEE_COURTE"),"COTTE_DE_MAILLES","CASQUE","GRAND_BOUCLIER")),NOW);
        assertEquals(4,bardide.donnees().preparation().equipement().armure().protection());
        var nain=creation("DWARVES_OF_DURINS_FOLK");
        assertThrows(ViolationRegles.class,()->nain.appliquerChoix(new ChoixEquipement(null,List.of("Corde","Pipe","Lampe"),new SelectionEquipement(List.of("ARC","EPEE_COURTE"),null,null,"GRAND_BOUCLIER")),NOW));
    }
    @Test void lesArmesDeBagarreNeCreentPasUneFausseCompetenceEtLesDeuxMainsSontConservees() {
        var c=creation("HOBBITS"); c.appliquerChoix(selection(null,null,"ARC","EPEE_COURTE","DAGUE"),NOW);
        var dague=c.donnees().preparation().equipement().armes().getLast(); assertNull(dague.competence()); assertTrue(dague.bagarre()); assertEquals(14,dague.blessure());
        c.appliquerChoix(new ChoixRecompense(Recompense.FELL,CibleRecompense.ARME,2),NOW); assertEquals(16,c.finaliser().getEquipementCombat().armes().getLast().blessure());
        var e=CatalogueEquipement.resoudre(new SelectionEquipement(List.of("EPEE_LONGUE"),null,null,null));
        var recompense=RecompensesCreation.appliquer(e,new ChoixRecompense(Recompense.FELL,CibleRecompense.ARME,0));
        assertEquals(18,recompense.armes().getFirst().blessure()); assertEquals(20,recompense.armes().getFirst().blessureAvecDeuxMains());
    }
    @Test void lesMonturesEtLanguesOptionnellesSontIndependantesDesAutresChoix() {
        var c=creation("HOBBITS"); c.appliquerChoix(new ChoixMonture("PONEY","Pompon"),NOW);
        c.appliquerChoix(new ChoixLangues(Set.of("SINDARIN","QUENYA")),NOW);
        c.appliquerChoix(new ChoixVertu(Vertu.CONFIDENCE,Set.of(),null),NOW);
        var f=c.finaliser(); assertEquals(1,f.getMonture().vigueur()); assertEquals(10,f.getMonture().capaciteTresor());
        assertEquals("Pompon",f.getMonture().nom()); assertEquals(Set.of("Langue commune","Sindarin","Quenya"),f.getLangues());
        assertThrows(ViolationRegles.class,()->c.appliquerChoix(new ChoixLangues(Set.of("LANGUE_COMMUNE")),NOW));
        assertThrows(ViolationRegles.class,()->c.appliquerChoix(new ChoixLangues(Set.of("FAUX")),NOW));
        c.appliquerChoix(new ChoixMonture("AUCUNE",null),NOW); c.appliquerChoix(new ChoixLangues(Set.of()),NOW);
        assertNull(c.finaliser().getMonture()); assertEquals(Set.of("Langue commune"),c.finaliser().getLangues());
        var elfe=creation("ELVES_OF_LINDON"); assertThrows(ViolationRegles.class,()->elfe.appliquerChoix(new ChoixMonture("CHEVAL",null),NOW));
        var bardide=creation("BARDINGS"); bardide.appliquerChoix(new ChoixMonture("CHEVAL",null),NOW); assertEquals(2,bardide.finaliser().getMonture().vigueur());
    }
    @Test void lesLibellesSontFrancaisEtLesIdentifiantsDeVocationRestentCompatibles() {
        assertEquals("Protecteur",Vocation.WARDEN.getNom()); assertEquals("Voie du désespoir",Vocation.WARDEN.getVoieOmbre());
        assertEquals("Acéré",Recompense.KEEN.getNom()); assertEquals("Maîtrise",Vertu.MASTERY.getNom());
        assertEquals(AvantageCulturel.SENS_HOBBIT,AvantageCulturel.depuis("Hobbit-sense"));
        assertEquals("Sens hobbit",CatalogueCulturesCreation.livreDeBase().pourIdentifiant("HOBBITS").reglesCulturelles().avantageCulturel());
        assertTrue(CatalogueCulturesCreation.livreDeBase().pourIdentifiant("HOBBITS").reglesCulturelles().particularitesProposees().contains("Joyeux"));
    }
    @Test void leGuideExposeLesRestrictionsEtLesCoutsUtilisesParLesFormulaires() {
        var options = ReglesCreation.options(CatalogueCulturesCreation.livreDeBase());
        assertTrue(options.equipmentByCulture().get("HOBBITS").contains("ARC"));
        assertFalse(options.equipmentByCulture().get("HOBBITS").contains("GRAND_ARC"));
        assertFalse(options.equipmentByCulture().get("HOBBITS").contains("GRAND_BOUCLIER"));
        assertEquals(2, options.skillRanks().get(RangCompetence.APPRENTI));
        var arcs = options.experienceCosts().get(Competence.ARCS);
        var epees = options.experienceCosts().get(Competence.EPEES);
        assertEquals(options.experienceBudget(), arcs.get(3) - arcs.get(2) + epees.get(2) - epees.get(1));
        assertEquals(Set.of(CibleRecompense.ARME), options.rewardTargets().get(Recompense.KEEN));
        assertTrue(options.livingStandards().indexOf(NiveauDeVie.COURANT) < options.livingStandards().indexOf(NiveauDeVie.PROSPERE));
    }

}
