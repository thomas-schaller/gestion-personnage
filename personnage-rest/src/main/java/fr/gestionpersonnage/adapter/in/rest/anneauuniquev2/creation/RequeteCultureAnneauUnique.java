package fr.gestionpersonnage.adapter.in.rest.anneauuniquev2.creation;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

// Point d’entrée appelé par Spring ou Jackson via réflexion.
@SuppressWarnings("unused")
public record RequeteCultureAnneauUnique(Long version,
        @JsonDeserialize(using = DeserialiseurIdentifiantCulture.class) String culture) { }
