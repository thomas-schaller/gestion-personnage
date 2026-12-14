package fr.gestionpersonnage.bootstrap.creation;
import com.fasterxml.jackson.databind.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import java.util.*;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:origines-api;DB_CLOSE_DELAY=-1","spring.datasource.driver-class-name=org.h2.Driver","spring.datasource.username=sa","spring.datasource.password="})
@AutoConfigureMockMvc
class TestOriginesGroupeesApi {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    private JsonNode lire(byte[] contenu) throws Exception { return json.readTree(contenu); }
    private String route(JsonNode c) { return "/api/v1/character-creations/"+c.get("id").asText(); }
    private JsonNode choisir(JsonNode c,String suffixe,Map<String,Object> corps) throws Exception {
        var requete=new HashMap<>(corps);requete.put("version",c.get("version").asLong());
        return lire(mvc.perform(put(route(c)+suffixe).contentType("application/json").content(json.writeValueAsString(requete))).andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray());
    }
    private JsonNode creer() throws Exception {
        var c=lire(mvc.perform(post("/api/v1/character-creations").contentType("application/json").content("{\"name\":\"Origines\",\"system\":\"DND_2024\"}")).andExpect(status().isCreated()).andReturn().getResponse().getContentAsByteArray());
        c=choisir(c,"/dnd/class",Map.of("characterClass","ROGUE"));
        return choisir(c,"/dnd/background",Map.of("background","CRIMINEL"));
    }
    private Map<String,Object> maitrises() {
        return Map.of("competencesClasse",Map.of("competences",List.of("ACROBATIES","ATHLETISME","PERCEPTION","PERSUASION")),"preparation",Map.of("capacites",Map.of("expertises",List.of("ACROBATIES","PERCEPTION"))));
    }
    @Test void publieLeParcoursLesSectionsEtLesChampsDepuisLeService() throws Exception {
        var c=creer();assertThat(c.get("nextStep").asText()).isEqualTo("MAITRISES_ORIGINES");
        var guide=lire(mvc.perform(get(route(c)+"/guide")).andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray());
        assertThat(guide.get("workflowVersion").asInt()).isEqualTo(2);
        var etapes=guide.get("steps").toString();
        for(var ancien:List.of("DON_HISTORIQUE","MAITRISES_HISTORIQUE","EQUIPEMENT_HISTORIQUE","COMPETENCES_CLASSE")) assertThat(etapes).doesNotContain("\""+ancien+"\"");
        assertThat(etapes).contains("MAITRISES_ORIGINES","EQUIPEMENT_ORIGINES","preparation.capacites.bottesArmes");
        var schema=guide.at("/actions/choose-origin-proficiencies/requestSchema");
        assertThat(schema.at("/x-sections/0/title").asText()).isEqualTo("Historique — Criminel");
        assertThat(schema.at("/x-sections/1/title").asText()).isEqualTo("Classe — Roublard");
        assertThat(schema.at("/x-sections/2/fields/0").asText()).isEqualTo("preparation.capacites.expertises");
        assertThat(schema.at("/properties/preparation/properties/identite").isMissingNode()).isTrue();
        assertThat(schema.at("/properties/preparation/properties/dons/x-single-item").asBoolean()).isTrue();
        assertThat(c.at("/data/donnees/classe/configuration/formationsArmures").toString()).contains("ARMURES_LEGERES");
        assertThat(c.at("/data/donnees/classe/configuration/maitrisesArmes").toString()).contains("ARMES_COURANTES");
    }
    @Test void enregistreChaqueGroupeAtomiquementAvecUneSeuleNouvelleVersion() throws Exception {
        var c=creer();long avant=c.get("version").asLong();
        var invalide=new HashMap<>(maitrises());invalide.put("version",avant);invalide.put("preparation",Map.of("capacites",Map.of("expertises",List.of("ACROBATIES"))));
        mvc.perform(put(route(c)+"/dnd/origin-proficiencies").contentType("application/json").content(json.writeValueAsString(invalide))).andExpect(status().isUnprocessableContent());
        var relue=lire(mvc.perform(get(route(c))).andReturn().getResponse().getContentAsByteArray());
        assertThat(relue.get("version").asLong()).isEqualTo(avant);assertThat(relue.at("/data/donnees/competencesClasse").size()).isZero();
        c=choisir(c,"/dnd/origin-proficiencies",maitrises());
        assertThat(c.get("version").asLong()).isEqualTo(avant+1);assertThat(c.get("nextStep").asText()).isEqualTo("EQUIPEMENT_ORIGINES");
        var equipement=new HashMap<String,Object>();equipement.put("version",c.get("version").asLong());equipement.put("equipementHistorique",Map.of("option","A"));equipement.put("preparation",Map.of("equipementClasse","INCONNU"));
        mvc.perform(put(route(c)+"/dnd/starting-equipment").contentType("application/json").content(json.writeValueAsString(equipement))).andExpect(status().isUnprocessableContent());
        relue=lire(mvc.perform(get(route(c))).andReturn().getResponse().getContentAsByteArray());
        assertThat(relue.get("version")).isEqualTo(c.get("version"));assertThat(relue.at("/data/donnees/equipementHistorique").isMissingNode()||relue.at("/data/donnees/equipementHistorique").isNull()).isTrue();
        c=choisir(c,"/dnd/starting-equipment",Map.of("equipementHistorique",Map.of("option","A"),"preparation",Map.of("equipementClasse","A")));
        assertThat(c.get("version").asLong()).isEqualTo(avant+2);assertThat(c.get("nextStep").asText()).isEqualTo("ESPECE");
        assertThat(c.at("/data/donnees/preparation/capacites/expertises").size()).isEqualTo(2);
        mvc.perform(put(route(c)+"/dnd/origin-proficiencies").contentType("application/json").content(json.writeValueAsString(invalide))).andExpect(status().isConflict());
    }
    @Test void refuseLesChampsEtrangersAuGroupeSansMutation() throws Exception {
        var c=creer();var corps=new HashMap<>(maitrises());corps.put("version",c.get("version").asLong());corps.put("preparation",Map.of("identite",Map.of("age",30)));
        mvc.perform(put(route(c)+"/dnd/origin-proficiencies").contentType("application/json").content(json.writeValueAsString(corps))).andExpect(status().isUnprocessableContent());
        var relue=lire(mvc.perform(get(route(c))).andReturn().getResponse().getContentAsByteArray());assertThat(relue.get("version")).isEqualTo(c.get("version"));
    }
}
