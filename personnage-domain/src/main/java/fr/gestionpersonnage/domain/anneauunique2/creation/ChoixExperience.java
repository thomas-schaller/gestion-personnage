package fr.gestionpersonnage.domain.anneauunique2.creation;

import fr.gestionpersonnage.domain.anneauunique2.*;
import fr.gestionpersonnage.domain.creation.ChoixPersonnage;
import java.util.*;

public record ChoixExperience(Map<Competence, Integer> rangs) implements ChoixPersonnage {
    public ChoixExperience {
        fr.gestionpersonnage.domain.ViolationRegles.require(rangs != null && !rangs.isEmpty() && rangs.keySet().stream().allMatch(Objects::nonNull) && rangs.values().stream().allMatch(r -> r != null && r >= 0), "Décision incomplète ou invalide : ChoixExperience.");
    }
}
