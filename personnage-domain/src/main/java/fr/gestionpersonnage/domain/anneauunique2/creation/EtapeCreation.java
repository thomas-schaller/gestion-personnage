package fr.gestionpersonnage.domain.anneauunique2.creation;

import java.util.Arrays;
import fr.gestionpersonnage.domain.anneauunique2.AvantageCulturel;
import java.util.List;

/** Parcours ordonné du jeu ; une étape indisponible ne peut pas être considérée comme renseignée. */
public enum EtapeCreation implements fr.gestionpersonnage.domain.creation.EtapeCreation {
    CULTURE(null, "Choisir une culture"),
    AVANTAGE_CULTUREL(null, "Noter l’avantage culturel"),
    ATTRIBUTS(null, "Déterminer les attributs par un profil proposé ou un dé de maîtrise"),
    SEUILS_REUSSITE(null, "Calculer les SR de Corps, Cœur et Esprit"),
    CARACTERISTIQUES_DERIVEES(null, "Calculer les caractéristiques dérivées"),
    RANGS_COMPETENCES(null, "Noter les rangs de compétences"),
    PARTICULARITES(null, "Choisir les particularités"),
    NOM_AGE(null, "Choisir un nom et un âge"),
    VOCATION(null, "Choisir une vocation"),
    EXPERIENCE_ACQUISE(null, "Dépenser les points d’expérience acquise"),
    EQUIPEMENT_DEPART(null, "Choisir l’équipement de départ"),
    LANGUES_OPTIONNELLES(null, "Choisir des langues supplémentaires (facultatif)"),
    MONTURE(null, "Choisir une monture de départ (facultatif)"),
    VAILLANCE_SAGESSE(null, "Noter la Vaillance et la Sagesse, choisir la récompense et la vertu"),
    RANGS_INITIAUX(VAILLANCE_SAGESSE, "Noter un point de Vaillance et un point de Sagesse"),
    RECOMPENSE(VAILLANCE_SAGESSE, "Choisir la récompense de départ"),
    VERTU(VAILLANCE_SAGESSE, "Choisir la vertu de départ");

    private final EtapeCreation parent;
    private final String libelle;

    EtapeCreation(EtapeCreation parent, String libelle) {
        this.parent = parent;
        this.libelle = libelle;
    }

    @Override public String identifiant() { return name(); }
    @Override public String libelle() { return libelle; }
    @Override public boolean priseEnCharge() {
        return sousEtapes().stream().allMatch(fr.gestionpersonnage.domain.creation.EtapeCreation::priseEnCharge);
    }
    @Override public List<EtapeCreation> sousEtapes() {
        return Arrays.stream(values()).filter(etape -> etape.parent == this).toList();
    }

    public static List<EtapeCreation> parcours() {
        return Arrays.stream(values()).filter(etape -> etape.parent == null).toList();
    }

    boolean estRenseignee(CreationPersonnageAnneauUnique2 creation) {
        var origine = creation.details().origin();
        return switch (this) {
            case CULTURE -> origine != null;
            case RANGS_COMPETENCES -> !creation.donnees().competencesFavorites().isEmpty();
            case PARTICULARITES -> creation.donnees().particularites().size() == 2;
            case NOM_AGE -> creation.donnees().age() != null && !creation.name().isBlank();
            case AVANTAGE_CULTUREL -> origine != null && (AvantageCulturel.depuis(creation.donnees().avantageCulturel()) != AvantageCulturel.ROIS_DES_HOMMES || creation.donnees().preparation().bonusCulturel() != null);
            case EXPERIENCE_ACQUISE -> !creation.donnees().preparation().rangsExperience().isEmpty();
            case EQUIPEMENT_DEPART -> creation.donnees().preparation().equipement() != null;
            case RECOMPENSE -> creation.donnees().preparation().recompense() != null;
            case VERTU -> creation.donnees().preparation().vertu() != null;
            case ATTRIBUTS, SEUILS_REUSSITE, CARACTERISTIQUES_DERIVEES, RANGS_INITIAUX -> creation.details().attributeSet() != null;
            case VOCATION -> origine != null && origine.calling() != null && creation.donnees().preparation().favoritesVocation().size() == 2;
            case VAILLANCE_SAGESSE, LANGUES_OPTIONNELLES, MONTURE -> true;
        };
    }

    public static EtapeCreation prochaine(CreationPersonnageAnneauUnique2 creation) {
        return Arrays.stream(values()).filter(etape -> !etape.estRenseignee(creation)).findFirst()
                .orElse(null);
    }
}
