package fr.gestionpersonnage.domain.anneauunique2;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Bonus de protection exprimé en dés de maîtrise supplémentaires. */
public record Casque(String nom, int protection, int charge, java.util.Set<String> qualites) {
    public Casque(String nom, int protection, int charge) { this(nom, protection, charge, java.util.Set.of()); }

    public Casque {
        qualites = qualites == null ? java.util.Set.of() : java.util.Set.copyOf(qualites);
        require(nom != null && !nom.isBlank(), "Le nom du casque est obligatoire.");
        require(protection >= 0 && charge >= 0, "La protection et la charge doivent être positives ou nulles.");
        nom = nom.strip();
    }
}
