package fr.gestionpersonnage.adapter.in.rest.anneauuniquev2.creation;

import fr.gestionpersonnage.domain.anneauunique2.Competence;

// Point d’entrée appelé par Spring ou Jackson via réflexion.
@SuppressWarnings("unused")
public record RequeteCompetencesAnneauUnique(Long version, Competence favorite, Competence primaryCombat, Competence secondaryCombat) { }
