package fr.gestionpersonnage.application.creation;

import java.io.Serial;

import java.util.UUID;

public class CreationPersonnageIntrouvable extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;

    public CreationPersonnageIntrouvable(UUID id) { super("Création de personnage introuvable : " + id); }
}
