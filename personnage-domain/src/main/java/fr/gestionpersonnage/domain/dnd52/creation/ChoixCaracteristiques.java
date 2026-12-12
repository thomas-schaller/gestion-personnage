package fr.gestionpersonnage.domain.dnd52.creation;

import fr.gestionpersonnage.domain.creation.ChoixPersonnage;

/** Décision transmise au parcours de création ; les règles sont vérifiées lors de son application. */
public record ChoixCaracteristiques(CaracteristiquesDD52 caracteristiques) implements ChoixPersonnage { }
