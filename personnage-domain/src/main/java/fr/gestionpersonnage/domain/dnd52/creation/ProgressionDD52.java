package fr.gestionpersonnage.domain.dnd52.creation;

import fr.gestionpersonnage.domain.ViolationRegles;
import java.util.*;

/** Chaque étape dépend de ses propres données ; la vérification globale vient en dernier. */
final class ProgressionDD52 {
    private ProgressionDD52() { }
    static boolean renseignee(EtapeCreationDD52 etape, CreationPersonnageDD52 creation) {
        var d = creation.donnees(); var p = d.preparation() == null ? PreparationFicheDD52.vide() : d.preparation();
        var i = p.identite(); var c = p.capacites();
        return switch (etape) {
            case CLASSE, NIVEAU_EXPERIENCE, DES_VIE -> d.classe() != null;
            case FORMATIONS_ARMURES -> d.classe() != null && d.classe().configuration().renseignee();
            case ORIGINES, CARACTERISTIQUES, FINALISATION -> true;
            case HISTORIQUE -> d.historique() != null;
            case MAITRISES_ORIGINES -> valide(() -> verifierMaitrises(d));
            case EQUIPEMENT_ORIGINES -> valide(() -> verifierEquipement(d));
            case DON_HISTORIQUE -> don(d, 0);
            case MAITRISES_HISTORIQUE -> d.historique() != null && valide(() ->
                    CatalogueOutilsDD52.verifier(c.outilsHistorique(), d.historique().configuration().choixOutils()));
            case EQUIPEMENT_HISTORIQUE -> d.equipementHistorique() != null &&
                    (d.historique().configuration().choixOutils().nombre() > 0
                            || !d.equipementHistorique().objets().contains("Jeu (au choix)")
                            || p.outilEquipementHistorique() != null && CatalogueOutilsDD52.CATEGORIES.get("JEUX").contains(p.outilEquipementHistorique()));
            case ESPECE -> d.espece() != null;
            case HERITAGE_ESPECE -> d.espece() != null && (d.espece().configuration().heritages().isEmpty()
                    || d.preparation() != null && valide(() -> ReglesHeritageDD52.option(d)));
            case TAILLE -> d.espece() != null && i.taille() != null && d.espece().configuration().taillesProposees().contains(i.taille());
            case CHOIX_ESPECE -> d.espece() != null && c.competencesEspece().size() == d.espece().configuration().nombreCompetencesAuChoix()
                    && d.espece().configuration().competencesProposees().containsAll(c.competencesEspece())
                    && Collections.disjoint(c.competencesEspece(), d.competences())
                    && (!d.espece().configuration().donOrigineAuChoix() || don(d, 1));
            case PASSE_PRESENT -> true;
            case LANGUES -> d.languesChoisies().size() == 2;
            case GENERER_VALEURS -> !d.scoresInitiaux().isEmpty() || !d.tiragesCaracteristiques().isEmpty();
            case ATTRIBUER_VALEURS -> !d.scoresInitiaux().isEmpty();
            case AJUSTER_VALEURS, MODIFICATEURS -> creation.details().abilities() != null;
            case APPARENCE_PERSONNALITE, AFFINER_PERSONNALITE -> true;
            case ALIGNEMENT -> i.alignement() != null && FinalisationDD52.ALIGNEMENTS.contains(i.alignement());
            case COMPETENCES_CLASSE -> d.classe() != null && d.competencesClasse().size() == d.classe().configuration().nombreCompetences();
            case APTITUDES_CLASSE -> d.preparation() != null && d.classe() != null && valide(() -> FinalisationDD52.validerCapacitesClasse(d));
            case SORTS_DEPART -> d.preparation() != null && d.classe() != null && d.espece() != null
                    && renseignee(EtapeCreationDD52.HERITAGE_ESPECE, creation) && valide(() -> FinalisationDD52.validerSorts(d));
            case EQUIPEMENT_CLASSE, CLASSE_ARMURE, ARMES_DEPART -> d.preparation() != null && d.classe() != null && d.equipementHistorique() != null
                    && d.valeursCalculees() != null && p.equipementClasse() != null && p.armurePortee() != null
                    && valide(() -> { ReglesAchatsDD52.verifier(d); FinalisationDD52.classeArmure(d); });
            case JETS_SAUVEGARDE, BONUS_COMPETENCES, PERCEPTION_PASSIVE, POINTS_VIE, INITIATIVE -> d.valeursCalculees() != null;
            case AGE -> i.age() != null;
            case GENRE -> true;
            case NOM -> !creation.name().isBlank();
            case VERIFICATION_FINALE -> FinalisationDD52.manquants(d).isEmpty();
        };
    }
    static void verifierMaitrises(DonneesCreationDD52 d) {
        fr.gestionpersonnage.domain.ViolationRegles.require(d.classe() != null && d.historique() != null && d.preparation() != null, "Choisir la classe et l'historique avant les maîtrises.");
        var c = d.preparation().capacites();
        fr.gestionpersonnage.domain.ViolationRegles.require(d.competencesClasse().size() == d.classe().configuration().nombreCompetences(), "Compléter les compétences de classe.");
        CatalogueOutilsDD52.verifier(c.outilsClasse(), d.classe().configuration().choixOutils());
        CatalogueOutilsDD52.verifier(c.outilsHistorique(), d.historique().configuration().choixOutils());
        fr.gestionpersonnage.domain.ViolationRegles.require(Collections.disjoint(c.outilsClasse(), d.outilsMaitrises()) && Collections.disjoint(c.outilsHistorique(), d.outilsMaitrises()) && Collections.disjoint(c.outilsClasse(), c.outilsHistorique()), "Choisir de nouvelles maîtrises d'outils distinctes.");
        fr.gestionpersonnage.domain.ViolationRegles.require(don(d, 0), "Compléter les choix du don d'historique.");
        fr.gestionpersonnage.domain.ViolationRegles.require(c.expertises().size() == d.classe().configuration().profilCapacites().nombreExpertises() && FinalisationDD52.competences(d).containsAll(c.expertises()), "Choisir les expertises parmi les compétences maîtrisées.");
    }
    static void verifierEquipement(DonneesCreationDD52 d) {
        fr.gestionpersonnage.domain.ViolationRegles.require(d.classe() != null && d.equipementHistorique() != null && d.preparation() != null && d.preparation().equipementClasse() != null, "Choisir les équipements de classe et d'historique.");
        FinalisationDD52.equipement(d);
        ReglesAchatsDD52.verifier(d);
    }
    private static boolean don(DonneesCreationDD52 d, int index) {
        if (d.historique() == null || d.preparation() == null || d.preparation().dons().size() <= index) return false;
        var don = d.preparation().dons().get(index);
        if (index == 0 && !don.identifiant().equals(d.historique().configuration().donOrigine())) return false;
        var acquis = new HashSet<>(d.competences()); acquis.addAll(d.outilsMaitrises());
        var c = d.preparation().capacites(); acquis.addAll(c.outilsClasse()); acquis.addAll(c.outilsHistorique()); acquis.addAll(c.competencesEspece());
        return valide(() -> {
            for (int n = 0; n <= index; n++) FinalisationDD52.validerDon(d.preparation().dons().get(n), acquis, true);
        });
    }
    private static boolean valide(Runnable verification) {
        try { verification.run(); return true; } catch (ViolationRegles e) { return false; }
    }
}
