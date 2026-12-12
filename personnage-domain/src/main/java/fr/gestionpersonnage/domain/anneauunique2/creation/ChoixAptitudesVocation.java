package fr.gestionpersonnage.domain.anneauunique2.creation;

import fr.gestionpersonnage.domain.anneauunique2.*;
import fr.gestionpersonnage.domain.creation.ChoixPersonnage;
import java.util.*;

public record ChoixAptitudesVocation(Set<Competence> favorites, String ennemi) implements ChoixPersonnage {
    public ChoixAptitudesVocation {
        ennemi=fr.gestionpersonnage.domain.anneauunique2.TraductionsAnneauUnique.libelle(ennemi);
        fr.gestionpersonnage.domain.ViolationRegles.require(favorites != null && favorites.size() == 2 && favorites.stream().allMatch(Objects::nonNull), "Décision incomplète ou invalide : ChoixAptitudesVocation.");
    }
}
