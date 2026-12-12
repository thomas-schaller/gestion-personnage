package fr.gestionpersonnage.adapter.in.rest.anneauuniquev2.creation;

import fr.gestionpersonnage.domain.anneauunique2.Vocation;

// Point d’entrée appelé par Spring ou Jackson via réflexion.
@SuppressWarnings("unused")
public record RequeteVocationAnneauUnique(Long version, Vocation calling) { }
