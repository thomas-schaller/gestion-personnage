package fr.gestionpersonnage.domain.anneauunique2.creation;

import java.io.Serial;

public final class CultureCreationInconnue extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;

    public CultureCreationInconnue(String identifiant) { super("Culture de création inconnue : " + identifiant); }
}
