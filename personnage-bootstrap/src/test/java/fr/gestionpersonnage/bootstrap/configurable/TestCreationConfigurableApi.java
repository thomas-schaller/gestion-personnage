package fr.gestionpersonnage.bootstrap.configurable;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.gestionpersonnage.application.configurable.GestionConfigurations;
import fr.gestionpersonnage.domain.Systeme;
import fr.gestionpersonnage.domain.configurable.ConfigurationSysteme;
import fr.gestionpersonnage.domain.configurable.RegleConfigurable;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:creation-config-api;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa", "spring.datasource.password="
})
@AutoConfigureMockMvc
class TestCreationConfigurableApi {
    private static final String SYSTEMS = "/api/v1/rule-systems";
    private static final String CREATIONS = "/api/v1/character-creations";
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired GestionConfigurations configurations;

    @Test
    void parcoursPublicAvecPublicationFigeeEtValidationDesTirages() throws Exception {
        configurations.creerRegle(new RegleConfigurable("GEN", "Génération", new RegleConfigurable.GenerationDes(6, 4, 3)));
        configurations.creerRegle(new RegleConfigurable("FIXE", "Fixe", new RegleConfigurable.ValeurFixe(40)));
        configurations.creerRegle(new RegleConfigurable("D20", "D20", new RegleConfigurable.ContreDifficulte(20, 15)));
        configurations.creerRegle(new RegleConfigurable("D100", "D100", new RegleConfigurable.SousSeuil(100)));
        configurations.creerSysteme(new ConfigurationSysteme(new Systeme("DEMO", "Démo"),
                List.of(new ConfigurationSysteme.Champ("FORCE", "Force", 3, 18, "GEN", "D20")),
                List.of(new ConfigurationSysteme.Champ("FORCE", "Forcer", 0, 100, "FIXE", "D100"))));
        mvc.perform(get(SYSTEMS)).andExpect(jsonPath("$[?(@.system == 'DEMO')]").isEmpty());
        mvc.perform(post(CREATIONS).contentType("application/json").content("{\"name\":\"A\",\"system\":\"DEMO\"}"))
                .andExpect(status().isUnprocessableContent());
        configurations.publier("DEMO", 0);
        mvc.perform(get(SYSTEMS)).andExpect(jsonPath("$[?(@.system == 'DEMO')].name").value(org.hamcrest.Matchers.contains("Démo")))
                .andExpect(jsonPath("$[?(@.system == 'DND_2024')]").isNotEmpty())
                .andExpect(jsonPath("$[?(@.system == 'THE_ONE_RING_2E')]").isNotEmpty());
        mvc.perform(get(SYSTEMS + "/DEMO")).andExpect(jsonPath("$.actions.create.defaults.system").value("DEMO"));
        var response = mvc.perform(post(CREATIONS).contentType("application/json").content("{\"name\":\"A\",\"system\":\"DEMO\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.data.publication").value(1))
                .andExpect(jsonPath("$.data.skills[0].value").value(40))
                .andExpect(jsonPath("$.data.attributes[0].roll.quantity").value(4))
                .andExpect(jsonPath("$.actions.finalize.available").value(false)).andReturn().getResponse();
        String self = response.getHeader("Location");
        String id = json.readTree(response.getContentAsByteArray()).get("id").asText();
        mvc.perform(get(CREATIONS).param("system", "DEMO")).andExpect(jsonPath("$.items[0].id").value(id));
        mvc.perform(post(self + "/configurable/finalize").contentType("application/json").content("{\"version\":0}"))
                .andExpect(status().isUnprocessableContent());
        mvc.perform(put(self + "/configurable/roll").contentType("application/json")
                .content("{\"version\":0,\"group\":\"CARACTERISTIQUES\",\"field\":\"FORCE\",\"dice\":[1,2,3,7]}"))
                .andExpect(status().isUnprocessableContent());
        mvc.perform(put(self + "/configurable/roll").contentType("application/json")
                .content("{\"version\":0,\"group\":\"CARACTERISTIQUES\",\"field\":\"FORCE\",\"dice\":[1,4,5,6.5]}"))
                .andExpect(status().isUnprocessableContent());
        mvc.perform(put(self + "/configurable/roll").contentType("application/json")
                .content("{\"version\":0,\"group\":\"CARACTERISTIQUES\",\"field\":\"FORCE\",\"dice\":[1,4,5,6]}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.attributes[0].value").value(15))
                .andExpect(jsonPath("$.actions.finalize.available").value(true));
        mvc.perform(put(self + "/identity").contentType("application/json").content("{\"version\":0,\"name\":\"Périmé\"}"))
                .andExpect(status().isConflict());
        mvc.perform(put(self + "/identity").contentType("application/json").content("{\"version\":1,\"name\":\"Arthur\"}"))
                .andExpect(status().isOk());
        mvc.perform(get(self + "/tests")).andExpect(status().isUnprocessableContent());
        mvc.perform(post(self + "/configurable/finalize").contentType("application/json").content("{\"version\":2}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("FINALIZED"));
        String attribut = "{\"version\":3,\"test\":\"caracteristique:FORCE\",\"options\":{\"difficulte\":\"21\"}}";
        String competence = "{\"version\":3,\"test\":\"competence:FORCE\",\"options\":{}}";
        mvc.perform(get(self + "/tests")).andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value(3))
                .andExpect(jsonPath("$.tests[0].id").value("caracteristique:FORCE"))
                .andExpect(jsonPath("$.tests[0].options[0].defaut").value("15"))
                .andExpect(jsonPath("$.tests[1].id").value("competence:FORCE"));
        mvc.perform(post(self + "/tests/prepare").contentType("application/json").content(attribut))
                .andExpect(status().isOk()).andExpect(jsonPath("$.groupes[0].faces").value(20));
        mvc.perform(post(self + "/tests/prepare").contentType("application/json").content(competence))
                .andExpect(status().isOk()).andExpect(jsonPath("$.groupes[0].faces").value(100));
        configurations.modifierRegle(new RegleConfigurable("D20", "D20 modifié", new RegleConfigurable.ContreDifficulte(100, 50)), 0);
        configurations.modifierRegle(new RegleConfigurable("FIXE", "Fixe", new RegleConfigurable.ValeurFixe(60)), 0);
        configurations.publier("DEMO", 1);
        configurations.archiver("DEMO", 2);
        mvc.perform(get(SYSTEMS)).andExpect(jsonPath("$[?(@.system == 'DEMO')]").isEmpty());
        mvc.perform(get(self + "/guide")).andExpect(jsonPath("$.options.publication").value(1));
        mvc.perform(post(self + "/tests/prepare").contentType("application/json").content(attribut))
                .andExpect(status().isOk()).andExpect(jsonPath("$.groupes[0].faces").value(20));
        mvc.perform(post(self + "/tests/resolve").contentType("application/json")
                .content("{\"demande\":" + attribut + ",\"des\":[[6]]}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(21))
                .andExpect(jsonPath("$.reussite").value(true)).andExpect(jsonPath("$.details.bonusFiche").value("15"));
        mvc.perform(post(self + "/tests/resolve").contentType("application/json")
                .content("{\"demande\":" + attribut + ",\"des\":[[5]]}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.reussite").value(false));
        mvc.perform(post(self + "/tests/resolve").contentType("application/json")
                .content("{\"demande\":" + competence + ",\"des\":[[40]]}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.reussite").value(true));
        mvc.perform(post(self + "/tests/resolve").contentType("application/json")
                .content("{\"demande\":" + competence + ",\"des\":[[41]]}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.reussite").value(false));
        mvc.perform(post(self + "/tests/resolve").contentType("application/json")
                .content("{\"demande\":" + competence + ",\"des\":[[40.5]]}"))
                .andExpect(status().isUnprocessableContent());
        mvc.perform(post(self + "/tests/resolve").contentType("application/json")
                .content("{\"demande\":" + competence + ",\"des\":[[101]]}"))
                .andExpect(status().isUnprocessableContent());
        mvc.perform(post(self + "/tests/prepare").contentType("application/json")
                .content(attribut.replace("\"version\":3", "\"version\":2")))
                .andExpect(status().isConflict());
        mvc.perform(post(self + "/tests/resolve").contentType("application/json")
                .content("{\"demande\":" + competence.replace("\"version\":3", "\"version\":2") + ",\"des\":[[40]]}"))
                .andExpect(status().isConflict());
        mvc.perform(get(self + "/tests")).andExpect(jsonPath("$.version").value(3));
        mvc.perform(get(self + "/configurable/sheet")).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Arthur")).andExpect(jsonPath("$.skills[0].value").value(40))
                .andExpect(jsonPath("$.attributes[0].value").value(15));
        mvc.perform(get(self)).andExpect(jsonPath("$.actions").isEmpty());
    }
}
