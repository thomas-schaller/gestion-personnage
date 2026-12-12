package fr.gestionpersonnage.bootstrap.creation;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.MockMvc;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:character-api;DB_CLOSE_DELAY=-1","spring.datasource.driver-class-name=org.h2.Driver","spring.datasource.username=sa","spring.datasource.password="})
@AutoConfigureMockMvc
class TestDecouverteApi {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    private JsonNode lire(String chemin) throws Exception {
        return json.readTree(mvc.perform(get(chemin)).andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray());
    }
    private JsonNode executer(JsonNode action,JsonNode corps,int statut) throws Exception {
        return json.readTree(mvc.perform(request(HttpMethod.valueOf(action.get("method").asText()),action.get("href").asText())
                .contentType(action.get("contentType").asText()).content(json.writeValueAsString(corps)))
                .andExpect(status().is(statut)).andReturn().getResponse().getContentAsByteArray());
    }
    @Test void unClientDecouvreEtCommenceChaqueSystemeSansConstruireUneRouteOuConnaitreSonIdentifiant() throws Exception {
        var accueil=lire("/api/v1");
        var systemes=lire(accueil.at("/links/systems/href").asText()); assertThat(systemes.size()).isGreaterThanOrEqualTo(2);
        for(var systeme:systemes) {
            var guide=lire(systeme.at("/links/self/href").asText()); assertThat(guide.get("options").isObject()).isTrue();
            var creer=guide.at("/actions/create"); assertThat(creer.path("templated").asBoolean()).isFalse();
            assertThat(creer.at("/defaults/system").asText()).isEqualTo(systeme.get("system").asText());
            var c=executer(creer,creer.get("defaults"),201);
            assertThat(c.path("data").isObject()).isTrue(); assertThat(c.at("/actions/finalize/available").asBoolean()).isFalse();
            assertThat(lire(c.at("/links/self/href").asText()).get("id")).isEqualTo(c.get("id"));
            var lie=lire(c.at("/links/guide/href").asText());
            assertThat(lie.at("/links/self/href").asText()).isEqualTo(c.at("/links/guide/href").asText());
            String actionId=c.at("/nextActionIds/0").asText(); assertThat(actionId).isNotBlank();
            var action=c.path("actions").path(actionId); var structure=lie.path("actions").path(actionId).path("requestSchema");
            assertThat(action.path("templated").asBoolean()).isFalse(); assertThat(action.get("href").asText()).doesNotContain("{id}");
            assertThat(action.at("/defaults/version").asLong()).isEqualTo(c.get("version").asLong());
            ObjectNode corps=action.get("defaults").deepCopy();
            boolean renseigne=false;
            for(var champ:structure.path("properties").properties()) {
                if(champ.getValue().has("enum")) {
                    var valeur=champ.getValue().get("enum").get(0); corps.set(champ.getKey(),valeur);
                    assertThat(champ.getValue().get("x-labels").path(valeur.asText()).asText()).isNotBlank(); renseigne=true;
                }
            }
            assertThat(renseigne).isTrue();
            var apres=executer(action,corps,200); assertThat(apres.get("version").asLong()).isEqualTo(c.get("version").asLong()+1);
            assertThat(apres.get("nextStep")).isNotEqualTo(c.get("nextStep"));
            assertThat(apres.at("/actions/set-identity/defaults/version").asLong()).isEqualTo(apres.get("version").asLong());
            assertThat(lire(apres.at("/links/self/href").asText()).get("data")).isEqualTo(apres.get("data"));
        }
    }
    @Test void lesChoixDistinctsPublientUniquementLeurCorpsEtLePatchAutoriseLEffacement() throws Exception {
        var systemes=lire("/api/v1/rule-systems");
        for(var guide:systemes) {
            var operations=guide.get("actions");
            if(operations.has("choose-mount")) {
                var champs=operations.path("choose-mount").at("/requestSchema/properties");
                assertThat(champs.size()).isEqualTo(2); assertThat(champs.has("monture")).isTrue(); assertThat(champs.has("experience")).isFalse();
            }
            if(operations.has("save-preparation")) {
                var propriete=operations.path("save-preparation").at("/requestSchema/properties/preparation/properties/identite/properties/age/type");
                assertThat(propriete).contains(json.valueToTree("null"));
            }
        }
    }
    @Test void lesUrlsTiennentCompteDuCheminDeDeploiement() throws Exception {
        mvc.perform(get("/carnet/api/v1").contextPath("/carnet")).andExpect(status().isOk())
                .andExpect(jsonPath("$.links.systems.href").value("/carnet/api/v1/rule-systems"))
                .andExpect(jsonPath("$.actions.create.href").value("/carnet/api/v1/character-creations"));
        var guides=json.readTree(mvc.perform(get("/carnet/api/v1/rule-systems").contextPath("/carnet")).andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray());
        var creer=guides.get(0).at("/actions/create");
        var resultat=mvc.perform(post(creer.get("href").asText()).contextPath("/carnet").contentType("application/json").content(json.writeValueAsString(creer.get("defaults"))))
                .andExpect(status().isCreated()).andReturn().getResponse();
        var personnage=json.readTree(resultat.getContentAsByteArray());
        assertThat(resultat.getHeader("Location")).isEqualTo(personnage.at("/links/self/href").asText());
        assertThat(personnage.at("/actions/set-identity/href").asText()).startsWith("/carnet/api/v1/");
    }
}
