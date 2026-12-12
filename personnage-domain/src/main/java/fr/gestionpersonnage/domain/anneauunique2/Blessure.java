package fr.gestionpersonnage.domain.anneauunique2;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Une blessure de durée zéro peut rester active jusqu'à sa résolution en cours de partie. */
public record Blessure(String description, int joursRestants) {
    public Blessure {
        require(description != null && !description.isBlank(), "La description de la blessure est obligatoire.");
        require(joursRestants >= 0, "La durée de la blessure ne peut pas être négative.");
        description = description.strip();
    }
}
