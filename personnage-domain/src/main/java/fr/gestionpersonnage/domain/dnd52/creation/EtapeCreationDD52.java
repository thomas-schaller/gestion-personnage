package fr.gestionpersonnage.domain.dnd52.creation;

import fr.gestionpersonnage.domain.creation.EtapeCreation;

import java.util.Arrays;
import java.util.List;

/** Parcours ordonné du jeu ; une étape indisponible ne peut pas être considérée comme renseignée. */
public enum EtapeCreationDD52 implements EtapeCreation {
    CLASSE(null, "Choisir une classe"),
    NIVEAU_EXPERIENCE(CLASSE, "Noter le niveau 1 et les 0 points d’expérience"),
    FORMATIONS_ARMURES(CLASSE, "Noter les formations en armures"),
    ORIGINES(null, "Déterminer les origines"),
    HISTORIQUE(ORIGINES, "Choisir un historique"),
    DON_HISTORIQUE(HISTORIQUE, "Noter le don de l’historique"),
    MAITRISES_HISTORIQUE(HISTORIQUE, "Noter les maîtrises"),
    EQUIPEMENT_HISTORIQUE(HISTORIQUE, "Choisir un équipement de départ"),
    ESPECE(HISTORIQUE, "Choisir une espèce"),
    HERITAGE_ESPECE(ESPECE, "Choisir la lignée ou l'ascendance"),
    TAILLE(ESPECE, "Choisir la taille"),
    CHOIX_ESPECE(ESPECE, "Choisir les compétences et le don supplémentaires de l'espèce"),
    PASSE_PRESENT(HISTORIQUE, "Imaginer le passé et le présent"),
    LANGUES(HISTORIQUE, "Choisir les langues"),
    CARACTERISTIQUES(null, "Déterminer les valeurs de caractéristiques"),
    GENERER_VALEURS(CARACTERISTIQUES, "Générer les valeurs"),
    ATTRIBUER_VALEURS(CARACTERISTIQUES, "Attribuer les valeurs"),
    AJUSTER_VALEURS(CARACTERISTIQUES, "Ajuster les valeurs"),
    MODIFICATEURS(CARACTERISTIQUES, "Déterminer les modificateurs"),
    APPARENCE_PERSONNALITE(CARACTERISTIQUES, "Définir l’apparence et la personnalité"),
    ALIGNEMENT(null, "Choisir l’alignement"),
    AFFINER_PERSONNALITE(ALIGNEMENT, "Affiner la personnalité"),
    FINALISATION(null, "Finaliser"),
    COMPETENCES_CLASSE(FINALISATION, "Choisir les compétences de classe"),
    APTITUDES_CLASSE(FINALISATION, "Consigner les aptitudes de classe"),
    SORTS_DEPART(FINALISATION, "Choisir les sorts de départ"),
    EQUIPEMENT_CLASSE(FINALISATION, "Choisir l'équipement de classe, les achats et l'armure portée"),
    JETS_SAUVEGARDE(FINALISATION, "Noter les jets de sauvegarde"),
    BONUS_COMPETENCES(FINALISATION, "Noter les bonus et malus des compétences"),
    PERCEPTION_PASSIVE(FINALISATION, "Noter la Perception passive"),
    POINTS_VIE(FINALISATION, "Déterminer les points de vie"),
    DES_VIE(FINALISATION, "Noter les dés de vie"),
    INITIATIVE(FINALISATION, "Noter l’initiative"),
    CLASSE_ARMURE(FINALISATION, "Noter la classe d’armure"),
    ARMES_DEPART(FINALISATION, "Noter les armes de départ"),
    AGE(FINALISATION, "Déterminer l'âge"),
    GENRE(FINALISATION, "Déterminer le genre"),
    NOM(FINALISATION, "Nommer le personnage"),
    VERIFICATION_FINALE(FINALISATION, "Vérifier tous les choix avant la finalisation");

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
        return Arrays.stream(values()).filter(etape -> etape.parent == this).toList();
    }

    public static List<EtapeCreationDD52> parcours() {
        return Arrays.stream(values()).filter(etape -> etape.parent == null).toList();
    }

    boolean estRenseignee(CreationPersonnageDD52 creation) {
        return ProgressionDD52.renseignee(this, creation);
    }

    public static EtapeCreationDD52 prochaine(CreationPersonnageDD52 creation) {
        return Arrays.stream(values()).filter(etape -> !etape.estRenseignee(creation)).findFirst()
                .orElse(null);
    }
}
