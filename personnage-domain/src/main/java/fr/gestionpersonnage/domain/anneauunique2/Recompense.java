package fr.gestionpersonnage.domain.anneauunique2;

public enum Recompense { CLOSE_FITTING, CUNNING_MAKE, FELL, GRIEVOUS, KEEN, REINFORCED; public java.util.Set<CibleRecompense> cibles() {
    return switch (this) {
        case FELL, GRIEVOUS, KEEN -> java.util.Set.of(CibleRecompense.ARME);
        case CLOSE_FITTING -> java.util.Set.of(CibleRecompense.ARMURE, CibleRecompense.CASQUE);
        case REINFORCED -> java.util.Set.of(CibleRecompense.BOUCLIER);
        case CUNNING_MAKE -> java.util.Set.of(CibleRecompense.ARMURE, CibleRecompense.CASQUE, CibleRecompense.BOUCLIER);
    };
} public String getNom() { return TraductionsAnneauUnique.RECOMPENSES.get(this); } }
