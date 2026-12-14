package fr.gestionpersonnage.domain.anneauunique2.creation;

import java.util.Arrays;
import fr.gestionpersonnage.domain.anneauunique2.AvantageCulturel;
import java.util.List;

/** Parcours ordonné du jeu ; une étape indisponible ne peut pas être considérée comme renseignée. */
public enum EtapeCreation implements fr.gestionpersonnage.domain.creation.EtapeCreation {
    ORIGINES_AU(null, "Origines"),
    CULTURE(ORIGINES_AU, "Culture"),
    AVANTAGE_CULTUREL(ORIGINES_AU, "Bonus culturel"),
    ATTRIBUTS(ORIGINES_AU, "Attributs"),
    SEUILS_REUSSITE(ORIGINES_AU, "Seuils de réussite"),
    CARACTERISTIQUES_DERIVEES(ORIGINES_AU, "Valeurs calculées"),
    TALENTS_AU(null, "Talents"),
    RANGS_COMPETENCES(TALENTS_AU, "Compétences"),
    PARTICULARITES(TALENTS_AU, "Particularités"),
    NOM_AGE(TALENTS_AU, "Âge"),
    VOCATION(TALENTS_AU, "Vocation"),
    APTITUDES_VOCATION(TALENTS_AU, "Aptitudes de vocation"),
    EXPERIENCE_ACQUISE(TALENTS_AU, "Expérience"),
    EQUIPEMENT_AU(null, "Équipement"),
    EQUIPEMENT_DEPART(EQUIPEMENT_AU, "Équipement de départ"),
    LANGUES_OPTIONNELLES(EQUIPEMENT_AU, "Langues (facultatif)"),
    MONTURE(EQUIPEMENT_AU, "Monture (facultatif)"),
    ATOUTS_AU(null, "Atouts"),
    VAILLANCE_SAGESSE(ATOUTS_AU, "Vaillance et Sagesse"),
    RANGS_INITIAUX(VAILLANCE_SAGESSE, "Rangs initiaux"),
    RECOMPENSE(ATOUTS_AU, "Récompense"),
    VERTU(ATOUTS_AU, "Vertu"),
    FINAL_AU(null, "Finalisation"),
    FINALISER(FINAL_AU, "Vérification et finalisation");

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
            case VOCATION -> origine != null && origine.calling() != null;
            case APTITUDES_VOCATION -> origine != null && origine.calling() != null && creation.donnees().preparation().favoritesVocation().size() == 2;
            case ORIGINES_AU, TALENTS_AU, EQUIPEMENT_AU, ATOUTS_AU, FINAL_AU, FINALISER -> true;
            case VAILLANCE_SAGESSE, LANGUES_OPTIONNELLES, MONTURE -> true;
        };
    }

    public static EtapeCreation prochaine(CreationPersonnageAnneauUnique2 creation) {
        return Arrays.stream(values()).filter(etape -> !etape.estRenseignee(creation)).findFirst()
                .orElse(creation.status() == fr.gestionpersonnage.domain.creation.StatutCreationPersonnage.FINALIZED ? null : FINALISER);
    }
}
