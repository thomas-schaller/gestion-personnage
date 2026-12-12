package fr.gestionpersonnage.domain.anneauunique2.creation;

import fr.gestionpersonnage.domain.creation.ChoixPersonnage;
import fr.gestionpersonnage.domain.anneauunique2.Vocation;

/** Décision transmise au parcours de création ; les règles sont vérifiées lors de son application. */
public record ChoixVocation(Vocation vocation) implements ChoixPersonnage { }
