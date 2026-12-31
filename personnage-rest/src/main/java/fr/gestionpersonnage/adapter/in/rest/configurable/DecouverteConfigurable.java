package fr.gestionpersonnage.adapter.in.rest.configurable;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import fr.gestionpersonnage.adapter.in.rest.creation.ReponseCreationPersonnage;
import fr.gestionpersonnage.adapter.in.rest.creation.ReponseEtape;
import fr.gestionpersonnage.adapter.in.rest.creation.ReponseGuide;
import fr.gestionpersonnage.adapter.in.rest.creation.decouverte.ActionApi;
import fr.gestionpersonnage.adapter.in.rest.creation.decouverte.LienApi;
import fr.gestionpersonnage.domain.configurable.ConfigurationSysteme;
import fr.gestionpersonnage.domain.configurable.CreationPersonnageConfigurable;
import fr.gestionpersonnage.domain.configurable.SystemeConfigurable;
import fr.gestionpersonnage.domain.creation.StatutCreationPersonnage;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Projection HTTP de la publication et de l'état métier, sans recalcul des règles. */
public final class DecouverteConfigurable {
    private static final String BASE = "/api/v1/character-creations";
    private static final List<String> LIMITES = List.of("Création initiale et tests de caractéristiques et compétences ; édition après finalisation non disponible.");

    private DecouverteConfigurable() { }

    public record GroupeDes(int faces, int quantity) { }
    public record Champ(String id, String label, Integer value, GroupeDes roll, List<Integer> dice) { }
    public record Donnees(String family, String name, String system, long publication,
                          List<Champ> attributes, List<Champ> skills) { }

    public static Donnees donnees(CreationPersonnageConfigurable c) {
        var config = c.publication().configuration();
        return new Donnees("CONFIGURABLE", c.name(), c.system().identifiant(), c.publication().numero(),
                champs(config.caracteristiques(), c.caracteristiques(), c.tiragesCaracteristiques(),
                        c.plansGeneration(), CreationPersonnageConfigurable.Groupe.CARACTERISTIQUES),
                champs(config.competences(), c.competences(), c.tiragesCompetences(),
                        c.plansGeneration(), CreationPersonnageConfigurable.Groupe.COMPETENCES));
    }

    private static List<Champ> champs(List<ConfigurationSysteme.Champ> champs, Map<String,Integer> valeurs,
                                       Map<String,List<Integer>> tirages, List<CreationPersonnageConfigurable.PlanGeneration> plans,
                                       CreationPersonnageConfigurable.Groupe groupe) {
        return champs.stream().map(c -> {
            var roll = plans.stream().filter(p -> p.groupe() == groupe && p.champ().equals(c.identifiant()))
                    .findFirst().map(p -> new GroupeDes(p.faces(), p.quantite())).orElse(null);
            return new Champ(c.identifiant(), c.libelle(), valeurs.get(c.identifiant()), roll,
                    tirages.getOrDefault(c.identifiant(), List.of()));
        }).toList();
    }

    public static ReponseCreationPersonnage creation(CreationPersonnageConfigurable c) {
        var actions = actions(c);
        var etape = c.nextStep();
        return new ReponseCreationPersonnage(c.id(), c.name(), c.system().identifiant(), c.version(),
                c.status(), etape == null ? null : etape.identifiant(), c.createdAt(), c.updatedAt(),
                "CONFIGURABLE", LIMITES, null, null, donnees(c), liens(c), actions,
                actions.values().stream().filter(a -> etape != null && a.stepIds().contains(etape.identifiant())
                        && Boolean.TRUE.equals(a.available())).map(ActionApi::id).toList());
    }

    public static ReponseGuide guide(SystemeConfigurable.VersionPubliee publication, CreationPersonnageConfigurable c) {
        var systeme = publication.configuration().systeme();
        String id = systeme.identifiant();
        var liens = new LinkedHashMap<String,LienApi>();
        liens.put("self", lien(c == null ? "/api/v1/rule-systems/" + id : BASE + "/" + c.id() + "/guide"));
        liens.put("creations", lien(BASE + "?system=" + id));
        if (c != null) {
            liens.put("creation", liens(c).get("self"));
            if (liens(c).containsKey("sheet")) liens.put("sheet", liens(c).get("sheet"));
        }
        var actions = new LinkedHashMap<String,ActionApi>();
        if (c == null) actions.put("create", action("create", "Créer un personnage", "POST", BASE,
                List.of(), Map.of("system", id), true));
        else actions.putAll(actions(c));
        var etapes = java.util.Arrays.stream(CreationPersonnageConfigurable.Etape.values())
                .map(e -> ReponseEtape.from(e, actions.values())).toList();
        return new ReponseGuide(id, systeme.nom(), Long.toString(publication.numero()), "CONFIGURABLE",
                etapes, LIMITES, null, null, Map.of("family", "CONFIGURABLE", "publication", publication.numero()),
                liens, actions, 2, List.of());
    }

    private static Map<String,LienApi> liens(CreationPersonnageConfigurable c) {
        var base = BASE + "/" + c.id();
        var liens = new LinkedHashMap<String,LienApi>();
        liens.put("self", lien(base));
        liens.put("guide", lien(base + "/guide"));
        if (c.status() == StatutCreationPersonnage.FINALIZED) liens.put("sheet", lien(base + "/configurable/sheet"));
        return liens;
    }

    private static Map<String,ActionApi> actions(CreationPersonnageConfigurable c) {
        if (c.status() == StatutCreationPersonnage.FINALIZED) return Map.of();
        String base = BASE + "/" + c.id();
        var defaults = Map.<String,Object>of("version", c.version());
        return Map.of(
                "set-identity", action("set-identity", "Modifier le nom", "PUT", base + "/identity",
                        List.of("IDENTITE"), defaults, true),
                "roll-field", action("roll-field", "Lancer les dés", "PUT", base + "/configurable/roll",
                        List.of("CARACTERISTIQUES", "COMPETENCES"), defaults, !c.plansGeneration().isEmpty()),
                "finalize", action("finalize", "Finaliser le personnage", "POST", base + "/configurable/finalize",
                        List.of("FINALISATION"), defaults, c.estTerminee()));
    }

    private static LienApi lien(String path) { return new LienApi(chemin(path), "GET", false); }

    private static ActionApi action(String id, String label, String method, String path, List<String> steps,
                                    Map<String,Object> defaults, boolean available) {
        return new ActionApi(id, label, method, chemin(path), false, steps, "application/json", schema(id), defaults, available);
    }

    private static JsonNode schema(String id) {
        var schema = JsonNodeFactory.instance.objectNode();
        schema.put("type", "object");
        var properties = schema.putObject("properties");
        var required = schema.putArray("required");
        if (id.equals("create")) {
            properties.putObject("system").put("type", "string");
            required.add("system");
        } else {
            properties.putObject("version").put("type", "integer").put("minimum", 0);
            required.add("version");
        }
        if (id.equals("create") || id.equals("set-identity")) {
            properties.putObject("name").put("type", "string");
            required.add("name");
        }
        if (id.equals("roll-field")) {
            properties.putObject("group").put("type", "string").putArray("enum")
                    .add("CARACTERISTIQUES").add("COMPETENCES");
            properties.putObject("field").put("type", "string");
            properties.putObject("dice").put("type", "array").putObject("items").put("type", "integer");
            required.add("group").add("field").add("dice");
        }
        return schema;
    }

    private static String chemin(String path) {
        var contexte = RequestContextHolder.getRequestAttributes();
        return (contexte instanceof ServletRequestAttributes a ? a.getRequest().getContextPath() : "") + path;
    }
}
