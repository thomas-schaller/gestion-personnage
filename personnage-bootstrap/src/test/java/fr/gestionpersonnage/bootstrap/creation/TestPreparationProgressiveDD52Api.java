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

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:progressive-dnd;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver", "spring.datasource.username=sa", "spring.datasource.password="
})
@AutoConfigureMockMvc
class TestPreparationProgressiveDD52Api {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    private JsonNode debut(String classe, String historique) throws Exception {
        var c = lire(mvc.perform(post("/api/v1/character-creations").contentType("application/json").content("{\"system\":\"DND_2024\"}")).andExpect(status().isCreated()).andReturn().getResponse().getContentAsByteArray());
        c = choisir(c, "/dnd/class", Map.of("characterClass", classe));
        return choisir(c, "/dnd/background", Map.of("background", historique));
    }
    private String chemin(JsonNode c) { return "/api/v1/character-creations/" + c.get("id").asText(); }
    private JsonNode lire(byte[] valeur) throws Exception { return json.readTree(valeur); }
    private JsonNode choisir(JsonNode c, String suffixe, Map<String,Object> donnees) throws Exception {
        var requete = new HashMap<>(donnees); requete.put("version", c.get("version").asLong());
        return lire(mvc.perform(put(chemin(c) + suffixe).contentType("application/json").content(json.writeValueAsString(requete)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray());
    }
    private JsonNode preparer(JsonNode c, String modification) throws Exception {
        mvc.perform(patch(chemin(c) + "/dnd/preparation").contentType("application/json")
                .content(json.writeValueAsString(Map.of("version", c.get("version").asLong(), "preparation", json.readTree(modification)))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.version").value(c.get("version").asLong() + 1));
        return lire(mvc.perform(get(chemin(c))).andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray());
    }
    private void etape(JsonNode c, String attendue) { assertThat(c.get("nextStep").asText()).isEqualTo(attendue); }

    @Test void parcourtChaqueEtapeDansLOrdreEnRelisantLeBrouillonApresChaqueSauvegarde() throws Exception {
        var c = debut("FIGHTER", "SOLDAT"); etape(c, "MAITRISES_ORIGINES");
        assertThat(c.at("/dnd/donnees/preparation/dons/0/identifiant").asText()).isEqualTo("ATTAQUANT_SAUVAGE");
        c = choisir(c, "/dnd/origin-proficiencies", Map.of("competencesClasse", Map.of("competences", List.of("ACROBATIES", "PERCEPTION")), "preparation", Map.of("capacites", Map.of("outilsHistorique", List.of("JEU_DE_DES"))))); etape(c, "EQUIPEMENT_ORIGINES");
        c = choisir(c, "/dnd/starting-equipment", Map.of("equipementHistorique", Map.of("option", "A"), "preparation", Map.of("equipementClasse", "A"))); etape(c, "ESPECE");
        c = choisir(c, "/dnd/species", Map.of("species", "DWARF")); etape(c, "TAILLE");
        assertThat(c.at("/dnd/donnees/preparation/dons/0/identifiant").asText()).isEqualTo("ATTAQUANT_SAUVAGE");
        assertThat(c.at("/dnd/donnees/preparation/capacites/outilsHistorique/0").asText()).isEqualTo("JEU_DE_DES");
        c = preparer(c, "{\"identite\":{\"taille\":\"MOYENNE\"}}"); etape(c, "LANGUES");
        c = choisir(c, "/dnd/choices", Map.of("langues", Map.of("langues", List.of("ELFIQUE", "NAIN")))); etape(c, "GENERER_VALEURS");
        c = choisir(c, "/attributes", Map.of("dnd", Map.of("scores", Map.of("FORCE",15,"DEXTERITE",14,"CONSTITUTION",13,"INTELLIGENCE",10,"SAGESSE",12,"CHARISME",8), "bonuses", Map.of("FORCE",2,"CONSTITUTION",1))));
        etape(c, "ALIGNEMENT");
        c = preparer(c, "{\"identite\":{\"alignement\":\"NEUTRE\"}}"); etape(c, "APTITUDES_CLASSE");
        c = preparer(c, "{\"capacites\":{\"styleCombat\":\"DEFENSE\"}}"); etape(c, "APTITUDES_CLASSE");
        c = preparer(c, "{\"capacites\":{\"bottesArmes\":[\"EPEE_A_DEUX_MAINS\",\"EPEE_LONGUE\",\"ARC_COURT\"]}}"); etape(c, "EQUIPEMENT_CLASSE");
        c = preparer(c, "{\"equipementClasse\":\"A\",\"armurePortee\":\"COTTE_DE_MAILLES\"}"); etape(c, "AGE");
        c = preparer(c, "{\"identite\":{\"age\":30}}"); etape(c, "NOM");
        assertThat(c.at("/dnd/donnees/preparation/identite/passe").isMissingNode()).isTrue();
        c = choisir(c, "/identity", Map.of("name", "Armand"));
        assertThat(c.path("nextStep").isNull() || c.path("nextStep").isMissingNode()).isTrue(); assertThat(c.at("/dnd/elementsManquants").isEmpty()).isTrue();
        mvc.perform(post(chemin(c) + "/dnd/finalize").contentType("application/json").content(json.writeValueAsString(Map.of("version", c.get("version").asLong()))))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.nom").value("Armand")).andExpect(jsonPath("$.passe").value(""));
        mvc.perform(patch(chemin(c) + "/dnd/preparation").contentType("application/json").content(json.writeValueAsString(Map.of("version", c.get("version").asLong() + 1, "preparation", Map.of("identite", Map.of("age", 40))))))
                .andExpect(status().isUnprocessableContent());
    }

    @Test void fusionneLesSousObjetsEffaceExplicitementEtRefuseLesEcrituresPerimeesOuInvalides() throws Exception {
        var c = debut("FIGHTER", "CRIMINEL");
        c = preparer(c, "{\"identite\":{\"age\":30,\"genre\":\"Non précisé\"},\"dons\":[{\"identifiant\":\"VIGILANT\"}]}");
        c = preparer(c, "{\"identite\":{\"age\":null,\"passe\":\"Test\"}}");
        assertThat(c.at("/dnd/donnees/preparation/identite/age").isMissingNode() || c.at("/dnd/donnees/preparation/identite/age").isNull()).isTrue();
        assertThat(c.at("/dnd/donnees/preparation/identite/genre").asText()).isEqualTo("Non précisé");
        for (String modification : List.of("{\"champInconnu\":true}", "{\"champInconnu\":null}", "{\"identite\":{\"champInconnu\":null}}", "{\"identite\":{\"age\":-1}}", "{\"capacites\":{\"styleCombat\":\"FAUX\"}}", "{\"dons\":[{\"identifiant\":\"INCONNU\"}]}")) {
            mvc.perform(patch(chemin(c) + "/dnd/preparation").contentType("application/json")
                    .content(json.writeValueAsString(Map.of("version", c.get("version").asLong(), "preparation", json.readTree(modification)))))
                    .andExpect(status().isUnprocessableContent());
        }
        mvc.perform(patch(chemin(c) + "/dnd/preparation").contentType("application/json")
                .content(json.writeValueAsString(Map.of("version", c.get("version").asLong() - 1, "preparation", Map.of("identite", Map.of("age", 50))))))
                .andExpect(status().isConflict());
        mvc.perform(post(chemin(c) + "/dnd/finalize").contentType("application/json").content(json.writeValueAsString(Map.of("version", c.get("version").asLong()))))
                .andExpect(status().isUnprocessableContent());
        var relue = lire(mvc.perform(get(chemin(c))).andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray());
        assertThat(relue).isEqualTo(c);
    }

    @Test void sauvegardeUnDonDeMagieEtLesSortsParPetitsGroupesAvantLaFinalisation() throws Exception {
        var c = debut("WIZARD", "ACOLYTE");
        c = preparer(c, "{\"dons\":[{\"identifiant\":\"INITIE_A_LA_MAGIE_CLERC\"}]}"); etape(c, "MAITRISES_ORIGINES");
        c = preparer(c, "{\"dons\":[{\"identifiant\":\"INITIE_A_LA_MAGIE_CLERC\",\"caracteristiqueMagie\":\"SAGESSE\",\"toursDeMagie\":[\"ASSISTANCE\",\"LUMIERE\"],\"sortNiveau1\":\"BENEDICTION\"}]}");
        etape(c, "MAITRISES_ORIGINES");
        c = preparer(c, "{\"sorts\":{\"toursDeMagie\":[\"MAIN_DU_MAGE\"]}}");
        c = preparer(c, "{\"sorts\":{\"grimoire\":[\"ALARME\"]}}");
        assertThat(c.at("/dnd/donnees/preparation/sorts/toursDeMagie/0").asText()).isEqualTo("MAIN_DU_MAGE");
        assertThat(c.at("/dnd/donnees/preparation/sorts/grimoire/0").asText()).isEqualTo("ALARME");
        mvc.perform(patch(chemin(c) + "/dnd/preparation").contentType("application/json")
                .content(json.writeValueAsString(Map.of("version", c.get("version").asLong(), "preparation", Map.of("sorts", Map.of("toursDeMagie", List.of("ASSISTANCE")))))))
                .andExpect(status().isUnprocessableContent());
    }
    @Test void enregistreLesDesExternesSansAppelerLeGenerateurDuGestionnaire() throws Exception {
        var c = debut("FIGHTER", "CRIMINEL");
        c = choisir(c,"/dnd/species",Map.of("species","DWARF"));
        var tirages = List.of(List.of(1,2,3,4),List.of(6,6,6,1),List.of(1,1,1,1),List.of(4,4,4,4),List.of(5,5,5,5),List.of(2,2,2,2));
        var scores = Map.of("FORCE",9,"DEXTERITE",18,"CONSTITUTION",3,"INTELLIGENCE",12,"SAGESSE",15,"CHARISME",6);
        c = choisir(c,"/attributes",Map.of("dnd",Map.of("scores",scores,"bonuses",Map.of("DEXTERITE",2,"CONSTITUTION",1),"methode","TIRAGE_AUX_DES","tirages",tirages)));
        assertThat(c.at("/dnd/abilities/methode").asText()).isEqualTo("TIRAGE_AUX_DES");
        var relue = lire(mvc.perform(get(chemin(c))).andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray());
        assertThat(relue.at("/dnd/donnees/tiragesCaracteristiques")).isEqualTo(c.at("/dnd/abilities/tirages"));
        assertThat(relue.at("/dnd/calculated/scores/DEXTERITE").asInt()).isEqualTo(20);
        mvc.perform(put(chemin(c)+"/attributes").contentType("application/json").content(json.writeValueAsString(Map.of("version",c.get("version").asLong(),"dnd",Map.of("scores",Map.of("FORCE",10,"DEXTERITE",18,"CONSTITUTION",3,"INTELLIGENCE",12,"SAGESSE",15,"CHARISME",6),"bonuses",Map.of("DEXTERITE",2,"CONSTITUTION",1),"methode","TIRAGE_AUX_DES","tirages",tirages)))))
                .andExpect(status().isUnprocessableContent());
    }

    @Test void sauvegardeEtRepartitLeTirageServeurAvecControleDeVersion() throws Exception {
        var c = debut("FIGHTER", "CRIMINEL");
        c = choisir(c,"/dnd/species",Map.of("species","DWARF"));
        long version = c.get("version").asLong(); String route = chemin(c) + "/dnd/ability-rolls";
        c = lire(mvc.perform(post(route).contentType("application/json").content(json.writeValueAsString(Map.of("version",version))))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray());
        var tirages = c.at("/dnd/donnees/tiragesCaracteristiques"); assertThat(tirages.size()).isEqualTo(6);
        var valeurs = new ArrayList<Integer>();
        for (var groupe : tirages) {
            assertThat(groupe.size()).isEqualTo(4); var des = new ArrayList<Integer>();
            groupe.forEach(d -> { assertThat(d.asInt()).isBetween(1,6); des.add(d.asInt()); });
            des.sort(Comparator.reverseOrder()); valeurs.add(des.get(0)+des.get(1)+des.get(2));
        }
        var relue = lire(mvc.perform(get(chemin(c))).andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray());
        assertThat(relue.at("/dnd/donnees/tiragesCaracteristiques")).isEqualTo(tirages);
        var scores = new LinkedHashMap<String,Integer>(); String[] noms = {"FORCE","DEXTERITE","CONSTITUTION","INTELLIGENCE","SAGESSE","CHARISME"};
        for (int j=0;j<6;j++) scores.put(noms[j],valeurs.get(j));
        c = choisir(c,"/attributes",Map.of("dnd",Map.of("scores",scores,"bonuses",Map.of("DEXTERITE",2,"CONSTITUTION",1),"methode","TIRAGE_AUX_DES","tirages",tirages)));
        assertThat(c.at("/dnd/abilities/methode").asText()).isEqualTo("TIRAGE_AUX_DES");
        mvc.perform(post(route).contentType("application/json").content(json.writeValueAsString(Map.of("version",version))))
                .andExpect(status().isConflict());
        c = choisir(c,"/attributes",Map.of("dnd",Map.of("scores",Map.of("FORCE",15,"DEXTERITE",15,"CONSTITUTION",15,"INTELLIGENCE",8,"SAGESSE",8,"CHARISME",8),"bonuses",Map.of("DEXTERITE",2,"CONSTITUTION",1),"methode","ACHAT_DE_POINTS")));
        assertThat(c.at("/dnd/calculated/scores/DEXTERITE").asInt()).isEqualTo(17);
    }

    @Test void lePanierSeRelitEtRefuseLesPrixClientsLesDoublonsEtLeDepassement() throws Exception {
        var c = debut("FIGHTER","CRIMINEL");
        c = preparer(c,"{\"achats\":[{\"identifiant\":\"DAGUE\",\"quantite\":2}]}");
        assertThat((c.at("/dnd/achats/budgetCuivre").isNull() || c.at("/dnd/achats/budgetCuivre").isMissingNode())).isTrue();
        c = choisir(c,"/dnd/choices",Map.of("equipementHistorique",Map.of("option","B")));
        c = preparer(c,"{\"equipementClasse\":\"C\"}");
        assertThat(c.at("/dnd/achats/depensesCuivre").asInt()).isEqualTo(400);
        assertThat(c.at("/dnd/achats/soldeCuivre").asInt()).isEqualTo(20100);
        for (String panier : List.of(
                "[{\"identifiant\":\"HARNOIS\",\"quantite\":1}]",
                "[{\"identifiant\":\"DAGUE\",\"quantite\":1,\"prixCuivre\":0}]",
                "[{\"identifiant\":\"DAGUE\",\"quantite\":0}]",
                "[{\"identifiant\":\"FAUX\",\"quantite\":1}]",
                "[{\"identifiant\":\"DAGUE\",\"quantite\":1},{\"identifiant\":\"DAGUE\",\"quantite\":1}]")) {
            mvc.perform(patch(chemin(c)+"/dnd/preparation").contentType("application/json")
                    .content(json.writeValueAsString(Map.of("version",c.get("version").asLong(),"preparation",json.readTree("{\"achats\":"+panier+"}")))))
                    .andExpect(status().isUnprocessableContent());
        }
        c = preparer(c,"{\"achats\":[]}");
        assertThat(c.at("/dnd/achats/soldeCuivre").asInt()).isEqualTo(20500);
    }

}
