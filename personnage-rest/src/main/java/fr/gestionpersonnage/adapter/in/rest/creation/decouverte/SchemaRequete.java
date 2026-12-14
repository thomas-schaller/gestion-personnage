package fr.gestionpersonnage.adapter.in.rest.creation.decouverte;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import java.lang.reflect.*;
import java.util.*;
import org.springframework.stereotype.Component;

/** Structure des corps JSON ; les contraintes conditionnelles restent validées par le domaine. */
@Component
public final class SchemaRequete {
    private final ObjectMapper json;
    // Point d’entrée appelé par Spring ou Jackson via réflexion.
    @SuppressWarnings("unused")
    public SchemaRequete(ObjectMapper json) { this.json=json; }
    public void verifier(DefinitionAction action) { pour(action,null); }
    public ObjectNode pour(DefinitionAction action,Object options) { return pour(action,options,null); }
    public ObjectNode pour(DefinitionAction action,Object options,fr.gestionpersonnage.domain.creation.CreationPersonnage creation) {
        var schema=decrire(action.requestType(),0);
        schema.put("$schema","https://json-schema.org/draft/2020-12/schema");
        var proprietes=(ObjectNode)schema.path("properties");
        if(!action.fields().isEmpty()) {
            var noms=new ArrayList<String>(); proprietes.fieldNames().forEachRemaining(noms::add);
            noms.stream().filter(n->!action.fields().contains(n)).forEach(proprietes::remove);
        }
        action.overrides().forEach((nom,type)->proprietes.set(nom,decrire(type,0)));
        if(options!=null) {
            JsonNode catalogue=json.valueToTree(options);
            action.catalogs().forEach((nom,pointeur)->{
                var source=catalogue.at(pointeur); var champ=(ObjectNode)proprietes.get(nom);
                var valeurs=champ.putArray("enum"); var noms=champ.putObject("x-labels");
                if(source.isArray()) source.forEach(v->{
                    if(v.isTextual()) { valeurs.add(v.asText()); noms.put(v.asText(),v.asText()); }
                    else { valeurs.add(v.path("identifiant").asText()); noms.put(v.path("identifiant").asText(),v.path("nom").asText()); }
                });
                else if(source.isObject()) source.properties().forEach(e->{ valeurs.add(e.getKey()); noms.put(e.getKey(),e.getValue().asText()); });
                else throw new IllegalArgumentException("Catalogue d'action introuvable : "+pointeur);
            });
        }
        if(action.method().equals("PATCH") && proprietes.has("preparation")) rendreEffacables(proprietes.path("preparation"));
        var requis=new LinkedHashSet<String>();
        if(proprietes.has("version")) { requis.add("version"); ((ObjectNode)proprietes.get("version")).put("minimum",0); }
        if(action.decision()!=null) requis.add(action.decision());
        requis.addAll(action.fields()); requis.addAll(action.catalogs().keySet());
        if(action.id().equals("create")) requis.add("system");
        var obligatoires=schema.putArray("required"); requis.forEach(obligatoires::add);
        schema = PresentationParcoursDD52.enrichir(action.id(),schema,creation,json);
        return options instanceof fr.gestionpersonnage.domain.anneauunique2.creation.Options au
                ? PresentationParcoursAnneauUnique.enrichir(action.id(),schema,creation,au,json) : schema;
    }
    /** Un PATCH autorise null pour effacer chaque champ de préparation. */
    private void rendreEffacables(JsonNode schema) {
        var champs=schema.path("properties");
        champs.forEach(champ->{
            if(champ instanceof ObjectNode objet && objet.path("type").isTextual()) {
                String type=objet.get("type").asText(); objet.putArray("type").add(type).add("null");
                if(objet.path("enum") instanceof ArrayNode valeurs) valeurs.addNull();
            }
            rendreEffacables(champ);
        });
    }
    private ObjectNode decrire(Type type,int profondeur) {
        var s=json.createObjectNode();
        if(profondeur>12 || type==null) return s;
        if(type instanceof ParameterizedType p) {
            var brut=(Class<?>)p.getRawType(); var args=p.getActualTypeArguments();
            if(Collection.class.isAssignableFrom(brut)) {
                s.put("type","array"); s.set("items",decrire(args[0],profondeur+1));
                if(Set.class.isAssignableFrom(brut)) s.put("uniqueItems",true);
            } else if(Map.class.isAssignableFrom(brut)) {
                s.put("type","object"); s.set("additionalProperties",decrire(args[1],profondeur+1));
                if(args[0] instanceof Class<?> c && c.isEnum()) s.set("propertyNames",decrire(c,profondeur+1));
            }
            return s;
        }
        if(!(type instanceof Class<?> c)) return s;
        if(c.isEnum()) { s.put("type","string"); var valeurs=s.putArray("enum"); for(var v:c.getEnumConstants()) valeurs.add(((Enum<?>)v).name()); }
        else if(c==String.class || c==Character.class) s.put("type","string");
        else if(c==boolean.class || c==Boolean.class) s.put("type","boolean");
        else if(c==int.class || c==long.class || c==Integer.class || c==Long.class) s.put("type","integer");
        else if(Number.class.isAssignableFrom(c)) s.put("type","number");
        else if(c.isRecord()) {
            s.put("type","object"); s.put("additionalProperties",false); var props=s.putObject("properties");
            for(var champ:c.getRecordComponents()) props.set(champ.getName(),decrire(champ.getGenericType(),profondeur+1));
        } else if(JsonNode.class.isAssignableFrom(c)) s.put("type","object");
        return s;
    }
}
