package fr.gestionpersonnage.adapter.in.rest.creation;

import fr.gestionpersonnage.adapter.in.rest.dd52.creation.CaracteristiquesDonjonsEtDragonsDto;

// Point d’entrée appelé par Spring ou Jackson via réflexion.
@SuppressWarnings("unused")
public record RequeteAttributs(Long version, CaracteristiquesDonjonsEtDragonsDto dnd, Integer oneRingAttributeSet) { }
