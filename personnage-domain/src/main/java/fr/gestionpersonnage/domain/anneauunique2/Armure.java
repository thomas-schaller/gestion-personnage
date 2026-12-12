package fr.gestionpersonnage.domain.anneauunique2;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Protection exprimée en nombre de dés de maîtrise. */
public record Armure(String nom, int protection, int charge, java.util.Set<String> qualites) {
    public Armure(String nom, int protection, int charge) { this(nom, protection, charge, java.util.Set.of()); }

    public Armure {
        qualites = qualites == null ? java.util.Set.of() : java.util.Set.copyOf(qualites);
        require(nom != null && !nom.isBlank(), "Le nom de l'armure est obligatoire.");
        require(protection >= 0 && charge >= 0, "La protection et la charge doivent être positives ou nulles.");
        nom = nom.strip();
    }
}
