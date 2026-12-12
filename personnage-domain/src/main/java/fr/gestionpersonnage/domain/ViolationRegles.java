package fr.gestionpersonnage.domain;

import java.io.Serial;

public class ViolationRegles extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;

    public ViolationRegles(String message) {
        super(message);
    }

    public static void require(boolean condition, String message) {
        if (!condition) throw new ViolationRegles(message);
    }
}
