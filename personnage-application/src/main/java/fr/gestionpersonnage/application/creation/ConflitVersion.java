package fr.gestionpersonnage.application.creation;

import java.io.Serial;

public class ConflitVersion extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;

    public ConflitVersion() { super("La création a été modifiée. Relire sa version avant de réessayer."); }
}
