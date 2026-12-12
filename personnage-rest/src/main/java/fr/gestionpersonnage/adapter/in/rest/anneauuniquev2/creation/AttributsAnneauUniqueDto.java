package fr.gestionpersonnage.adapter.in.rest.anneauuniquev2.creation;

import fr.gestionpersonnage.domain.anneauunique2.Attributs;
import fr.gestionpersonnage.domain.anneauunique2.SeuilsReussite;

public record AttributsAnneauUniqueDto(int strength, int heart, int wits) {
    public static AttributsAnneauUniqueDto from(Attributs attributs) {
        return new AttributsAnneauUniqueDto(attributs.corps(), attributs.coeur(), attributs.esprit());
    }

    public static AttributsAnneauUniqueDto from(SeuilsReussite seuils) {
        return new AttributsAnneauUniqueDto(seuils.corps(), seuils.coeur(), seuils.esprit());
    }
}
