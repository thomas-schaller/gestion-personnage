package fr.gestionpersonnage.bootstrap.creation;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.MockMvc;
import java.util.*;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:character-api;DB_CLOSE_DELAY=-1","spring.datasource.driver-class-name=org.h2.Driver","spring.datasource.username=sa","spring.datasource.password="})
@AutoConfigureMockMvc
class TestParcoursPublieAnneauUniqueApi {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    private JsonNode lire(String chemin) throws Exception { return json.readTree(mvc.perform(get(chemin)).andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray()); }
    private JsonNode guide(JsonNode c) throws Exception { return lire(c.at("/links/guide/href").asText()); }
    private JsonNode executer(JsonNode action,Map<String,?> saisie,int statut) throws Exception {
        ObjectNode corps=action.path("requestSchema").path("x-initial-values").isObject() ? action.at("/requestSchema/x-initial-values").deepCopy() : json.createObjectNode();
        corps.setAll((ObjectNode)action.path("defaults")); saisie.forEach((nom,v)->corps.set(nom,json.valueToTree(v)));
        return json.readTree(mvc.perform(request(HttpMethod.valueOf(action.path("method").asText()),action.path("href").asText()).contentType("application/json").content(json.writeValueAsString(corps))).andExpect(status().is(statut)).andReturn().getResponse().getContentAsByteArray());
    }
    private JsonNode choisir(JsonNode c,String id,Map<String,?> saisie) throws Exception {
        var a=guide(c).path("actions").path(id); assertThat(a.path("available").asBoolean()).isTrue();
        var apres=executer(a,saisie,200); assertThat(apres.path("version").asLong()).isEqualTo(c.path("version").asLong()+1); return apres;
    }
    @Test void leGuidePorteLeParcoursEtLesChoixJusquaLaFicheFinalisee() throws Exception {
        var initial=lire("/api/v1/rule-systems/THE_ONE_RING_2E");
        assertThat(initial.path("workflowVersion").asInt()).isEqualTo(2);
        assertThat(initial.path("steps").findValuesAsText("id")).contains("ORIGINES_AU","TALENTS_AU","EQUIPEMENT_AU","ATOUTS_AU","FINAL_AU");
        var c=executer(initial.at("/actions/create"),Map.of("name","Parcours publié Anneau Unique"),201);
        c=choisir(c,"choose-culture",Map.of("culture","HOBBITS"));
        var g=guide(c);
        assertThat(c.path("nextStep").asText()).isEqualTo("ATTRIBUTS");
        assertThat(g.at("/actions/choose-cultural-benefit/available").asBoolean()).isFalse();
        var profils=g.at("/actions/set-attributes/requestSchema/properties/oneRingAttributeSet");
        assertThat(profils.path("enum").size()).isEqualTo(6);
        assertThat(profils.at("/x-labels/1").asText()).contains("Corps", "Cœur", "Esprit");
        assertThat(g.path("summary").findValuesAsText("valeur")).contains("Hobbits de la Comté","Sens hobbit","Courant");
        c=choisir(c,"set-attributes",Map.of("oneRingAttributeSet",1));
        assertThat(guide(c).path("summary").findValuesAsText("titre")).contains("Attributs","Seuils de réussite","Valeurs calculées");
        var skills=guide(c).at("/actions/choose-skills/requestSchema");
        assertThat(skills.at("/properties/secondaryCombat/enum")).contains(json.valueToTree("ARCS"),json.valueToTree("EPEES"));
        assertThat(skills.at("/properties/secondaryCombat/enum")).doesNotContain(json.valueToTree("CHANT"));
        assertThat(skills.path("x-variants").toString()).contains("primaryCombat");
        c=choisir(c,"choose-skills",Map.of("favorite","DISCRETION","primaryCombat","ARCS","secondaryCombat","EPEES"));
        var features=guide(c).at("/actions/choose-features/requestSchema/properties/features");
        assertThat(features.path("minItems").asInt()).isEqualTo(2); assertThat(features.at("/items/enum")).contains(json.valueToTree("Joyeux"),json.valueToTree("Rustique"));
        c=choisir(c,"choose-features",Map.of("features",List.of("Joyeux","Rustique")));
        c=choisir(c,"set-age",Map.of("age",45));
        c=choisir(c,"choose-calling",Map.of("calling","CHAMPION"));
        assertThat(c.path("nextStep").asText()).isEqualTo("APTITUDES_VOCATION");
        var aptitudes=guide(c).at("/actions/choose-calling-skills/requestSchema/properties/vocation");
        assertThat(aptitudes.at("/properties/ennemi/enum")).contains(json.valueToTree("Orques"));
        assertThat(aptitudes.path("required")).contains(json.valueToTree("ennemi"));
        c=choisir(c,"choose-calling-skills",Map.of("vocation",Map.of("favorites",List.of("ATHLETISME","CHASSE"),"ennemi","Orques")));
        var xp=guide(c).at("/actions/choose-experience/requestSchema");
        assertThat(xp.at("/x-budget/total").asInt()).isEqualTo(10);
        assertThat(xp.at("/x-budget/costs/ARCS/3").asInt()).isEqualTo(6);
        assertThat(xp.at("/properties/experience/properties/rangs/properties/ARCS/x-labels/3").asText()).contains("6 PX");
        c=choisir(c,"choose-experience",Map.of("experience",Map.of("rangs",Map.of("ARCS",3,"EPEES",2))));
        var equip=guide(c).at("/actions/choose-equipment/requestSchema");
        assertThat(equip.at("/properties/equipement/properties").has("combat")).isFalse();
        assertThat(equip.at("/properties/equipement/properties/selection/properties/armes/minItems").asInt()).isEqualTo(2);
        assertThat(equip.at("/properties/equipement/properties/selection/properties/armes/prefixItems/0/enum")).contains(json.valueToTree("ARC")).doesNotContain(json.valueToTree("GRAND_ARC"));
        assertThat(equip.at("/properties/equipement/properties/selection/properties/armure/enum")).doesNotContain(json.valueToTree("COTTE_DE_MAILLES"));
        c=choisir(c,"choose-equipment",Map.of("equipement",Map.of("selection",Map.of("armes",List.of("ARC","EPEE_COURTE")),"objetsUtiles",List.of("Corde","Pipe"))));
        var reward=guide(c).at("/actions/choose-reward/requestSchema");
        assertThat(reward.at("/properties/recompense/properties/cible/x-hidden").asBoolean()).isTrue();
        assertThat(reward.path("x-variants").toString()).contains("\"x-hidden\":false");
        assertThat(reward.at("/properties/recompense/properties/recompense/enum")).doesNotContain(json.valueToTree("CLOSE_FITTING"));
        assertThat(reward.at("/properties/recompense/properties/arme/x-labels/0").asText()).isEqualTo("Arc");
        c=choisir(c,"choose-reward",Map.of("recompense",Map.of("recompense","GRIEVOUS","cible","ARME","arme",0)));
        var vertu=guide(c).at("/actions/choose-virtue/requestSchema");
        assertThat(vertu.at("/properties/vertu/properties/favorites/x-hidden").asBoolean()).isTrue();
        assertThat(vertu.path("x-variants").toString()).contains("MASTERY","PROWESS");
        c=choisir(c,"choose-virtue",Map.of("vertu",Map.of("vertu","MASTERY","favorites",List.of("CHANT","CHASSE"))));
        assertThat(c.path("nextStep").asText()).isEqualTo("FINALISER");
        assertThat(c.path("nextActionIds")).contains(json.valueToTree("finalize"));
        var fiche=executer(guide(c).at("/actions/finalize"),Map.of(),201);
        assertThat(fiche.path("nom").asText()).isEqualTo("Parcours publié Anneau Unique");
        var relue=lire(c.at("/links/self/href").asText()); assertThat(relue.path("status").asText()).isEqualTo("FINALIZED");
        assertThat(lire(relue.at("/links/sheet/href").asText())).isEqualTo(fiche);
    }
    @Test void leGuideRefleteLaCultureEtLesRefusNeModifientPasLaCreation() throws Exception {
        var initial=lire("/api/v1/rule-systems/THE_ONE_RING_2E"); var c=executer(initial.at("/actions/create"),Map.of("name","Rôdeur"),201);
        c=choisir(c,"choose-culture",Map.of("culture","RANGERS_OF_THE_NORTH"));
        assertThat(c.path("nextStep").asText()).isEqualTo("AVANTAGE_CULTUREL");
        assertThat(guide(c).at("/actions/choose-cultural-benefit/available").asBoolean()).isTrue();
        var action=guide(c).at("/actions/choose-skills");
        executer(action,Map.of("favorite","CHANT","primaryCombat","ARCS","secondaryCombat","CHANT"),422);
        assertThat(lire(c.at("/links/self/href").asText()).path("version")).isEqualTo(c.path("version"));
    }
}
