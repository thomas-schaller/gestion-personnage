package fr.gestionpersonnage.domain.anneauunique2.creation;

import fr.gestionpersonnage.domain.anneauunique2.*;
import java.util.*;

/** Applique la récompense à une copie de l'équipement de départ, une seule fois. */
public final class RecompensesCreation {
    private RecompensesCreation() { }
    private static Set<String> qualites(Set<String> initiales, Recompense recompense) {
        var qualites = new TreeSet<>(initiales); qualites.add(recompense.name()); return qualites;
    }
    public static EquipementCombat appliquer(EquipementCombat equipement, ChoixRecompense choix) {
        var armes = new ArrayList<>(equipement.armes());
        var armure = equipement.armure(); var casque = equipement.casque(); var bouclier = equipement.bouclier();
        var recompense = choix.recompense();
        switch (choix.cible()) {
            case ARME -> {
                var arme = armes.get(choix.arme());
                armes.set(choix.arme(), new Arme(arme.nom(), arme.competence(), arme.degats() + (recompense == Recompense.GRIEVOUS ? 1 : 0),
                        arme.blessure() + (recompense == Recompense.FELL ? 2 : 0), arme.charge(), qualites(arme.qualites(), recompense), arme.blessureDeuxMains()==null ? null : arme.blessureDeuxMains() + (recompense==Recompense.FELL ? 2 : 0)));
            }
            case ARMURE -> armure = new Armure(armure.nom(), armure.protection(), recompense == Recompense.CUNNING_MAKE ? Math.max(0, armure.charge() - 2) : armure.charge(), qualites(armure.qualites(), recompense));
            case CASQUE -> casque = new Casque(casque.nom(), casque.protection(), recompense == Recompense.CUNNING_MAKE ? Math.max(0, casque.charge() - 2) : casque.charge(), qualites(casque.qualites(), recompense));
            case BOUCLIER -> bouclier = new Bouclier(bouclier.nom(), bouclier.bonusParade() + (recompense == Recompense.REINFORCED ? 1 : 0),
                    recompense == Recompense.CUNNING_MAKE ? Math.max(0, bouclier.charge() - 2) : bouclier.charge(), qualites(bouclier.qualites(), recompense));
        }
        return new EquipementCombat(armes, armure, casque, bouclier);
    }
}
