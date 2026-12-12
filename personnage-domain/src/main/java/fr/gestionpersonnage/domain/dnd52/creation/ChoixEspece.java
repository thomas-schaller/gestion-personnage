package fr.gestionpersonnage.domain.dnd52.creation;

import fr.gestionpersonnage.domain.creation.ChoixPersonnage;
import fr.gestionpersonnage.domain.dnd52.EspeceDD52;

/** Décision transmise au parcours de création ; les règles sont vérifiées lors de son application. */
public record ChoixEspece(EspeceDD52 espece) implements ChoixPersonnage { }
