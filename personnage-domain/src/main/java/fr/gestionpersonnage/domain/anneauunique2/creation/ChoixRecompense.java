package fr.gestionpersonnage.domain.anneauunique2.creation;

import fr.gestionpersonnage.domain.anneauunique2.*;
import fr.gestionpersonnage.domain.creation.ChoixPersonnage;

public record ChoixRecompense(Recompense recompense, CibleRecompense cible, Integer arme) implements ChoixPersonnage {
    public ChoixRecompense {
        fr.gestionpersonnage.domain.ViolationRegles.require(recompense != null && cible != null, "Décision incomplète ou invalide : ChoixRecompense.");
    }
}
