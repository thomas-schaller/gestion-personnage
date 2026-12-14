package fr.gestionpersonnage.domain.dnd52.creation;

import fr.gestionpersonnage.domain.creation.EtapeCreation;

import java.util.Arrays;
import java.util.List;

/** Parcours ordonné du jeu ; une étape indisponible ne peut pas être considérée comme renseignée. */
public enum EtapeCreationDD52 implements EtapeCreation {
    CLASSE(null, "Classe"),
    NIVEAU_EXPERIENCE(CLASSE, "Noter le niveau 1 et les 0 points d’expérience"),
    FORMATIONS_ARMURES(CLASSE, "Noter les formations en armures"),
    ORIGINES(null, "Origines"),
    HISTORIQUE(ORIGINES, "Historique"),
    MAITRISES_ORIGINES(HISTORIQUE, "Maîtrises et don"),
    EQUIPEMENT_ORIGINES(HISTORIQUE, "Équipement de départ"),
    DON_HISTORIQUE(HISTORIQUE, "Noter le don de l’historique"),
    MAITRISES_HISTORIQUE(HISTORIQUE, "Noter les maîtrises"),
    EQUIPEMENT_HISTORIQUE(HISTORIQUE, "Choisir un équipement de départ"),
    ESPECE(HISTORIQUE, "Espèce"),
    HERITAGE_ESPECE(ESPECE, "Lignée"),
    TAILLE(ESPECE, "Taille"),
    CHOIX_ESPECE(ESPECE, "Talents de l’espèce"),
    PASSE_PRESENT(HISTORIQUE, "Passé et présent (facultatif)"),
    LANGUES(HISTORIQUE, "Langues"),
    CARACTERISTIQUES(null, "Caractéristiques"),
    GENERER_VALEURS(CARACTERISTIQUES, "Valeurs initiales"),
    ATTRIBUER_VALEURS(CARACTERISTIQUES, "Répartition"),
    AJUSTER_VALEURS(CARACTERISTIQUES, "Bonus d’historique"),
    MODIFICATEURS(CARACTERISTIQUES, "Déterminer les modificateurs"),
    APPARENCE_PERSONNALITE(CARACTERISTIQUES, "Apparence et personnalité (facultatif)"),
    ALIGNEMENT(null, "Alignement"),
    AFFINER_PERSONNALITE(ALIGNEMENT, "Personnalité"),
    FINALISATION(null, "Finaliser"),
    COMPETENCES_CLASSE(FINALISATION, "Choisir les compétences de classe"),
    APTITUDES_CLASSE(FINALISATION, "Aptitudes"),
    SORTS_DEPART(FINALISATION, "Sorts"),
    EQUIPEMENT_CLASSE(FINALISATION, "Armure et achats"),
    JETS_SAUVEGARDE(FINALISATION, "Noter les jets de sauvegarde"),
    BONUS_COMPETENCES(FINALISATION, "Noter les bonus et malus des compétences"),
    PERCEPTION_PASSIVE(FINALISATION, "Noter la Perception passive"),
    POINTS_VIE(FINALISATION, "Déterminer les points de vie"),
    DES_VIE(FINALISATION, "Noter les dés de vie"),
    INITIATIVE(FINALISATION, "Noter l’initiative"),
    CLASSE_ARMURE(FINALISATION, "Armure"),
    ARMES_DEPART(FINALISATION, "Armes et achats"),
    AGE(FINALISATION, "Âge"),
    GENRE(FINALISATION, "Genre (facultatif)"),
    NOM(FINALISATION, "Nom"),
    VERIFICATION_FINALE(FINALISATION, "Vérification et finalisation");

    /** Identifiants historiques conservés pour les anciens appels, absents du parcours publié. */
    public boolean publiee() { return !java.util.Set.of(DON_HISTORIQUE, MAITRISES_HISTORIQUE, EQUIPEMENT_HISTORIQUE, COMPETENCES_CLASSE).contains(this); }

    private final EtapeCreationDD52 parent;
    private final String libelle;

    EtapeCreationDD52(EtapeCreationDD52 parent, String libelle) {
        this.parent = parent;
        this.libelle = libelle;
    }

    @Override public String identifiant() { return name(); }
    @Override public String libelle() { return libelle; }
    @Override public boolean priseEnCharge() {
        return sousEtapes().stream().allMatch(EtapeCreation::priseEnCharge);
    }
    @Override public List<EtapeCreationDD52> sousEtapes() {
        return Arrays.stream(values()).filter(etape -> etape.publiee() && etape.parent == this).toList();
    }

    public static List<EtapeCreationDD52> parcours() {
        return Arrays.stream(values()).filter(etape -> etape.publiee() && etape.parent == null).toList();
    }

    boolean estRenseignee(CreationPersonnageDD52 creation) {
        return ProgressionDD52.renseignee(this, creation);
    }

    public static EtapeCreationDD52 prochaine(CreationPersonnageDD52 creation) {
        return Arrays.stream(values()).filter(EtapeCreationDD52::publiee).filter(etape -> !etape.estRenseignee(creation)).findFirst()
                .orElse(null);
    }
}
