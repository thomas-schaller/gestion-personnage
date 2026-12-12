package fr.gestionpersonnage.application;

import java.io.Serial;

public class SystemeInconnu extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;

    public SystemeInconnu(String identifiant) {
        super("Système de règles non enregistré : " + identifiant);
    }
}
