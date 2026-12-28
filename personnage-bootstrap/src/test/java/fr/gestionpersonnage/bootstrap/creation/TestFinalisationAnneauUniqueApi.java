package fr.gestionpersonnage.bootstrap.creation;

import com.fasterxml.jackson.databind.*;
import fr.gestionpersonnage.application.anneauuniquev2.*;
import fr.gestionpersonnage.application.creation.*;
import fr.gestionpersonnage.domain.anneauunique2.*;
import fr.gestionpersonnage.domain.anneauunique2.creation.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.web.servlet.MockMvc;
import java.time.Instant;
import java.util.*;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:character-api;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver", "spring.datasource.username=sa", "spring.datasource.password="
})
@AutoConfigureMockMvc
class TestFinalisationAnneauUniqueApi {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired DepotCreationsPersonnages creations;
    @Autowired DepotFichesCreeesAnneauUnique fiches;
    @Autowired JdbcTemplate jdbc;

    private EquipementCombat equipement() {
        return CatalogueEquipement.resoudre(new SelectionEquipement(List.of("ARC","EPEE_COURTE"),null,null,null));
    }
    private JsonNode putChoix(JsonNode creation, String suffixe, Map<String, Object> valeurs) throws Exception {
        var requete = new HashMap<>(valeurs); requete.put("version", creation.get("version").asLong());
        var resultat = mvc.perform(put("/api/v1/character-creations/" + creation.get("id").asText() + suffixe)
                .contentType("application/json").content(json.writeValueAsString(requete))).andExpect(status().isOk()).andReturn();
        return json.readTree(resultat.getResponse().getContentAsByteArray());
    }
    @Test void finaliseParLApiEtRelitLaFichePersistantePuisRefuseLesModificationsDuParcours() throws Exception {
        var resultat = mvc.perform(post("/api/v1/character-creations").contentType("application/json")
                .content("{\"system\":\"THE_ONE_RING_2E\",\"name\":\"Bilbo\"}")).andExpect(status().isCreated()).andReturn();
        var c = json.readTree(resultat.getResponse().getContentAsByteArray());
        String id = c.get("id").asText();
        mvc.perform(post("/api/v1/character-creations/" + id + "/one-ring/finalize").contentType("application/json").content("{\"version\":0}"))
                .andExpect(status().isUnprocessableContent());
        c = putChoix(c, "/one-ring/culture", Map.of("culture", "HOBBITS"));
        c = putChoix(c, "/attributes", Map.of("oneRingAttributeSet", 1));
        c = putChoix(c, "/one-ring/skills", Map.of("favorite", "DISCRETION", "primaryCombat", "ARCS", "secondaryCombat", "EPEES"));
        c = putChoix(c, "/one-ring/distinctive-features", Map.of("features", List.of("Joyeux", "Rustique")));
        c = putChoix(c, "/one-ring/age", Map.of("age", 45));
        c = putChoix(c, "/one-ring/calling", Map.of("calling", "WARDEN"));
        c = putChoix(c, "/one-ring/preparation", Map.of("vocation", Map.of("favorites", List.of("VIGILANCE", "SOINS"))));
        c = putChoix(c, "/one-ring/preparation", Map.of("experience", Map.of("rangs", Map.of("ARCS", 3, "EPEES", 2))));
        c = putChoix(c, "/one-ring/preparation", Map.of("equipement", Map.of("combat", equipement(), "objetsUtiles", List.of("Corde", "Pipe"))));
        c = putChoix(c, "/one-ring/preparation", Map.of("vertu", Map.of("vertu", "CONFIDENCE")));
        c = putChoix(c, "/one-ring/preparation", Map.of("recompense", Map.of("recompense", "GRIEVOUS", "cible", "ARME", "arme", 0)));
        mvc.perform(put("/api/v1/character-creations/"+id+"/one-ring/preparation").contentType("application/json")
                .content(json.writeValueAsString(Map.of("version",c.get("version").asLong(),"monture",Map.of("type","PONEY","vigueur",99)))))
                .andExpect(status().isBadRequest());
        c = putChoix(c, "/one-ring/preparation", Map.of("monture", Map.of("type", "PONEY", "nom", "Pompon")));
        c = putChoix(c, "/one-ring/preparation", Map.of("langues", Map.of("langues", List.of("SINDARIN"))));
        mvc.perform(get("/api/v1/character-creations/" + id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.oneRing.monture.vigueur").value(1))
                .andExpect(jsonPath("$.oneRing.languesConnues.length()").value(2));
        long version = c.get("version").asLong();
        mvc.perform(post("/api/v1/character-creations/" + id + "/one-ring/finalize").contentType("application/json").content("{\"version\":0}"))
                .andExpect(status().isConflict());
        var finalisee = mvc.perform(post("/api/v1/character-creations/" + id + "/one-ring/finalize").contentType("application/json")
                .content(json.writeValueAsString(Map.of("version", version)))).andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/one-ring/character-sheets/" + id)).andReturn();
        var fiche = json.readTree(finalisee.getResponse().getContentAsByteArray());
        assertThat(fiche.at("/espoir").asInt()).isEqualTo(18);
        assertThat(fiche.at("/endurance").asInt()).isEqualTo(21);
        assertThat(fiche.at("/combat/armes/0/degats").asInt()).isEqualTo(4);
        assertThat(fiche.at("/bonusDesContreAvarice").asInt()).isEqualTo(1);
        assertThat(fiche.at("/monture/vigueur").asInt()).isEqualTo(1);
        assertThat(fiche.at("/monture/nom").asText()).isEqualTo("Pompon");
        assertThat(fiche.at("/langues")).contains(json.valueToTree("Sindarin"));
        var relue = mvc.perform(get("/api/v1/one-ring/character-sheets/" + id)).andExpect(status().isOk()).andReturn();
        assertThat(json.readTree(relue.getResponse().getContentAsByteArray())).isEqualTo(fiche);
        mvc.perform(get("/api/v1/character-creations/" + id)).andExpect(jsonPath("$.status").value("FINALIZED"))
                .andExpect(jsonPath("$.version").value(version + 1))
                .andExpect(jsonPath("$.links.sheet.href").value("/api/v1/one-ring/character-sheets/"+id))
                .andExpect(jsonPath("$.actions").isEmpty());
        String routeTests = "/api/v1/character-creations/" + id + "/tests";
        mvc.perform(get(routeTests)).andExpect(status().isOk()).andExpect(jsonPath("$.tests.length()").value(18))
                .andExpect(jsonPath("$.version").value(version + 1));
        var demande = Map.of("version", version + 1, "test", "competence:DISCRETION", "options", Map.of());
        var plan = mvc.perform(post(routeTests + "/prepare").contentType("application/json").content(json.writeValueAsString(demande)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.groupes[0].faces").value(12)).andExpect(jsonPath("$.groupes[0].quantity").value(2)).andReturn();
        var groupes = json.readTree(plan.getResponse().getContentAsByteArray()).get("groupes");
        var des = new ArrayList<List<Integer>>();
        des.add(List.of(11,12));
        if (groupes.size() == 2) des.add(Collections.nCopies(groupes.get(1).get("quantity").asInt(),6));
        mvc.perform(post(routeTests + "/resolve").contentType("application/json").content(json.writeValueAsString(Map.of("demande",demande,"des",des))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.reussite").value(true)).andExpect(jsonPath("$.details.exploitRetenu").value("12"));
        mvc.perform(put("/api/v1/character-creations/" + id + "/identity").contentType("application/json")
                .content(json.writeValueAsString(Map.of("version", version + 1, "name", "Autre")))).andExpect(status().isUnprocessableContent());
        mvc.perform(post("/api/v1/character-creations/" + id + "/one-ring/finalize").contentType("application/json")
                .content(json.writeValueAsString(Map.of("version", version + 1)))).andExpect(status().isConflict());
        mvc.perform(get("/api/v1/one-ring/character-sheets/" + UUID.randomUUID())).andExpect(status().isNotFound());
    }
    @Test void annuleLaClotureSiLEnregistrementDeLaFicheEchoue() {
        var maintenant = Instant.now();
        var c = new FabriqueCreationPersonnageAnneauUnique2().creer(UUID.randomUUID(), "Test transaction", maintenant);
        creations.insert(c);
        // Un instantané valide suffit au test du dépôt ; le domaine est testé séparément.
        var fiche = new FichePersonnageAnneauUnique2("Test", 30, new Culture("Hobbits"), "Sens hobbit", new Attributs(3, 6, 5),
                new CaracteristiquesDerivees(21, 16, 17), 21, 16, 17, Map.of(), Set.of("Joyeux", "Rustique"), Vocation.WARDEN,
                10, Map.of(), List.of(), 1, 1, List.of("GRIEVOUS"), List.of("CONFIDENCE"), Set.of(), equipement(), NiveauDeVie.COURANT, Set.of("Langue commune"), "");
        jdbc.update("INSERT INTO one_ring_character_sheets (id, details) VALUES (?, ?)", c.id(), "{}");
        assertThatThrownBy(() -> fiches.finaliser(FicheCreeeAnneauUnique.depuis(c.id(), fiche), c.version(), maintenant)).isInstanceOf(DataIntegrityViolationException.class);
        var relue = creations.findById(c.id()).orElseThrow();
        assertThat(relue.version()).isEqualTo(0); assertThat(relue.status().name()).isEqualTo("DRAFT");
        assertThat(jdbc.queryForObject("SELECT details FROM one_ring_character_sheets WHERE id = ?", String.class, c.id())).isEqualTo("{}");
    }
    @Test void publieLeCatalogueEtRefuseLesValeursFabriqueesEtLaRichesseInsuffisante() throws Exception {
        mvc.perform(get("/api/v1/rule-systems/THE_ONE_RING_2E")).andExpect(status().isOk())
                .andExpect(jsonPath("$.oneRing.equipmentCatalog.length()").value(23))
                .andExpect(jsonPath("$.oneRing.nomsVocations.WARDEN").value("Protecteur"))
                .andExpect(jsonPath("$.oneRing.nomsRecompenses.KEEN").value("Acéré"))
                .andExpect(jsonPath("$.oneRing.nomsCultures.BARDINGS").value("Bardides"))
                .andExpect(jsonPath("$.oneRing.nomsAvantagesCulturels.SENS_HOBBIT").value("Sens hobbit"));
        var r=mvc.perform(post("/api/v1/character-creations").contentType("application/json").content("{\"system\":\"THE_ONE_RING_2E\"}")).andReturn();
        var c=json.readTree(r.getResponse().getContentAsByteArray());
        c=putChoix(c,"/one-ring/culture",Map.of("culture","ELVES_OF_LINDON"));
        String route="/api/v1/character-creations/"+c.get("id").asText()+"/one-ring/preparation";
        for(var decision:List.of(Map.of("monture",Map.of("type","CHEVAL")),Map.of("langues",Map.of("langues",List.of("FAUX"))),
                Map.of("equipement",Map.of("selection",Map.of("armes",List.of("ARC"),"armure","COTTE_DE_MAILLES"),"objetsUtiles",List.of("Pipe"))),
                Map.of("equipement",Map.of("combat",Map.of("armes",List.of(Map.of("nom","Arc","competence","ARCS","degats",999,"blessure",14,"charge",0,"qualites",List.of()))),"objetsUtiles",List.of("Pipe"))))) {
            var requete=new HashMap<String,Object>(decision); requete.put("version",c.get("version").asLong());
            mvc.perform(put(route).contentType("application/json").content(json.writeValueAsString(requete))).andExpect(status().isUnprocessableContent());
        }
        mvc.perform(get("/api/v1/character-creations/"+c.get("id").asText())).andExpect(jsonPath("$.version").value(c.get("version").asLong()));
    }

}
