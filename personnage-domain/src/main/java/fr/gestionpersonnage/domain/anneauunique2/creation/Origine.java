package fr.gestionpersonnage.domain.anneauunique2.creation;

import fr.gestionpersonnage.domain.anneauunique2.Vocation;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

public record Origine(CultureCreation culture, Vocation calling) {
    public Origine {
        require(culture != null, "Choisir la culture avant la vocation.");
    }
}
