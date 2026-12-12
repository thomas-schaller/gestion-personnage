package fr.gestionpersonnage.domain.anneauunique2;

import fr.gestionpersonnage.domain.ViolationRegles;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class TestFichePersonnage {
    private FichePersonnageAnneauUnique2 fiche() {
        return fiche(Map.of(Competence.VOYAGE, RangCompetence.APPRENTI, Competence.EPEES, RangCompetence.APPRENTI));
    }

    private FichePersonnageAnneauUnique2 fiche(Map<Competence, RangCompetence> competences) {
        return new FichePersonnageAnneauUnique2("Bilbo", 35, new Culture("Hobbits de la Comté"),
                "Avantage culturel", new Attributs(3, 6, 5), new CaracteristiquesDerivees(21, 16, 17),
                21, 16, 17, competences, Set.of("Curieux"), Vocation.WARDEN,
                10, Map.of("Voyage", 2), List.of("Corde"), 1, 1,
                List.of("Récompense de départ"), List.of("Vertu de départ"), Set.of(Competence.VOYAGE),
                EquipementCombat.sansEquipement(), NiveauDeVie.COURANT, Set.of("Commun"), "Une histoire");
    }

    @Test
    void initialiseCopieEtPermetDeModifierLesCompetencesSansValeurNulle() {
        var source = new EnumMap<Competence, RangCompetence>(Competence.class);
        source.put(Competence.VOYAGE, RangCompetence.APPRENTI);
        var fiche = fiche(source);
        source.clear();
        assertEquals(Competence.values().length, fiche.getCompetences().size());
        assertEquals(RangCompetence.APPRENTI, fiche.getCompetence(Competence.VOYAGE));
        assertEquals(RangCompetence.AUCUNE, fiche.getCompetence(Competence.SOINS));
        var copie = fiche.getCompetences();
        fiche.setCompetences(Competence.VOYAGE, RangCompetence.LEGENDAIRE);
        assertEquals(6, fiche.getCompetence(Competence.VOYAGE).getValeur());
        assertEquals(RangCompetence.APPRENTI, copie.get(Competence.VOYAGE));
        // Le rejet de cette opération invalide est précisément le comportement testé.
        //noinspection DataFlowIssue
        assertThrows(UnsupportedOperationException.class, copie::clear);
        assertThrows(ViolationRegles.class, () -> fiche.setCompetences(Competence.VOYAGE, null));
        assertEquals(RangCompetence.LEGENDAIRE, fiche.getCompetence(Competence.VOYAGE));
    }

    @Test
    void distingueLesCompetencesFavoritesDesCompetencesDeCombat() {
        var fiche = fiche();
        assertTrue(fiche.estCompetenceFavorite(Competence.VOYAGE));
        assertFalse(fiche.estCompetenceFavorite(Competence.EPEES));
        assertThrows(ViolationRegles.class, () -> fiche.setCompetencesFavorites(Set.of(Competence.EPEES)));
        assertEquals(Set.of(Competence.VOYAGE), fiche.getCompetencesFavorites());
        // Le rejet de cette opération invalide est précisément le comportement testé.
        //noinspection DataFlowIssue
        assertThrows(UnsupportedOperationException.class, () -> fiche.getCompetencesFavorites().clear());
    }

    @Test
    void lesSeuilsSuiventLesAttributsSansChampDesynchronise() {
        var fiche = fiche();
        assertEquals(new SeuilsReussite(17, 14, 15), fiche.getSeuilsReussite());
        fiche.setAttributs(new Attributs(4, 7, 6));
        assertEquals(new SeuilsReussite(16, 13, 14), fiche.getSeuilsReussite());
        // Le rejet de cette opération invalide est précisément le comportement testé.
        //noinspection DataFlowIssue
        assertThrows(ViolationRegles.class, () -> fiche.setAttributs(null));
        assertEquals(new SeuilsReussite(16, 13, 14), fiche.getSeuilsReussite());
    }

    @Test
    void lEpuisementPrendEnCompteLaFatigueEtLesChargesNonNegatives() {
        var fiche = fiche();
        fiche.setCharge(20);
        assertFalse(fiche.estEpuise());
        fiche.setFatigue(1);
        assertEquals(21, fiche.getChargeTotale());
        assertTrue(fiche.estEpuise());
        fiche.setFatigue(0);
        assertFalse(fiche.estEpuise());
        assertThrows(ViolationRegles.class, () -> fiche.setCharge(-1));
        assertThrows(ViolationRegles.class, () -> fiche.setFatigue(-1));
        assertEquals(20, fiche.getCharge());
        assertEquals(0, fiche.getFatigue());
    }

    @Test
    void lOmbreTemporaireLesCicatricesEtLaVoieSontDistinctes() {
        var fiche = fiche();
        fiche.setValeurOmbre(14);
        fiche.setCicatricesOmbre(1);
        assertEquals(15, fiche.getOmbreTotale());
        assertFalse(fiche.estMelancolique());
        fiche.setCicatricesOmbre(2);
        assertTrue(fiche.estMelancolique());
        fiche.setValeurOmbre(0);
        assertEquals(2, fiche.getOmbreTotale());
        assertFalse(fiche.estMelancolique());
        fiche.setDefautsOmbre(Set.of("Un défaut"));
        assertEquals(Set.of("Un défaut"), fiche.getDefautsOmbre());
        assertEquals("Voie du désespoir", fiche.getVoieOmbre());
        fiche.setVocation(Vocation.CAPTAIN);
        assertEquals("Attrait du pouvoir", fiche.getVoieOmbre());
        assertThrows(ViolationRegles.class, () -> fiche.setValeurOmbre(-1));
        assertThrows(ViolationRegles.class, () -> fiche.setCicatricesOmbre(-1));
        assertEquals(2, fiche.getOmbreTotale());
    }

    @Test
    void suitLaBlessureSaDureeEtLInconscienceIndependamment() {
        var fiche = fiche();
        assertFalse(fiche.estBlesse());
        fiche.setBlessure(new Blessure("Blessure au bras", 4));
        assertTrue(fiche.estBlesse());
        assertEquals(4, fiche.getBlessure().joursRestants());
        assertFalse(fiche.estInconscient());
        fiche.setEndurance(0);
        assertTrue(fiche.estInconscient());
        fiche.guerirBlessure();
        assertFalse(fiche.estBlesse());
        assertTrue(fiche.estInconscient());
        assertThrows(ViolationRegles.class, () -> new Blessure("Blessure", -1));
    }

    @Test
    void lesRessourcesRestentBorneesEtPeuventEtreAbaisseesAvecLeursMaxima() {
        var fiche = fiche();
        assertThrows(ViolationRegles.class, () -> fiche.setEndurance(22));
        assertThrows(ViolationRegles.class, () -> fiche.setEspoir(17));
        assertEquals(21, fiche.getEndurance());
        assertEquals(16, fiche.getEspoir());
        var nouveauxMaxima = new CaracteristiquesDerivees(10, 8, 12);
        assertThrows(ViolationRegles.class, () -> fiche.setCaracteristiquesDerivees(nouveauxMaxima));
        assertEquals(21, fiche.enduranceMax());
        fiche.modifierCaracteristiquesEtRessources(nouveauxMaxima, 10, 8);
        assertEquals(10, fiche.enduranceMax());
        assertEquals(10, fiche.getEndurance());
        assertEquals(8, fiche.getEspoir());
    }

    @Test
    void calculeChargeParadeEtProtectionDepuisLEquipementPorteSansDoubleComptage() {
        var armes = new ArrayList<>(List.of(new Arme("Épée", Competence.EPEES, 5, 16, 2, Set.of("Qualité"))));
        var combat = new EquipementCombat(armes, new Armure("Armure", 2, 6),
                new Casque("Casque", 1, 4), new Bouclier("Bouclier", 2, 4));
        armes.clear();
        var fiche = fiche();
        fiche.setEquipementCombat(combat);
        fiche.setCharge(1);
        fiche.setFatigue(4);
        assertEquals(1, fiche.getEquipementCombat().armes().size());
        assertEquals(5, fiche.getEquipementCombat().armes().getFirst().degats());
        assertEquals(16, fiche.getEquipementCombat().armes().getFirst().blessure());
        assertEquals(17, fiche.getCharge());
        assertEquals(21, fiche.getChargeTotale());
        assertTrue(fiche.estEpuise());
        assertEquals(19, fiche.getParade());
        assertEquals(3, fiche.getProtection());
        fiche.setBonusParadeAutres(1);
        fiche.setBonusProtectionAutres(1);
        assertEquals(20, fiche.getParade());
        assertEquals(4, fiche.getProtection());
        fiche.setEquipementCombat(EquipementCombat.sansEquipement());
        assertEquals(1, fiche.getCharge());
        assertEquals(18, fiche.getParade());
        assertEquals(1, fiche.getProtection());
        assertFalse(fiche.estEpuise());
        assertThrows(ViolationRegles.class, () -> new Arme("Arme", Competence.VOYAGE, 5, 16, 2, Set.of()));
        assertThrows(ViolationRegles.class, () -> new Bouclier("Bouclier", 2, -1));
        // Le rejet de cette opération invalide est précisément le comportement testé.
        //noinspection DataFlowIssue
        assertThrows(UnsupportedOperationException.class, () -> combat.armes().clear());
    }

    @Test
    void lesDeuxBudgetsDeProgressionSontSeparesEtNePeuventPasEtreSurDepenses() {
        var fiche = fiche();
        fiche.setPointsCompetence(8);
        fiche.setPointsAventure(5);
        fiche.depenserPointsCompetence(4);
        fiche.depenserPointsAventure(3);
        assertEquals(4, fiche.getPointsCompetence());
        assertEquals(2, fiche.getPointsAventure());
        assertEquals(10, fiche.experienceAcquise());
        assertThrows(ViolationRegles.class, () -> fiche.depenserPointsCompetence(5));
        assertThrows(ViolationRegles.class, () -> fiche.depenserPointsAventure(3));
        assertEquals(4, fiche.getPointsCompetence());
        assertEquals(2, fiche.getPointsAventure());
        fiche.setVaillance(6);
        fiche.setSagesse(6);
        assertThrows(ViolationRegles.class, () -> fiche.setVaillance(7));
        assertThrows(ViolationRegles.class, () -> fiche.setSagesse(7));
    }

    @Test
    void conserveLaVieDuPersonnageEtPartageLaCommunauteAvecLaCompagnie() {
        var premier = fiche();
        var second = fiche();
        second.setNom("Compagnon");
        var compagnie = new Compagnie("Les voyageurs", "Un garant", "Un refuge", 2);
        premier.setCompagnie(compagnie);
        second.setCompagnie(compagnie);
        premier.setCompagnonDeCommunaute(second);
        premier.setTresor(3);
        premier.setNiveauDeVie(NiveauDeVie.PROSPERE);
        premier.setHistoire("Nouvelle histoire");
        premier.setLangues(Set.of("Commun", "Une autre langue"));
        assertEquals(3, premier.getTresor());
        assertEquals(NiveauDeVie.PROSPERE, premier.getNiveauDeVie());
        assertEquals("Nouvelle histoire", premier.getHistoire());
        assertEquals(2, premier.getLangues().size());
        assertSame(second, premier.getCompagnonDeCommunaute());
        compagnie.depenserPointsCommunaute(1);
        assertEquals(1, premier.getCompagnie().getPointsCommunaute());
        assertEquals(1, second.getCompagnie().getPointsCommunaute());
        assertEquals("Un garant", premier.getCompagnie().getGarant());
        assertEquals("Un refuge", premier.getCompagnie().getRefuge());
        assertThrows(ViolationRegles.class, () -> compagnie.depenserPointsCommunaute(2));
        assertThrows(ViolationRegles.class, () -> compagnie.setScoreCommunaute(0));
        assertEquals(2, compagnie.getScoreCommunaute());
        assertEquals(1, compagnie.getPointsCommunaute());
        assertThrows(ViolationRegles.class, () -> premier.setCompagnonDeCommunaute(premier));
        assertSame(second, premier.getCompagnonDeCommunaute());
        assertThrows(ViolationRegles.class, () -> premier.setTresor(-1));
        assertThrows(ViolationRegles.class, () -> premier.setLangues(Set.of()));
    }
}
