package fr.gestionpersonnage.adapter.in.rest.creation;

// Point d’entrée appelé par Spring ou Jackson via réflexion.
@SuppressWarnings("unused")
public record RequeteRenommage(Long version, String name) { }
