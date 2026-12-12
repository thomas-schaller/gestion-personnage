package fr.gestionpersonnage.adapter.in.rest.dd52.creation;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import fr.gestionpersonnage.adapter.in.rest.creation.DeserialiseurIdentifiantCatalogue;

// Point d’entrée appelé par Spring ou Jackson via réflexion.
@SuppressWarnings("unused")
public record RequeteHistoriqueDD52(Long version,
        @JsonDeserialize(using = DeserialiseurIdentifiantCatalogue.class) String background) { }
