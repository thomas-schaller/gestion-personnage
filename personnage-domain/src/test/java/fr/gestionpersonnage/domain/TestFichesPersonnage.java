package fr.gestionpersonnage.domain;

import fr.gestionpersonnage.domain.anneauunique2.FichePersonnageAnneauUnique2;

import fr.gestionpersonnage.domain.anneauunique2.Attributs;
import fr.gestionpersonnage.domain.anneauunique2.CaracteristiquesDerivees;
import fr.gestionpersonnage.domain.anneauunique2.Culture;
import fr.gestionpersonnage.domain.anneauunique2.Competence;
import fr.gestionpersonnage.domain.anneauunique2.RangCompetence;
import fr.gestionpersonnage.domain.anneauunique2.EquipementCombat;
import fr.gestionpersonnage.domain.anneauunique2.NiveauDeVie;
import fr.gestionpersonnage.domain.anneauunique2.SeuilsReussite;
import fr.gestionpersonnage.domain.anneauunique2.Vocation;
import fr.gestionpersonnage.domain.dnd52.CaracteristiqueDD52;
import fr.gestionpersonnage.domain.dnd52.ClassePersonnageDD52;
import fr.gestionpersonnage.domain.dnd52.EspeceDD52;
import fr.gestionpersonnage.domain.dnd52.FabriqueSystemeDD52e;
import fr.gestionpersonnage.domain.dnd52.FichePersonnageDD52;
import fr.gestionpersonnage.domain.dnd52.HistoriqueDD52;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TestFichesPersonnage {
    private FichePersonnageDD52 ficheDD52(String nom, Map<CaracteristiqueDD52, Integer> caracteristiques, List<String> equipement) {
        return new FichePersonnageDD52(UUID.randomUUID(), nom, 25, ClassePersonnageDD52.FIGHTER,
                1, 0, Set.of("Armures légères"), HistoriqueDD52.SOLDAT, EspeceDD52.HUMAN,
                Set.of("Don de l'historique"), Set.of("Armes courantes"), equipement, Set.of("Commun"),
                "Ancien soldat", "Voyageur", caracteristiques, "Cheveux noirs", "Patient", "Neutre bon",
                Set.of("Aptitude de classe"), valeurs(0), Map.of("Athlétisme", 5),
                10, 12, 10, 0, 16, List.of("Épée"), List.of(), "Féminin");
    }

    private FichePersonnageAnneauUnique2 ficheAnneauUnique(String nom, Vocation vocation, List<String> equipement) {
        return ficheAnneauUnique(nom, vocation, equipement, 21, 16, 17);
    }

    private FichePersonnageAnneauUnique2 ficheAnneauUnique(String nom, Vocation vocation,
                                                        List<String> equipement, int endurance, int espoir, int parade) {
        return new FichePersonnageAnneauUnique2(nom, 35, new Culture("Hobbits de la Comté"),
                "Avantage culturel", new Attributs(3, 6, 5), new CaracteristiquesDerivees(21, 16, 17), endurance, espoir, parade,
                Map.of(Competence.VOYAGE, RangCompetence.APPRENTI), Set.of("Curieux"), vocation, 10, Map.of("Voyage", 2),
                equipement, 1, 1, List.of("Récompense de départ"), List.of("Vertu de départ"),
                Set.of(Competence.VOYAGE), EquipementCombat.sansEquipement(), NiveauDeVie.COURANT,
                Set.of("Commun"), "Une histoire");
    }

    private Map<CaracteristiqueDD52, Integer> valeurs(int valeur) {
        var resultat = new EnumMap<CaracteristiqueDD52, Integer>(CaracteristiqueDD52.class);
        for (var caracteristique : CaracteristiqueDD52.values()) resultat.put(caracteristique, valeur);
        return resultat;
    }

    @Test
    void lesDeuxFichesImplemententLeContratCommunEtUtilisentLeSystemeDuJeu() {
        FichePersonnage dnd = ficheDD52(" Aria ", valeurs(10), List.of("Sac"));
        FichePersonnage anneau = ficheAnneauUnique(" Bilbo ", Vocation.WARDEN, List.of("Sac"));
        assertEquals("Aria", dnd.nom());
        assertEquals("Bilbo", anneau.nom());
        assertSame(FabriqueSystemeDD52e.INSTANCE.getSysteme(), dnd.systeme());
        assertSame(fr.gestionpersonnage.domain.anneauunique2.FabriqueSysteme.INSTANCE.getSysteme(), anneau.systeme());
    }

    @Test
    void lesRessourcesCourantesEtLaParadeEffectiveNeRemplacentPasLesValeursDeBase() {
        var fiche = ficheAnneauUnique("Bilbo", Vocation.WARDEN, List.of("Sac"), 0, 0, 19);
        assertEquals(0, fiche.getEndurance());
        assertEquals(0, fiche.getEspoir());
        assertEquals(21, fiche.enduranceMax());
        assertEquals(16, fiche.espoirMax());
        assertEquals(17, fiche.paradeDeBase());
        assertEquals(19, fiche.getParade());
    }

    @Test
    void lesFichesRefusentLesDonneesObligatoiresManquantes() {
        assertThrows(ViolationRegles.class, () -> ficheDD52(" ", valeurs(10), List.of("Sac")));
        assertThrows(ViolationRegles.class, () -> ficheDD52("Aria", Map.of(), List.of("Sac")));
        assertThrows(ViolationRegles.class, () -> ficheAnneauUnique("Bilbo", null, List.of("Sac")));
        assertThrows(ViolationRegles.class, () -> ficheAnneauUnique("Bilbo", Vocation.WARDEN, null));
    }

    @Test
    void leNomSeModifieSurLaMemeFicheViaLeContratCommun() {
        FichePersonnage dnd = ficheDD52("Aria", valeurs(10), List.of("Sac"));
        FichePersonnage anneau = ficheAnneauUnique("Bilbo", Vocation.WARDEN, List.of("Sac"));
        for (var fiche : List.of(dnd, anneau)) {
            fiche.setNom(" Nouveau nom ");
            assertEquals("Nouveau nom", fiche.nom());
            fiche.setAge(40);
            assertEquals(40, fiche.getAge());
            assertThrows(ViolationRegles.class, () -> fiche.setAge(0));
            assertEquals(40, fiche.getAge());
            assertThrows(ViolationRegles.class, () -> fiche.setNom(" "));
            assertEquals("Nouveau nom", fiche.nom());
        }
    }

    @Test
    void lesModificationsDD52SontValideesAvantDeChangerLEtat() {
        var fiche = ficheDD52("Aria", valeurs(10), List.of("Sac"));
        var nouvellesValeurs = valeurs(10);
        nouvellesValeurs.put(CaracteristiqueDD52.FORCE, 18);
        fiche.setCaracteristiques(nouvellesValeurs);
        nouvellesValeurs.clear();
        assertEquals(4, fiche.modificateurs().get(CaracteristiqueDD52.FORCE));
        assertThrows(ViolationRegles.class, () -> fiche.setCaracteristiques(Map.of()));
        assertEquals(18, fiche.caracteristiques().get(CaracteristiqueDD52.FORCE));
        assertThrows(ViolationRegles.class, () -> fiche.setPointsVie(-1));
        assertEquals(12, fiche.pointsVie());
        fiche.setPointsVie(0);
        assertEquals(0, fiche.pointsVie());
        fiche.setEquipement(List.of());
        assertTrue(fiche.equipement().isEmpty());
    }

    @Test
    void lesValeursDeJeuAnneauUniqueEvoluentSansConfigurationDeCreation() {
        var fiche = ficheAnneauUnique("Bilbo", Vocation.WARDEN, List.of("Sac"));
        fiche.setAttributs(new Attributs(4, 7, 6));
        fiche.setCaracteristiquesDerivees(new CaracteristiquesDerivees(22, 17, 18));
        assertEquals(22, fiche.enduranceMax());
        assertEquals(17, fiche.espoirMax());
        assertEquals(18, fiche.paradeDeBase());
        assertEquals(new SeuilsReussite(16, 13, 14), fiche.getSeuilsReussite());
        // Le rejet de cette opération invalide est précisément le comportement testé.
        //noinspection DataFlowIssue
        assertThrows(ViolationRegles.class, () -> fiche.setAttributs(null));
        assertEquals(22, fiche.enduranceMax());
        fiche.setEndurance(0);
        fiche.setEspoir(0);
        assertEquals(0, fiche.getEndurance());
        assertEquals(0, fiche.getEspoir());
        fiche.setEquipement(List.of());
        assertTrue(fiche.equipement().isEmpty());
    }

    @Test
    void lesDepensesExperienceRestentCoherentesLorsDesModifications() {
        var fiche = ficheAnneauUnique("Bilbo", Vocation.WARDEN, List.of("Sac"));
        assertThrows(ViolationRegles.class, () -> fiche.setExperienceAcquise(1));
        assertEquals(10, fiche.experienceAcquise());
        assertThrows(ViolationRegles.class, () -> fiche.setDepensesExperience(Map.of("Voyage", 11)));
        assertEquals(Map.of("Voyage", 2), fiche.depensesExperience());
        var depenses = new java.util.HashMap<>(Map.of("Voyage", 14));
        fiche.modifierExperience(20, depenses);
        depenses.clear();
        assertEquals(20, fiche.experienceAcquise());
        assertEquals(Map.of("Voyage", 14), fiche.depensesExperience());
        assertThrows(ViolationRegles.class, () -> fiche.modifierExperience(5, Map.of("Voyage", 6)));
        assertEquals(20, fiche.experienceAcquise());
        assertEquals(Map.of("Voyage", 14), fiche.depensesExperience());
    }

    @Test
    void lesFichesCopientLesCollectionsRecuesEtCalculentLesValeursDependantes() {
        var caracteristiques = valeurs(10);
        caracteristiques.put(CaracteristiqueDD52.FORCE, 17);
        caracteristiques.put(CaracteristiqueDD52.CHARISME, 8);
        var equipement = new ArrayList<>(List.of("Sac"));
        var dnd = ficheDD52("Aria", caracteristiques, equipement);
        var anneau = ficheAnneauUnique("Bilbo", Vocation.WARDEN, equipement);
        caracteristiques.clear();
        equipement.clear();
        assertEquals(3, dnd.modificateurs().get(CaracteristiqueDD52.FORCE));
        assertEquals(-1, dnd.modificateurs().get(CaracteristiqueDD52.CHARISME));
        assertEquals(List.of("Sac"), dnd.equipement());
        assertEquals(List.of("Sac"), anneau.equipement());
        assertEquals(new SeuilsReussite(17, 14, 15), anneau.getSeuilsReussite());
        // Le rejet de cette opération invalide est précisément le comportement testé.
        //noinspection DataFlowIssue
        assertThrows(UnsupportedOperationException.class, () -> dnd.caracteristiques().clear());
        // Le rejet de cette opération invalide est précisément le comportement testé.
        //noinspection DataFlowIssue
        assertThrows(UnsupportedOperationException.class, () -> anneau.getCompetences().clear());
    }
}
