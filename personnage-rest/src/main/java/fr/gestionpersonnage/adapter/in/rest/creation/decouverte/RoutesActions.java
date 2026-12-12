package fr.gestionpersonnage.adapter.in.rest.creation.decouverte;
import java.lang.reflect.*;
import java.util.*;
import org.springframework.web.bind.annotation.*;
/** Les URL et méthodes sont lues dans les contrôleurs pour éviter un deuxième routage divergent. */
public final class RoutesActions {
    private RoutesActions() { }
    public static DefinitionAction action(String id,String label,Class<?> controleur,String methode,String... etapes) {
        var candidates=Arrays.stream(controleur.getDeclaredMethods()).filter(m->m.getName().equals(methode)).toList();
        if(candidates.size()!=1) throw new IllegalArgumentException("Opération HTTP ambiguë ou absente : "+methode);
        var m=candidates.getFirst(); String verbe; String chemin;
        if(m.isAnnotationPresent(GetMapping.class)) { verbe="GET"; chemin=m.getAnnotation(GetMapping.class).value()[0]; }
        else if(m.isAnnotationPresent(PostMapping.class)) { verbe="POST"; chemin=m.getAnnotation(PostMapping.class).value()[0]; }
        else if(m.isAnnotationPresent(PutMapping.class)) { verbe="PUT"; chemin=m.getAnnotation(PutMapping.class).value()[0]; }
        else if(m.isAnnotationPresent(PatchMapping.class)) { verbe="PATCH"; chemin=m.getAnnotation(PatchMapping.class).value()[0]; }
        else throw new IllegalArgumentException("Méthode sans route HTTP : "+methode);
        var racine=controleur.getAnnotation(RequestMapping.class);
        if(racine!=null && racine.value().length>0) chemin=racine.value()[0]+chemin;
        var corps=Arrays.stream(m.getParameters()).filter(p->p.isAnnotationPresent(RequestBody.class)).map(Parameter::getType).findFirst().orElse(null);
        return new DefinitionAction(id,label,verbe,chemin,corps,List.of(etapes),null,Set.of(),Map.of(),Map.of());
    }
}
