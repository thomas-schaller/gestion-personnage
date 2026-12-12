package fr.gestionpersonnage.domain.anneauunique2;

import java.util.Arrays;

/** Effets des six avantages du livre de base ; les autres libellés restent descriptifs. */
public enum AvantageCulturel {
    AUCUN(""), COEUR_VAILLANT("Cœur vaillant"), REDOUTABLE("Redoutable"),
    TALENT_ELFIQUE("Talent elfique"), SENS_HOBBIT("Sens hobbit"), SANG_DE_BREE("Sang de Bree"), ROIS_DES_HOMMES("Rois des Hommes");
    private final String libelle;
    AvantageCulturel(String libelle) { this.libelle = libelle; }
    public String libelle() { return libelle; }
    public static AvantageCulturel depuis(String libelle) {
        return Arrays.stream(values()).filter(a -> a.libelle.equals(TraductionsAnneauUnique.libelle(libelle))).findFirst().orElse(AUCUN);
    }
    public boolean vaillanceFavorite() { return this == COEUR_VAILLANT; }
    public boolean sagesseFavorite() { return this == SENS_HOBBIT; }
    public int bonusDesContreAvarice() { return this == SENS_HOBBIT ? 1 : 0; }
    public int bonusCommunaute() { return this == SANG_DE_BREE ? 1 : 0; }
    public int chargeArmure(int charge) { return this == REDOUTABLE ? charge / 2 + charge % 2 : charge; }
}
