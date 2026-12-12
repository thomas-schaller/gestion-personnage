package fr.gestionpersonnage.adapter.in.rest;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;

/** Refuse notamment la conversion implicite d'un nombre JSON en identifiant texte. */
// Point d’entrée appelé par Spring ou Jackson via réflexion.
@SuppressWarnings("unused")
public final class DeserialiseurIdentifiantSysteme extends JsonDeserializer<String> {
    @Override public String deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        if (!parser.hasToken(JsonToken.VALUE_STRING)) {
            return context.reportInputMismatch(String.class, "L'identifiant de système doit être une chaîne JSON.");
        }
        return parser.getText();
    }
}
