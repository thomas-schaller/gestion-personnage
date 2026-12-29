package fr.gestionpersonnage.bootstrap.configurable;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:config-admin-api;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa", "spring.datasource.password="
})
@AutoConfigureMockMvc
class TestAdministrationConfigurationsApi {
    private static final String RULES = "/api/v1/admin/rules";
    private static final String SYSTEMS = "/api/v1/admin/rule-systems";

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    @Test
    void configurePublieEtRelitSansExposerUnParcoursDeCreationIncomplet() throws Exception {
        creerRegle("GEN", "GENERATE_DICE", "{\"faces\":6,\"quantity\":4,\"keep\":3}");
        creerRegle("FIXE", "FIXED_VALUE", "{\"value\":40}");
        creerRegle("D20", "ROLL_AGAINST_DIFFICULTY", "{\"faces\":20,\"defaultDifficulty\":15}");
        creerRegle("D100", "ROLL_UNDER", "{\"faces\":100}");

        mvc.perform(get(RULES)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(4));
        mvc.perform(post(SYSTEMS).contentType("application/json").content("""
                {"id":"DEMO","name":"Démo","attributes":[],"skills":[]}
                """)).andExpect(status().isCreated())
                .andExpect(header().string("Location", SYSTEMS + "/DEMO"))
                .andExpect(jsonPath("$.version").value(0))
                .andExpect(jsonPath("$.publishedVersion").value(0));
        mvc.perform(post(SYSTEMS + "/DEMO/publish").contentType("application/json").content("{\"version\":0}"))
                .andExpect(status().isUnprocessableContent());
        mvc.perform(put(SYSTEMS + "/DEMO").contentType("application/json").content(configuration(0)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.version").value(1));
        mvc.perform(delete(RULES + "/FIXE").param("version", "0"))
                .andExpect(status().isUnprocessableContent());
        mvc.perform(get(RULES + "/FIXE/references"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0]").value("DEMO"));
        mvc.perform(post(SYSTEMS + "/DEMO/publish").contentType("application/json").content("{\"version\":1}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", SYSTEMS + "/DEMO/versions/1"))
                .andExpect(jsonPath("$.number").value(1));
        mvc.perform(put(RULES + "/FIXE").contentType("application/json").content("""
                {"version":0,"name":"Valeur fixe","type":"FIXED_VALUE","parameters":{"value":50}}
                """)).andExpect(status().isOk()).andExpect(jsonPath("$.version").value(1));
        mvc.perform(put(RULES + "/FIXE").contentType("application/json").content("""
                {"version":0,"name":"Valeur fixe","type":"FIXED_VALUE","parameters":{"value":51}}
                """)).andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("VERSION_CONFLICT"));
        mvc.perform(get(SYSTEMS + "/DEMO"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.version").value(2))
                .andExpect(jsonPath("$.publishedVersion").value(1));
        mvc.perform(get(SYSTEMS + "/DEMO/versions/1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.rules[?(@.id == 'FIXE')].parameters.value").value(org.hamcrest.Matchers.contains(40)));
        mvc.perform(post(SYSTEMS + "/DEMO/publish").contentType("application/json").content("{\"version\":1}"))
                .andExpect(status().isConflict());
        mvc.perform(post(SYSTEMS + "/DEMO/publish").contentType("application/json").content("{\"version\":2}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.number").value(2));
        mvc.perform(put(SYSTEMS + "/DEMO").contentType("application/json").content("""
                {"version":3,"name":"Démo","attributes":[],"skills":[]}
                """)).andExpect(status().isOk());
        mvc.perform(delete(RULES + "/FIXE").param("version", "1")).andExpect(status().isNoContent());
        mvc.perform(get(RULES + "/FIXE")).andExpect(status().isNotFound());
        mvc.perform(post(RULES).contentType("application/json").content("""
                {"id":"FIXE","name":"Nouvelle règle","type":"FIXED_VALUE","parameters":{"value":60}}
                """)).andExpect(status().isUnprocessableContent());
        mvc.perform(get(SYSTEMS + "/DEMO/versions/2")).andExpect(status().isOk())
                .andExpect(jsonPath("$.rules[?(@.id == 'FIXE')].parameters.value").value(org.hamcrest.Matchers.contains(50)));
        mvc.perform(post(SYSTEMS + "/DEMO/archive").contentType("application/json").content("{\"version\":4}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("ARCHIVED"));
        mvc.perform(get(SYSTEMS + "/DEMO/versions/1")).andExpect(status().isOk());
        mvc.perform(get(SYSTEMS + "/DEMO/versions/999")).andExpect(status().isNotFound());
        mvc.perform(post(SYSTEMS + "/DEMO/publish").contentType("application/json").content("{\"version\":5}"))
                .andExpect(status().isUnprocessableContent());

        JsonNode publics = lire("/api/v1/rule-systems");
        for (var systeme : publics) assertThat(systeme.path("system").asText()).isNotEqualTo("DEMO");
        assertThat(publics.size()).isGreaterThanOrEqualTo(2);
    }

    @Test
    void exposeLesCapacitesEtProtegeLesSystemesHistoriques() throws Exception {
        mvc.perform(get("/api/v1/admin/rule-types")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[?(@.type == 'GENERATE_DICE')].category").value(org.hamcrest.Matchers.contains("CREATION")));
        mvc.perform(get(SYSTEMS)).andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == 'DND_2024')].readOnly").value(org.hamcrest.Matchers.contains(true)));
        mvc.perform(get(SYSTEMS + "/DND_2024")).andExpect(status().isOk())
                .andExpect(jsonPath("$.readOnly").value(true));
        mvc.perform(get(SYSTEMS + "/THE_ONE_RING_2E")).andExpect(status().isOk())
                .andExpect(jsonPath("$.readOnly").value(true));
        mvc.perform(post(SYSTEMS).contentType("application/json").content("""
                {"id":"DND_2024","name":"Doublon","attributes":[],"skills":[]}
                """)).andExpect(status().isUnprocessableContent());
        mvc.perform(put(SYSTEMS + "/DND_2024").contentType("application/json").content(configuration(0)))
                .andExpect(status().isUnprocessableContent());
        mvc.perform(get(SYSTEMS + "/ABSENT")).andExpect(status().isNotFound());
    }

    @Test
    void refuseLesParametresManquantsInconnusOuNonEntiersEtLesVersionsAbsentes() throws Exception {
        for (String parametres : new String[]{"{}", "{\"value\":\"1\"}", "{\"value\":1.5}", "{\"value\":1,\"script\":2}"}) {
            mvc.perform(post(RULES).contentType("application/json").content(
                    "{\"id\":\"INVALIDE\",\"name\":\"Invalide\",\"type\":\"FIXED_VALUE\",\"parameters\":" + parametres + "}"))
                    .andExpect(status().isUnprocessableContent());
        }
        mvc.perform(post(RULES).contentType("application/json").content("""
                {"id":"INVALIDE","name":"Invalide","type":"ROLL_UNDER","parameters":{"faces":7}}
                """)).andExpect(status().isUnprocessableContent());
        mvc.perform(get(RULES + "/INVALIDE")).andExpect(status().isNotFound());
        mvc.perform(delete(RULES + "/INVALIDE").param("version", "0")).andExpect(status().isNotFound());
        mvc.perform(delete(RULES + "/INVALIDE")).andExpect(status().isUnprocessableContent());
        mvc.perform(post(SYSTEMS).contentType("application/json").content("""
                {"id":"BORNES","name":"Bornes","attributes":[{"id":"FORCE","label":"Force","maximum":18}],"skills":[]}
                """)).andExpect(status().isUnprocessableContent());
        mvc.perform(post(SYSTEMS + "/ABSENT/publish").contentType("application/json").content("{}"))
                .andExpect(status().isUnprocessableContent());
    }

    private void creerRegle(String id, String type, String parametres) throws Exception {
        mvc.perform(post(RULES).contentType("application/json")
                .content("{\"id\":\"" + id + "\",\"name\":\"" + id + "\",\"type\":\"" + type + "\",\"parameters\":" + parametres + "}"))
                .andExpect(status().isCreated()).andExpect(header().string("Location", RULES + "/" + id))
                .andExpect(jsonPath("$.version").value(0));
    }

    private String configuration(int version) {
        return """
                {"version":%d,"name":"Démo","attributes":[
                    {"id":"FORCE","label":"Force","minimum":3,"maximum":18,"creationRule":"GEN","testRule":"D20"}],
                    "skills":[{"id":"EXPLORATION","label":"Exploration","minimum":0,"maximum":100,"creationRule":"FIXE","testRule":"D100"}]}
                """.formatted(version);
    }

    private JsonNode lire(String chemin) throws Exception {
        return json.readTree(mvc.perform(get(chemin)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsByteArray());
    }
}
