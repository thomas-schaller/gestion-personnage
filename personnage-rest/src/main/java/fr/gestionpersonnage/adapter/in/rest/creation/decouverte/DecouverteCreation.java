package fr.gestionpersonnage.adapter.in.rest.creation.decouverte;

import fr.gestionpersonnage.adapter.in.rest.creation.*;
import fr.gestionpersonnage.application.RegistreSystemes;
import fr.gestionpersonnage.application.creation.GuideCreation;
import fr.gestionpersonnage.domain.creation.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriUtils;
import org.springframework.web.context.request.*;
import static fr.gestionpersonnage.adapter.in.rest.creation.decouverte.RoutesActions.action;

/** Assemblage hypermédia : aucun choix de route n'est demandé au client selon le jeu. */
@Component
public final class DecouverteCreation {
    private final Map<String,FournisseurActionsCreation> fournisseurs;
    private final Map<String,List<DefinitionAction>> definitions;
    private final SchemaRequete schemas;
    private final DefinitionAction creation=action("create","Créer un personnage",ControleurCreationsPersonnages.class,"create");
    // Point d’entrée appelé par Spring ou Jackson via réflexion.
    @SuppressWarnings("unused")
    public DecouverteCreation(List<FournisseurActionsCreation> fournisseurs,RegistreSystemes systemes,SchemaRequete schemas) {
        this.schemas=schemas; var index=new LinkedHashMap<String,FournisseurActionsCreation>(); var actions=new LinkedHashMap<String,List<DefinitionAction>>();
        for(var f:fournisseurs) {
            String system=f.systeme().identifiant(); systemes.pourIdentifiant(system);
            if(index.putIfAbsent(system,f)!=null) throw new IllegalArgumentException("Actions déclarées deux fois : "+system);
            var liste=List.copyOf(f.actions()); var ids=new HashSet<String>();
            for(var a:liste) {
                if(!ids.add(a.id()) || a.id().equals("create")) throw new IllegalArgumentException("Action dupliquée : "+a.id());
                schemas.verifier(a); // vérifier les routes et structures au démarrage
            }
            f.lectureFiche(); actions.put(system,liste);
        }
        for(var s:systemes.tous()) if(!index.containsKey(s.identifiant())) throw new IllegalArgumentException("Découverte HTTP manquante : "+s.identifiant());
        this.fournisseurs=Map.copyOf(index); this.definitions=Map.copyOf(actions);
    }
    public record Accueil(Map<String,LienApi> links,Map<String,ActionApi> actions) { }
    public Accueil accueil() {
        return new Accueil(Map.of("systems",lien("/api/v1/rule-systems"),"creations",lien("/api/v1/character-creations")),
                Map.of("create",publier(creation,null,null,true,true)));
    }
    public ReponseGuide guide(GuideCreation guide) { return guide(guide,null); }
    public ReponseGuide guide(GuideCreation guide,CreationPersonnage personnage) {
        var operations=actions(guide,personnage,true); String system=UriUtils.encodePathSegment(guide.system().identifiant(),StandardCharsets.UTF_8);
        var liens=new LinkedHashMap<String,LienApi>();
        liens.put("self",lien(personnage==null ? "/api/v1/rule-systems/"+system : "/api/v1/character-creations/"+personnage.id()+"/guide"));
        liens.put("creations",lien("/api/v1/character-creations?system="+UriUtils.encodeQueryParam(guide.system().identifiant(),StandardCharsets.UTF_8)));
        if(personnage!=null) {
            var courants=liensCreation(personnage); liens.put("creation",courants.get("self"));
            if(courants.containsKey("sheet")) liens.put("sheet",courants.get("sheet"));
        }
        return new ReponseGuide(guide.system().identifiant(),guide.system().nom(),guide.rulesEdition(),guide.scope(),
                guide.steps().stream().map(e->ReponseEtape.from(e,operations.values())).toList(),guide.limitations(),guide.dnd(),guide.oneRing(),guide.options(),liens,operations,2,guide.oneRing()==null ? List.of() : PresentationParcoursAnneauUnique.resume(personnage,guide.oneRing()));
    }
    public ReponseCreationPersonnage creation(CreationPersonnage personnage,GuideCreation guide) {
        var ancienne=ReponseCreationPersonnage.from(personnage,guide);
        var operations=actions(guide,personnage,false);
        return new ReponseCreationPersonnage(ancienne.id(),ancienne.name(),ancienne.system(),ancienne.version(),ancienne.status(),ancienne.nextStep(),ancienne.createdAt(),ancienne.updatedAt(),ancienne.scope(),ancienne.limitations(),ancienne.dnd(),ancienne.oneRing(),
                ancienne.data(),liensCreation(personnage),operations,operations.values().stream().filter(a->ancienne.nextStep()!=null && a.stepIds().contains(ancienne.nextStep())).map(ActionApi::id).toList());
    }
    public LienApi fiche(fr.gestionpersonnage.domain.Systeme systeme,UUID id) {
        return lien(fournisseurs.get(systeme.identifiant()).lectureFiche().path().replace("{id}",id.toString()));
    }
    private Map<String,LienApi> liensCreation(CreationPersonnage p) {
        var liens=new LinkedHashMap<String,LienApi>(); var base="/api/v1/character-creations/"+p.id();
        liens.put("self",lien(base)); liens.put("guide",lien(base+"/guide"));
        if(p.status()==StatutCreationPersonnage.FINALIZED) liens.put("sheet",fiche(p.system(),p.id()));
        return Collections.unmodifiableMap(liens);
    }
    private Map<String,ActionApi> actions(GuideCreation guide,CreationPersonnage p,boolean avecSchemas) {
        var resultat=new LinkedHashMap<String,ActionApi>();
        if(avecSchemas) resultat.put("create",publier(creation,guide,null,true,true));
        if(p==null || p.status()!=StatutCreationPersonnage.FINALIZED) for(var a:definitions.get(guide.system().identifiant())) {
            boolean disponible=p==null || !a.id().equals("finalize") || p.estTerminee();
            if(p instanceof fr.gestionpersonnage.domain.anneauunique2.creation.CreationPersonnageAnneauUnique2 au) disponible &= PresentationParcoursAnneauUnique.disponible(a.id(),au);
            resultat.put(a.id(),publier(a,guide,p,avecSchemas,disponible));
        }
        return Collections.unmodifiableMap(resultat);
    }
    private ActionApi publier(DefinitionAction a,GuideCreation guide,CreationPersonnage p,boolean avecSchema,boolean disponible) {
        var valeurs=new LinkedHashMap<String,Object>();
        if(a.id().equals("create") && guide!=null) valeurs.put("system",guide.system().identifiant());
        else if(p!=null) valeurs.put("version",p.version());
        String chemin=a.path(); if(p!=null) chemin=chemin.replace("{id}",p.id().toString());
        return new ActionApi(a.id(),a.label(),a.method(),chemin(chemin),chemin.contains("{id}"),a.stepIds(),"application/json",avecSchema ? schemas.pour(a,guide==null ? null : guide.options(),p) : null,valeurs,p==null ? null : disponible);
    }
    private static LienApi lien(String chemin) { return new LienApi(chemin(chemin),"GET",chemin.contains("{id}")); }
    private static String chemin(String chemin) {
        var contexte=RequestContextHolder.getRequestAttributes();
        return (contexte instanceof ServletRequestAttributes a ? a.getRequest().getContextPath() : "")+chemin;
    }
}
