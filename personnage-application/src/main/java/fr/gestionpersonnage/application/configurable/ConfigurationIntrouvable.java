package fr.gestionpersonnage.application.configurable;

import java.io.Serial;

public final class ConfigurationIntrouvable extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;

    public ConfigurationIntrouvable(String identifiant) {
        super("Configuration introuvable : " + identifiant);
    }
}
