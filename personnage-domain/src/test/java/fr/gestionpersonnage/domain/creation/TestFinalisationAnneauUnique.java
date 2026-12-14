package fr.gestionpersonnage.domain.creation;

import fr.gestionpersonnage.domain.ViolationRegles;
import fr.gestionpersonnage.domain.anneauunique2.*;
import fr.gestionpersonnage.domain.anneauunique2.creation.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import java.time.Instant;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class TestFinalisationAnneauUnique {
    private static final Instant NOW = Instant.parse("2026-12-11T00:00:00Z");
    CreationPersonnageAnneauUnique2 creation(String identifiant) {
        var culture = CatalogueCulturesCreation.livreDeBase().pourIdentifiant(identifiant);
        var c = new FabriqueCreationPersonnageAnneauUnique2().creer(UUID.randomUUID(), "Héros", NOW).choisirCulture(culture, NOW);
        if (identifiant.equals("RANGERS_OF_THE_NORTH")) c.choisirAvantageCulturel(Caracteristique.CORPS, NOW);
        c.choisirAttributs(1, NOW);
        var principal = culture.reglesCulturelles().combatsPrincipauxProposes().stream().sorted().findFirst().orElseThrow();
        var secondaire = Arrays.stream(Competence.values()).filter(v -> v.isEstCompetenceCombat() && v != principal).findFirst().orElseThrow();
        c.choisirCompetencesCulturelles(new ChoixCompetencesCulturelles(culture.reglesCulturelles().favoritesProposees().iterator().next(), principal, secondaire), NOW);
        c.choisirParticularites(new HashSet<>(culture.reglesCulturelles().particularitesProposees().stream().limit(2).toList()), NOW);
        c.choisirAge(40, NOW); c.choisirVocation(Vocation.WARDEN, NOW);
        c.appliquerChoix(new ChoixAptitudesVocation(Set.of(Competence.VIGILANCE, Competence.SOINS), null), NOW);
        c.appliquerChoix(new ChoixExperience(Map.of(principal, 3, secondaire, 2)), NOW);
        var armes = List.of(arme(principal), arme(secondaire));
        int objets = culture.reglesCulturelles().niveauDeVie() == NiveauDeVie.PROSPERE ? 3 : culture.reglesCulturelles().niveauDeVie() == NiveauDeVie.COURANT ? 2 : 1;
        c.appliquerChoix(new ChoixEquipement(new EquipementCombat(armes, CatalogueEquipement.ARTICLES.get("CORSELET_DE_CUIR").armure(), CatalogueEquipement.ARTICLES.get("CASQUE").casque(), CatalogueEquipement.ARTICLES.get("RONDELLE").bouclier()), List.of("Corde", "Pipe", "Lampe").subList(0, objets)), NOW);
        c.appliquerChoix(new ChoixVertu(Vertu.HARDINESS, Set.of(), null), NOW);
        c.appliquerChoix(new ChoixRecompense(Recompense.GRIEVOUS, CibleRecompense.ARME, 0), NOW);
        return c;
    }
    private Arme arme(Competence competence) {
        String id = switch(competence) { case ARCS -> "ARC"; case EPEES -> "EPEE_COURTE"; case HACHES -> "HACHE"; default -> "LANCE_COURTE"; };
        return CatalogueEquipement.ARTICLES.get(id).arme();
    }
    @Test void finaliseLesSixCulturesAvecDesRessourcesPleinesEtDesObjetsIndependants() {
        for (var culture : CatalogueCulturesCreation.livreDeBase().toutes()) {
            var c = creation(culture.identifiant()); assertTrue(c.estTerminee()); assertEquals(fr.gestionpersonnage.domain.anneauunique2.creation.EtapeCreation.FINALISER, c.nextStep());
            var fiche = c.finaliser();
            assertEquals(c.donnees().caracteristiquesDerivees().enduranceMax() + 2, fiche.enduranceMax());
            assertEquals(fiche.enduranceMax(), fiche.getEndurance()); assertEquals(fiche.espoirMax(), fiche.getEspoir());
            assertEquals(10, fiche.depensesExperience().values().stream().mapToInt(Integer::intValue).sum());
            assertEquals(3, fiche.particularites().size()); assertEquals(c.donnees().preparation().equipement().armes().getFirst().degats()+1, fiche.getEquipementCombat().armes().getFirst().degats());
            assertEquals(culture.identifiant().equals("MEN_OF_BREE") ? 5 : 3, c.donnees().preparation().equipement().armes().getFirst().degats());
            assertEquals(0, fiche.getValeurOmbre()); assertFalse(fiche.estBlesse());
            assertEquals(0, fiche.getFatigue()); assertEquals(1, fiche.vaillance()); assertEquals(1, fiche.sagesse());
            assertEquals(culture.identifiant().startsWith("DWARVES") ? 10 : culture.identifiant().equals("MEN_OF_BREE") ? 16 : 15, fiche.getCharge());
            var autre = c.finaliser(); fiche.setEndurance(1); assertNotEquals(fiche.getEndurance(), autre.getEndurance());
        }
    }
    @Test void bonusRodeurNonCumulatifEtConserveApresNouveauProfil() {
        var c = creation("RANGERS_OF_THE_NORTH");
        assertEquals(8, c.donnees().attributs().corps());
        c.choisirAvantageCulturel(Caracteristique.CORPS, NOW); assertEquals(8, c.donnees().attributs().corps());
        c.choisirAvantageCulturel(Caracteristique.COEUR, NOW); assertEquals(new Attributs(7, 6, 2), c.donnees().attributs());
        c.choisirAttributs(6, NOW); assertEquals(new Attributs(6, 7, 2), c.donnees().attributs());
        assertEquals(4, c.finaliser().limiteRecuperationEspoir(false));
        assertEquals(c.finaliser().espoirMax(), c.finaliser().limiteRecuperationEspoir(true));
    }
    @Test void effetsDesAvantagesContextuels() {
        assertTrue(creation("BARDINGS").finaliser().estJetVaillanceFavori());
        var hobbit = creation("HOBBITS").finaliser(); assertTrue(hobbit.estJetSagesseFavori()); assertEquals(1, hobbit.getBonusDesContreAvarice());
        assertEquals(1, creation("MEN_OF_BREE").finaliser().getBonusCommunaute());
        var elfe = creation("ELVES_OF_LINDON").finaliser(); int espoir = elfe.getEspoir();
        elfe.obtenirReussiteMagique(Competence.ATHLETISME); assertEquals(espoir - 1, elfe.getEspoir());
        assertThrows(ViolationRegles.class, () -> elfe.obtenirReussiteMagique(Competence.PERSUASION));
        elfe.setValeurOmbre(2); assertThrows(ViolationRegles.class, () -> elfe.retirerOmbreEnCommunaute(2));
        elfe.retirerOmbreEnCommunaute(1); assertEquals(1, elfe.getValeurOmbre());
        elfe.setValeurOmbre(elfe.getEspoir()); assertFalse(elfe.peutObtenirReussiteMagique(Competence.ATHLETISME));
    }
    @ParameterizedTest @EnumSource(Vertu.class) void appliqueChaqueVertu(Vertu vertu) {
        var c = creation("BARDINGS");
        var choix = new ChoixVertu(vertu, vertu == Vertu.MASTERY ? Set.of(Competence.CHANT, Competence.ENIGMES) : Set.of(), vertu == Vertu.PROWESS ? Caracteristique.CORPS : null);
        c.appliquerChoix(choix, NOW); var f = c.finaliser(); var d = c.donnees().caracteristiquesDerivees();
        assertEquals(d.enduranceMax() + (vertu == Vertu.HARDINESS ? 2 : 0), f.enduranceMax());
        assertEquals(d.espoirMax() + (vertu == Vertu.CONFIDENCE ? 2 : 0), f.espoirMax());
        assertEquals(d.paradeDeBase() + (vertu == Vertu.NIMBLENESS ? 1 : 0), f.paradeDeBase());
        assertEquals(20 - f.attributs().corps() - (vertu == Vertu.PROWESS ? 1 : 0), f.getSeuilsReussite().corps());
        if (vertu == Vertu.MASTERY) assertTrue(f.getCompetencesFavorites().containsAll(choix.favorites()));
        assertEquals(vertu == Vertu.DOUR_HANDED ? 1 : 0, f.getBonusDegatsCoupPuissant());
    }
    @ParameterizedTest @EnumSource(Recompense.class) void appliqueChaqueRecompenseSansLaCumuler(Recompense recompense) {
        var c = creation("BARDINGS");
        var cible = switch (recompense) { case CLOSE_FITTING, CUNNING_MAKE -> CibleRecompense.ARMURE; case REINFORCED -> CibleRecompense.BOUCLIER; default -> CibleRecompense.ARME; };
        c.appliquerChoix(new ChoixRecompense(recompense, cible, cible == CibleRecompense.ARME ? 0 : null), NOW);
        var f = c.finaliser(); var g = c.finaliser();
        assertEquals(f.getEquipementCombat(), g.getEquipementCombat());
        assertEquals(recompense == Recompense.GRIEVOUS ? 4 : 3, f.getEquipementCombat().armes().getFirst().degats());
        assertEquals(recompense == Recompense.FELL ? 16 : 14, f.getEquipementCombat().armes().getFirst().blessure());
        assertEquals(recompense == Recompense.REINFORCED ? 2 : 1, f.getEquipementCombat().bonusParade());
        assertEquals(recompense == Recompense.CUNNING_MAKE ? 13 : 15, f.getCharge());
        assertEquals(3, f.getProtection()); assertEquals(recompense == Recompense.CLOSE_FITTING ? 2 : 0, f.getBonusJetProtection());
        assertEquals(recompense == Recompense.KEEN ? 9 : 10, f.getEquipementCombat().armes().getFirst().seuilCoupPerforant());
        assertEquals(recompense == Recompense.KEEN, f.getEquipementCombat().armes().getFirst().qualites().contains("KEEN"));
    }
    @Test void recompenseDeChargeAppliqueeAvantLaReductionNaine() {
        var c = creation("DWARVES_OF_DURINS_FOLK");
        c.appliquerChoix(new ChoixRecompense(Recompense.CUNNING_MAKE, CibleRecompense.ARMURE, null), NOW);
        assertEquals(9, c.finaliser().getCharge());
        assertEquals(6, c.donnees().preparation().equipement().armure().charge());
    }
    @Test void refuseLesChoixInvalidesSansChangerLaVersion() {
        var c = creation("HOBBITS"); var avant = c.donnees(); long version = c.version();
        assertThrows(ViolationRegles.class, () -> c.appliquerChoix(new ChoixExperience(Map.of(Competence.ARCS, 4)), NOW));
        assertThrows(ViolationRegles.class, () -> c.appliquerChoix(new ChoixExperience(Map.of(Competence.ARCS, 3)), NOW));
        assertThrows(ViolationRegles.class, () -> c.appliquerChoix(new ChoixVertu(Vertu.PROWESS, Set.of(), null), NOW));
        assertThrows(ViolationRegles.class, () -> c.appliquerChoix(new ChoixRecompense(Recompense.REINFORCED, CibleRecompense.ARME, 0), NOW));
        assertSame(avant, c.donnees()); assertEquals(version, c.version());
        c.choisirCulture(CatalogueCulturesCreation.livreDeBase().pourIdentifiant("BARDINGS"), NOW);
        assertFalse(c.estTerminee()); assertThrows(ViolationRegles.class, c::finaliser);
    }
}
