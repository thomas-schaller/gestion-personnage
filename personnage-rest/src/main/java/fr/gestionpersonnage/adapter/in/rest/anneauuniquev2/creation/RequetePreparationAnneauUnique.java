package fr.gestionpersonnage.adapter.in.rest.anneauuniquev2.creation;

import fr.gestionpersonnage.domain.anneauunique2.creation.*;
import fr.gestionpersonnage.domain.creation.ChoixPersonnage;
import java.util.*;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Une seule décision par requête et par incrément de version. */
// Point d’entrée appelé par Spring ou Jackson via réflexion.
@SuppressWarnings("unused")
public record RequetePreparationAnneauUnique(Long version, ChoixAvantageCulturel avantage,
        ChoixAptitudesVocation vocation, ChoixExperience experience, ChoixEquipement equipement,
        ChoixVertu vertu, ChoixRecompense recompense, ChoixLangues langues, ChoixMonture monture) {
    public ChoixPersonnage choix() {
        var choix = java.util.stream.Stream.of(avantage, vocation, experience, equipement, vertu, recompense, langues, monture).filter(Objects::nonNull).toList();
        require(choix.size() == 1, "Renseigner exactement une décision de préparation.");
        return choix.getFirst();
    }
}
