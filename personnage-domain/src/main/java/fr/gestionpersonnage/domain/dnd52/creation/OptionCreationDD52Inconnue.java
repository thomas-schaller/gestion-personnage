package fr.gestionpersonnage.domain.dnd52.creation;

import java.io.Serial;

public final class OptionCreationDD52Inconnue extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;

    public OptionCreationDD52Inconnue(String type, String identifiant) { super("Entrée inconnue du catalogue " + type + " : " + identifiant); }
}
