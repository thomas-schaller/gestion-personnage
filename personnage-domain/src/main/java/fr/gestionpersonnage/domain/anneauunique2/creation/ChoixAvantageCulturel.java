package fr.gestionpersonnage.domain.anneauunique2.creation;

import fr.gestionpersonnage.domain.anneauunique2.*;
import fr.gestionpersonnage.domain.creation.ChoixPersonnage;

public record ChoixAvantageCulturel(Caracteristique attribut) implements ChoixPersonnage {
    // Le désérialiseur JSON construit cette décision.
    @SuppressWarnings("unused")
    public ChoixAvantageCulturel {
        fr.gestionpersonnage.domain.ViolationRegles.require(attribut != null, "Décision incomplète ou invalide : ChoixAvantageCulturel.");
    }
}
