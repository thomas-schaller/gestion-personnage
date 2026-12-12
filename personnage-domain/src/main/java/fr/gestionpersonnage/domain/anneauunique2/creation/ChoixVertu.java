package fr.gestionpersonnage.domain.anneauunique2.creation;

import fr.gestionpersonnage.domain.anneauunique2.*;
import fr.gestionpersonnage.domain.creation.ChoixPersonnage;
import java.util.*;

public record ChoixVertu(Vertu vertu, Set<Competence> favorites, Caracteristique seuil) implements ChoixPersonnage {
    public ChoixVertu {
        fr.gestionpersonnage.domain.ViolationRegles.require(vertu != null && (favorites == null || favorites.stream().allMatch(Objects::nonNull)), "Décision incomplète ou invalide : ChoixVertu.");
    }
}
