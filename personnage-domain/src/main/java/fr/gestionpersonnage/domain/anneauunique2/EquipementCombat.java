package fr.gestionpersonnage.domain.anneauunique2;

import java.util.Objects;

import java.util.List;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Les pièces absentes sont nulles ; les armes listées sont celles effectivement portées. */
public record EquipementCombat(List<Arme> armes, Armure armure, Casque casque, Bouclier bouclier) {
    public EquipementCombat {
        require(armes != null && armes.stream().allMatch(Objects::nonNull), "La liste des armes doit être renseignée.");
        armes = List.copyOf(armes);
    }

    public static EquipementCombat sansEquipement() { return new EquipementCombat(List.of(), null, null, null); }

    // API publique conservée pour les clients et les extensions du domaine.
    @SuppressWarnings("unused")
    public int charge() {
        long total = armes.stream().mapToLong(Arme::charge).sum();
        if (armure != null) total += armure.charge();
        if (casque != null) total += casque.charge();
        if (bouclier != null) total += bouclier.charge();
        return Math.toIntExact(total);
    }

    public int protection() {
        return Math.addExact(armure == null ? 0 : armure.protection(), casque == null ? 0 : casque.protection());
    }

    public int bonusParade() { return bouclier == null ? 0 : bouclier.bonusParade(); }
}
