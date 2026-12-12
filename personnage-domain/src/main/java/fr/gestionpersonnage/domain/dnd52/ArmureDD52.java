package fr.gestionpersonnage.domain.dnd52;

public record ArmureDD52(String identifiant, String nom, String formation, int classeArmure,
        int plafondDexterite, int forceRequise, boolean desavantageDiscretion, long prixCuivre) {
    public int calculerClasseArmure(int dexterite) { return formation.equals("ARMURES_LOURDES") ? classeArmure : classeArmure + Math.min(plafondDexterite, dexterite); }
}
