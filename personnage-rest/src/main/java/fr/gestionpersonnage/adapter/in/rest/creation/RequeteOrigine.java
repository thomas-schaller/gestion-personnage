package fr.gestionpersonnage.adapter.in.rest.creation;

import fr.gestionpersonnage.adapter.in.rest.anneauuniquev2.creation.OrigineAnneauUniqueDto;
import fr.gestionpersonnage.adapter.in.rest.dd52.creation.OrigineDonjonsEtDragonsDto;

// Point d’entrée appelé par Spring ou Jackson via réflexion.
@SuppressWarnings("unused")
public record RequeteOrigine(Long version, OrigineDonjonsEtDragonsDto dnd, OrigineAnneauUniqueDto oneRing) { }
