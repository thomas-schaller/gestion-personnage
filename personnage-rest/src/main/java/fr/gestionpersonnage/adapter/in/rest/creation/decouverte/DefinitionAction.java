package fr.gestionpersonnage.adapter.in.rest.creation.decouverte;
import java.util.*;
/** Métadonnées propres à l'adaptateur HTTP, distinctes des règles du domaine. */
public record DefinitionAction(String id,String label,String method,String path,Class<?> requestType,
        List<String> stepIds,String decision,Set<String> fields,Map<String,Class<?>> overrides,Map<String,String> catalogs) {
    public DefinitionAction { stepIds=List.copyOf(stepIds); fields=Set.copyOf(fields); overrides=Map.copyOf(overrides); catalogs=Map.copyOf(catalogs); }
    public DefinitionAction decision(String nom) {
        return new DefinitionAction(id,label,method,path,requestType,stepIds,nom,Set.of("version",nom),overrides,catalogs);
    }
    public DefinitionAction champs(String... noms) {
        return new DefinitionAction(id,label,method,path,requestType,stepIds,decision,Set.of(noms),overrides,catalogs);
    }
    public DefinitionAction structure(String champ,Class<?> type) {
        var valeurs=new HashMap<>(overrides); valeurs.put(champ,type);
        return new DefinitionAction(id,label,method,path,requestType,stepIds,decision,fields,valeurs,catalogs);
    }
    public DefinitionAction catalogue(String champ,String source) {
        var valeurs=new HashMap<>(catalogs); valeurs.put(champ,source);
        return new DefinitionAction(id,label,method,path,requestType,stepIds,decision,fields,overrides,valeurs);
    }

}
