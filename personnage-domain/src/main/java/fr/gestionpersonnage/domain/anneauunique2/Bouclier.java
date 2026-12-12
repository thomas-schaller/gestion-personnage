package fr.gestionpersonnage.domain.anneauunique2;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

public record Bouclier(String nom, int bonusParade, int charge, java.util.Set<String> qualites) {
    public Bouclier(String nom, int bonusParade, int charge) { this(nom, bonusParade, charge, java.util.Set.of()); }

    public Bouclier {
        qualites = qualites == null ? java.util.Set.of() : java.util.Set.copyOf(qualites);
        require(nom != null && !nom.isBlank(), "Le nom du bouclier est obligatoire.");
        require(bonusParade >= 0 && charge >= 0, "Le bonus de Parade et la charge doivent être positifs ou nuls.");
        nom = nom.strip();
    }
}
