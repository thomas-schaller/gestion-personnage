package fr.gestionpersonnage.domain.dnd52;

import fr.gestionpersonnage.domain.ViolationRegles;
import fr.gestionpersonnage.domain.dnd52.creation.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import static fr.gestionpersonnage.domain.dnd52.CaracteristiqueDD52.*;
import static fr.gestionpersonnage.domain.dnd52.ExemplesCreationDD52.*;
import static org.junit.jupiter.api.Assertions.*;

class TestHistoriquesManuelJoueur {
    @Test void lesDouzeComplementsSAjoutentAuxQuatreHistoriquesDuSrdSansLesRemplacer() {
        var srd = CatalogueCreationDD52.srd(); var complet = CatalogueCreationDD52.manuelJoueur();
        assertEquals(4, srd.historiques().size()); assertEquals(16, complet.historiques().size());
        for (var h : srd.historiques()) assertSame(h, complet.historique(h.identifiant()));
        for (var h : complet.historiques()) {
            var config = h.configuration();
            assertEquals(3, h.abilities().size());
            assertEquals(2, config.competencesMaitrisees().size());
            assertTrue(ConfigurationsSRDDD52.COMPETENCES.containsAll(config.competencesMaitrisees()));
            assertTrue(CatalogueOutilsDD52.tous().containsAll(config.outilsMaitrises()));
            assertTrue(CatalogueOutilsDD52.CATEGORIES.keySet().containsAll(config.choixOutils().categories()));
            assertEquals(1, config.outilsMaitrises().size() + config.choixOutils().nombre());
            assertTrue(CatalogueDonsOrigineDD52.IDENTIFIANTS.contains(config.donOrigine()));
            assertEquals(config, ConfigurationsSRDDD52.historique(h.identifiant()));
            if (!srd.historiques().contains(h)) assertEquals(config, ConfigurationsManuelJoueur.historique(h.identifiant()));
            assertEquals(List.of("A", "B"), config.equipementsProposes().stream().map(OptionEquipementDD52::identifiant).toList());
            assertEquals(50, config.equipementsProposes().get(1).piecesOr());
            assertTrue(config.equipementsProposes().get(1).objets().isEmpty());
        }
        assertEquals(Set.of(FORCE, INTELLIGENCE, CHARISME), HistoriqueDD52.NOBLE.abilities());
        assertTrue(HistoriqueDD52.GUIDE.configuration().equipementsProposes().getFirst().objets().contains("Outils de cartographe"));
        assertFalse(HistoriqueDD52.SCRIBE.configuration().equipementsProposes().getFirst().objets().contains("Robe"));
        assertThrows(IllegalArgumentException.class, () -> ConfigurationsSRDDD52.historique("INCONNU"));
    }

    @Test void lesDeuxLotsDesSeizeHistoriquesSontFinalisablesEtLeJeuDuVoyageurNeDonnePasDeMaitrise() {
        for (var h : CatalogueCreationDD52.manuelJoueur().historiques()) for (String lot : List.of("A", "B")) {
            var c = noyau("FIGHTER", "DWARF", h.identifiant()); c.choisirEquipementHistorique(lot, NOW);
            c.choisirPreparation(preparation(c), NOW); var f = c.finaliser();
            assertTrue(f.dons().contains(h.configuration().donOrigine()));
            assertFalse(f.equipement().stream().anyMatch(objet -> objet.contains("(au choix)")));
            if (h == HistoriqueDD52.VOYAGEUR) {
                assertEquals(lot.equals("A"), f.equipement().contains("JEU_DE_DES"));
                assertFalse(f.maitrises().contains("JEU_DE_DES"));
            }
            if (lot.equals("A") && h.configuration().choixOutils().nombre() > 0) {
                assertTrue(f.equipement().containsAll(c.donnees().preparation().capacites().outilsHistorique()));
            }
        }
    }

