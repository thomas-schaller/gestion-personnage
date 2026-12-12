package fr.gestionpersonnage.adapter.in.rest.anneauuniquev2.creation;



// Point d’entrée appelé par Spring ou Jackson via réflexion.
@SuppressWarnings("unused")
public record RequeteAgeAnneauUnique(Long version, Integer age) { }
