package fr.gestionpersonnage.application.configurable;

import java.io.Serial;

/** L'édition repose sur une révision technique distincte du numéro de publication. */
public final class ConflitConfiguration extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;

    public ConflitConfiguration(String identifiant) {
        super("Configuration modifiée depuis sa lecture : " + identifiant);
    }
}