    @Test void lesDonsAppliquentLesPvLaChanceLesAttaquesEtLesOutils() {
        var fermier = noyau("FIGHTER", "DWARF", "FERMIER"); fermier.choisirPreparation(preparation(fermier), NOW);
        var f = fermier.finaliser(); assertEquals(fermier.calculerValeurs().baseHitPoints() + 2, f.pointsVie());
        f.setPointsVie(0); f.reposLong(); assertEquals(f.mecanique().pointsVieMaximum(), f.pointsVie());
        var marchand = noyau("FIGHTER", "DWARF", "MARCHAND"); marchand.choisirPreparation(preparation(marchand), NOW);
        var m = marchand.finaliser(); assertEquals(2, m.ressources().disponibles().get("CHANCEUX"));
        m.ressources().depenser("CHANCEUX", 2); m.reposCourt(); assertEquals(0, m.ressources().disponibles().get("CHANCEUX"));
        m.reposLong(); assertEquals(2, m.ressources().disponibles().get("CHANCEUX"));
        for (String classe : List.of("FIGHTER", "MONK")) {
            var marin = noyau(classe, "DWARF", "MARIN"); marin.choisirPreparation(preparation(marin), NOW);
            var fiche = marin.finaliser(); assertTrue(fiche.maitrises().contains("ARMES_IMPROVISEES"));
            assertEquals(classe.equals("MONK") ? "1d6" : "1d4", fiche.mecanique().attaques().getFirst().desDegats());
        }
        for (String historique : List.of("ARTISAN", "ARTISTE")) {
            var c = noyau("FIGHTER", "DWARF", historique); c.choisirPreparation(preparation(c), NOW);
            assertEquals(4, c.finaliser().mecanique().outils().size());
            assertEquals(1, c.donnees().preparation().capacites().outilsHistorique().size());
            assertEquals(3, c.donnees().preparation().dons().getFirst().maitrises().size());
        }
    }

    @Test void refuseLesOutilsDeDonHorsCategorieOuDejaMaitrisesEtLesJeuxAbsents() {
        for (String historique : List.of("ARTISAN", "ARTISTE")) {
            var c = noyau("FIGHTER", "DWARF", historique); var p = preparation(c);
            var faux = new SelectionDonDD52(p.dons().getFirst().identifiant(), null, Set.of(), null,
                    Set.of("KIT_DE_DEGUISEMENT", "KIT_D_HERBORISTE", "OUTILS_DE_NAVIGATEUR"));
            assertThrows(ViolationRegles.class, () -> c.choisirPreparation(avecDon(p, faux), NOW));
            var doublons = new TreeSet<>(p.dons().getFirst().maitrises()); doublons.remove(doublons.first());
            doublons.addAll(p.capacites().outilsHistorique());
            var doublon = new SelectionDonDD52(p.dons().getFirst().identifiant(), null, Set.of(), null, doublons);
            assertThrows(ViolationRegles.class, () -> c.choisirPreparation(avecDon(p, doublon), NOW));
        }
        var voyageur = noyau("FIGHTER", "DWARF", "VOYAGEUR"); var p = preparation(voyageur);
        var sansJeu = new PreparationFicheDD52(p.identite(), p.capacites(), p.dons(), p.sorts(), p.equipementClasse(),
                p.armurePortee(), p.bouclierEquipe(), p.outilEquipementClasse(), p.heritage());
        assertThrows(ViolationRegles.class, () -> voyageur.choisirPreparation(sansJeu, NOW));
    }

    private static PreparationFicheDD52 avecDon(PreparationFicheDD52 p, SelectionDonDD52 don) {
        return new PreparationFicheDD52(p.identite(), p.capacites(), List.of(don), p.sorts(), p.equipementClasse(),
                p.armurePortee(), p.bouclierEquipe(), p.outilEquipementClasse(), p.heritage(), p.outilEquipementHistorique());
    }
}
