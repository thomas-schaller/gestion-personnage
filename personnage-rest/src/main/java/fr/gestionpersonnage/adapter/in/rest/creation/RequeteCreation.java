package fr.gestionpersonnage.adapter.in.rest.creation;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import fr.gestionpersonnage.adapter.in.rest.DeserialiseurIdentifiantSysteme;

// Point d’entrée appelé par Spring ou Jackson via réflexion.
@SuppressWarnings("unused")
public record RequeteCreation(String name,
                              @JsonDeserialize(using = DeserialiseurIdentifiantSysteme.class) String system) { }
