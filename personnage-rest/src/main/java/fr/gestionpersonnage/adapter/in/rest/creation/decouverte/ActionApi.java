package fr.gestionpersonnage.adapter.in.rest.creation.decouverte;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.*;
/** Le schéma est publié par le guide ; les actions liées portent la version courante. */
public record ActionApi(String id, String label, String method, String href, boolean templated,
        List<String> stepIds, String contentType, JsonNode requestSchema, Map<String,Object> defaults, Boolean available) {
    public ActionApi { stepIds=List.copyOf(stepIds); defaults=Map.copyOf(defaults); }
}
