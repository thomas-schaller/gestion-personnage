package fr.gestionpersonnage.domain.creation;

import fr.gestionpersonnage.domain.dnd52.*;
import fr.gestionpersonnage.domain.dnd52.creation.*;
import org.junit.jupiter.api.Test;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class TestLibellesDD52 {
    @Test void exposeTousLesOutilsEtCategoriesAvecLeursIdentifiantsFrancais() {
        var options = OptionsFinalisationDD52.srd();
        assertEquals(options.outils(), options.nomsOutils().keySet());
        assertEquals(options.outilsParCategorie().keySet(), options.nomsCategoriesOutils().keySet());
        assertEquals("Outils de voleur", options.nomsOutils().get("OUTILS_DE_VOLEUR"));
        assertTrue(options.nomsOutils().values().stream().noneMatch(String::isBlank));
        CatalogueOutilsDD52.verifier(Set.of("FLUTE"), new ChoixOutilsDD52(1, Set.of("INSTRUMENTS_DE_MUSIQUE")));
    }

    @Test void lesInventairesEtLesListesDeSortsRestentCoherents() {
        var lots = ConfigurationsSRDDD52.classe("FIGHTER").equipementsProposes();
        assertTrue(lots.getFirst().objets().contains(CatalogueArmesDD52.arme("EPEE_A_DEUX_MAINS").nom()));
        assertTrue(lots.getFirst().objets().contains("Cotte de mailles"));
        assertEquals("Lance", CatalogueArmesDD52.arme("LANCE").nom());
        assertEquals("Lance d’arçon", CatalogueArmesDD52.arme("LANCE_D_ARCON").nom());
        assertEquals("ATTAQUANT_SAUVAGE", ConfigurationsSRDDD52.historique("SOLDAT").donOrigine());
        assertEquals("VIGILANT", ConfigurationsSRDDD52.historique("CRIMINEL").donOrigine());
        assertEquals("CLERIC", FinalisationDD52.listeSortsInitiation("INITIE_A_LA_MAGIE_CLERC"));
        assertEquals("DRUID", FinalisationDD52.listeSortsInitiation("INITIE_A_LA_MAGIE_DRUIDE"));
        assertEquals("WIZARD", FinalisationDD52.listeSortsInitiation("INITIE_A_LA_MAGIE_MAGICIEN"));
    }

    @Test void lesMaitrisesFrancaisesConserventLesReglesDesArmesEtDesArmures() {
        var guerrier = ConfigurationsSRDDD52.classe("FIGHTER");
        assertEquals(Set.of("ARMURES_LEGERES", "ARMURES_INTERMEDIAIRES", "ARMURES_LOURDES", "BOUCLIERS"), guerrier.formationsArmures());
        assertTrue(guerrier.competencesProposees().containsAll(Set.of("ATHLETISME", "DRESSAGE", "HISTOIRE", "INTUITION", "SURVIE")));
        assertEquals(18, ConfigurationsSRDDD52.COMPETENCES.size());
        assertTrue(CatalogueArmesDD52.maitrisee(CatalogueArmesDD52.arme("EPEE_LONGUE"), Set.of("ARMES_DE_GUERRE")));
        assertTrue(CatalogueArmesDD52.maitrisee(CatalogueArmesDD52.arme("DAGUE"), Set.of("ARMES_COURANTES")));
        assertFalse(CatalogueArmesDD52.maitrisee(CatalogueArmesDD52.arme("EPEE_LONGUE"), Set.of("ARMES_COURANTES")));
        assertTrue(CatalogueArmesDD52.maitrisee(CatalogueArmesDD52.arme("CIMETERRE"), Set.of("ARMES_DE_GUERRE_LEGERES")));
        assertTrue(CatalogueArmesDD52.maitrisee(CatalogueArmesDD52.arme("RAPIERE"), Set.of("ARMES_DE_GUERRE_FINESSE_OU_LEGERES")));
        assertFalse(CatalogueArmesDD52.maitrisee(CatalogueArmesDD52.arme("EPEE_A_DEUX_MAINS"), Set.of("ARMES_DE_GUERRE_FINESSE_OU_LEGERES")));
        for (var arme : CatalogueArmesDD52.ARMES.values()) assertEquals(arme.botte(), CatalogueEffetsDD52.effet(arme.botte()).identifiant());
        assertEquals("SAPE", CatalogueArmesDD52.arme("EPEE_LONGUE").botte());
        assertTrue(CatalogueSortsDD52.sort("LUMIERE").classes().contains("WIZARD"));
        assertTrue(CatalogueSortsDD52.sort("BOUCLIER").classes().contains("WIZARD"));
    }

    @Test void tousLesSortsOntUnNomEtUnIdentifiantFrancaisSansChangerLesListesNiLesRituels() {
        var ids = CatalogueSortsDD52.sorts().stream().map(SortDD52::identifiant).collect(java.util.stream.Collectors.toSet());
        assertEquals(84, ids.size());
        assertEquals(ids, TraductionsSortsDD52.NOMS.keySet());
        assertEquals(ids, Set.copyOf(TraductionsSortsDD52.ANCIENS_IDENTIFIANTS.values()));
        assertEquals("Lumière", CatalogueSortsDD52.sort("LUMIERE").nom());
        assertEquals("Armure du mage", CatalogueSortsDD52.sort("ARMURE_DU_MAGE").nom());
        assertEquals("Poussière d’étoile", CatalogueSortsDD52.sort("POUSSIERE_D_ETOILE").nom());
        assertTrue(CatalogueSortsDD52.sort("APPEL_DE_FAMILIER").rituel());
        assertTrue(CatalogueSortsDD52.sort("APPEL_DE_FAMILIER").classes().contains("WIZARD"));
        assertFalse(CatalogueSortsDD52.sort("TRAIT_DE_FEU").rituel());
        assertTrue(CatalogueArmesDD52.arme("DAGUE").profil().proprietes().contains("LEGERE"));
    }

    @Test void traduitLesCaracteristiquesEtLesArmes() {
        for (var c : CaracteristiqueDD52.values()) assertFalse(c.nom().isBlank());
        assertEquals("Dextérité", CaracteristiqueDD52.DEXTERITE.nom());
        assertEquals("Sagesse", CaracteristiqueDD52.SAGESSE.nom());
        assertEquals("Épée longue", CatalogueArmesDD52.arme("EPEE_LONGUE").nom());
        assertEquals("EPEE_LONGUE", CatalogueArmesDD52.arme("EPEE_LONGUE").identifiant());
    }
}
