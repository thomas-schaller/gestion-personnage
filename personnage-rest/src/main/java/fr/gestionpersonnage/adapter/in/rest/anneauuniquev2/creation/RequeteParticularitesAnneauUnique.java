package fr.gestionpersonnage.adapter.in.rest.anneauuniquev2.creation;

import java.util.Set;

// Point d’entrée appelé par Spring ou Jackson via réflexion.
@SuppressWarnings("unused")
public record RequeteParticularitesAnneauUnique(Long version, Set<String> features) { }
