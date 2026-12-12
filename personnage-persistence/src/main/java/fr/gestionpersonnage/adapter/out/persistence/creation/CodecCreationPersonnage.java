package fr.gestionpersonnage.adapter.out.persistence.creation;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.gestionpersonnage.domain.Systeme;
import fr.gestionpersonnage.domain.creation.CreationPersonnage;
import fr.gestionpersonnage.domain.creation.MetadonneesCreationPersonnage;

/** Mapping des créations en cours ; les noms de classes ne sont jamais enregistrés en base. */
public interface CodecCreationPersonnage<F extends CreationPersonnage, C> {
    Systeme systeme();
    Class<F> typeCreation();
    Class<C> typeChoix();
    C choix(F creation);
    F reconstituer(MetadonneesCreationPersonnage metadonnees, C choix);

    default String encoder(ObjectMapper json, F creation) throws JsonProcessingException {
        return json.writeValueAsString(choix(creation));
    }

    default F decoder(ObjectMapper json, MetadonneesCreationPersonnage metadonnees, String valeur)
            throws JsonProcessingException {
        return reconstituer(metadonnees, json.readValue(valeur, typeChoix()));
    }
}
