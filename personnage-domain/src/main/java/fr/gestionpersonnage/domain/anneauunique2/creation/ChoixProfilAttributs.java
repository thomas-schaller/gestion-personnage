package fr.gestionpersonnage.domain.anneauunique2.creation;

import fr.gestionpersonnage.domain.creation.ChoixPersonnage;

/** Décision transmise au parcours de création ; les règles sont vérifiées lors de son application. */
public record ChoixProfilAttributs(Integer numeroProfil) implements ChoixPersonnage { }
