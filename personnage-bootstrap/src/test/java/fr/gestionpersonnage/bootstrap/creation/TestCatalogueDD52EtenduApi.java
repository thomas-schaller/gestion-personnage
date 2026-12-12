package fr.gestionpersonnage.bootstrap.creation;

import com.fasterxml.jackson.databind.*;
import fr.gestionpersonnage.adapter.out.persistence.dd52.creation.CodecCreationPersonnageDD52;
import fr.gestionpersonnage.domain.creation.MetadonneesCreationPersonnage;
import fr.gestionpersonnage.domain.dnd52.creation.CatalogueCreationDD52;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import java.time.Instant;
import java.util.*;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:catalogue-dnd-extensions;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver", "spring.datasource.username=sa", "spring.datasource.password="
})
@AutoConfigureMockMvc
@Import(ConfigurationCatalogueDD52Etendu.class)
class TestCatalogueDD52EtenduApi {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired JdbcTemplate jdbc;
    @Autowired CatalogueCreationDD52 catalogue;

    @Test void guideRequetesEtSauvegardeUtilisentLeCatalogueInjecte() throws Exception {
        mvc.perform(get("/api/v1/rule-systems/DND_2024"))
                .andExpect(jsonPath("$.dnd.classes.length()").value(13))
                .andExpect(jsonPath("$.dnd.classes[12]").value("TEST_CLASS"))
                .andExpect(jsonPath("$.dnd.species").value(org.hamcrest.Matchers.hasItem("TEST_SPECIES")))
                .andExpect(jsonPath("$.dnd.backgroundBonuses.TEST_BACKGROUND").isArray());
        var reponse = mvc.perform(post("/api/v1/character-creations").contentType("application/json")
                .content("{\"system\":\"DND_2024\",\"name\":\"Test extension\"}")).andExpect(status().isCreated()).andReturn();
        var id = json.readTree(reponse.getResponse().getContentAsByteArray()).get("id").asText();
        var chemin = "/api/v1/character-creations/" + id;
        mvc.perform(put(chemin + "/dnd/class").contentType("application/json").content("{\"version\":0,\"characterClass\":0}"))
                .andExpect(status().isBadRequest());
        mvc.perform(put(chemin + "/dnd/class").contentType("application/json").content("{\"version\":0,\"characterClass\":\"UNKNOWN\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(put(chemin + "/dnd/class").contentType("application/json").content("{\"version\":0,\"characterClass\":\"TEST_CLASS\"}"))
                .andExpect(status().isOk());
        mvc.perform(put(chemin + "/dnd/background").contentType("application/json").content("{\"version\":1,\"background\":\"TEST_BACKGROUND\"}"))
                .andExpect(status().isOk());
        mvc.perform(put(chemin + "/dnd/species").contentType("application/json").content("{\"version\":2,\"species\":\"TEST_SPECIES\"}"))
                .andExpect(status().isOk());
        var caracteristiques = Map.of("scores", Map.of("FORCE",15,"DEXTERITE",14,"CONSTITUTION",13,"INTELLIGENCE",12,"SAGESSE",10,"CHARISME",8),
                "bonuses", Map.of("FORCE",2,"CONSTITUTION",1));
        var creee = mvc.perform(put(chemin + "/attributes").contentType("application/json")
                .content(json.writeValueAsString(Map.of("version",3,"dnd",caracteristiques))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.dnd.calculated.baseHitPoints").value(12)).andReturn();
        var relue = mvc.perform(get(chemin)).andExpect(status().isOk()).andExpect(jsonPath("$.dnd.origin.characterClass").value("TEST_CLASS")).andReturn();
        assertThat(json.readTree(relue.getResponse().getContentAsByteArray())).isEqualTo(json.readTree(creee.getResponse().getContentAsByteArray()));
        var sauvegarde = json.readTree(jdbc.queryForObject("SELECT details FROM character_creations WHERE id = ?", String.class, UUID.fromString(id)));
        assertThat(sauvegarde.at("/origin/characterClass").asText()).isEqualTo("TEST_CLASS");
        assertThat(sauvegarde.at("/origin/species").asText()).isEqualTo("TEST_SPECIES");
        assertThat(sauvegarde.at("/origin/background").asText()).isEqualTo("TEST_BACKGROUND");
    }
    @Test void lesAnciensIdentifiantsTextuelsSontToujoursRelus() throws Exception {
        var codec = new CodecCreationPersonnageDD52(catalogue);
        var creation = codec.decoder(json, MetadonneesCreationPersonnage.brouillon(UUID.randomUUID(), "Ancien", Instant.now()),
                "{\"origin\":{\"characterClass\":\"FIGHTER\",\"species\":\"DWARF\",\"background\":\"SOLDAT\"}}");
        assertThat(creation.details().origin().characterClass()).isSameAs(catalogue.classe("FIGHTER"));
        assertThat(json.readTree(codec.encoder(json, creation)).at("/origin/species").asText()).isEqualTo("DWARF");
    }
}
