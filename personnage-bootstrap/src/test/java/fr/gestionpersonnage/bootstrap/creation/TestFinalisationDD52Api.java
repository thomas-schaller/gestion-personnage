package fr.gestionpersonnage.bootstrap.creation;

import com.fasterxml.jackson.databind.*;
import fr.gestionpersonnage.application.dd52.*;
import fr.gestionpersonnage.application.creation.*;
import fr.gestionpersonnage.domain.dnd52.creation.CreationPersonnageDD52;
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
class TestFinalisationDD52Api {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired DepotCreationsPersonnages creations;
    @Autowired DepotFichesCreeesDD52 fiches;
    @Autowired JdbcTemplate jdbc;

    private JsonNode choix(JsonNode c, String suffixe, Map<String,Object> donnees) throws Exception {
        var requete = new HashMap<>(donnees); requete.put("version",c.get("version").asLong());
        var resultat = mvc.perform(put("/api/v1/character-creations/" + c.get("id").asText() + suffixe).contentType("application/json").content(json.writeValueAsString(requete)))
                .andExpect(status().isOk()).andReturn();
        return json.readTree(resultat.getResponse().getContentAsByteArray());
    }
    private JsonNode complete() throws Exception {
        var resultat = mvc.perform(post("/api/v1/character-creations").contentType("application/json").content("{\"system\":\"DND_2024\",\"name\":\"Gimli\"}"))
                .andExpect(status().isCreated()).andReturn();
        var c = json.readTree(resultat.getResponse().getContentAsByteArray());
        c = choix(c,"/origin",Map.of("dnd",Map.of("characterClass","FIGHTER","species","DWARF","background","CRIMINEL")));
        c = choix(c,"/attributes",Map.of("dnd",Map.of("scores",Map.of("FORCE",15,"DEXTERITE",14,"CONSTITUTION",13,"INTELLIGENCE",10,"SAGESSE",12,"CHARISME",8),"bonuses",Map.of("DEXTERITE",2,"CONSTITUTION",1))));
        c = choix(c,"/dnd/choices",Map.of("competencesClasse",Map.of("competences",List.of("ACROBATIES","PERCEPTION"))));
        c = choix(c,"/dnd/choices",Map.of("langues",Map.of("langues",List.of("ELFIQUE","NAIN"))));
        c = choix(c,"/dnd/choices",Map.of("equipementHistorique",Map.of("option","A")));
        String preparation = """
                {"identite":{"age":45,"taille":"MOYENNE","alignement":"NEUTRE_BON","genre":"Masculin","passe":"","present":"","apparence":"","personnalite":""},
                 "capacites":{"styleCombat":"DEFENSE","expertises":[],"bottesArmes":["EPEE_A_DEUX_MAINS","EPEE_LONGUE","ARC_COURT"],"outilsClasse":[],"outilsHistorique":[],"competencesEspece":[]},
                 "dons":[{"identifiant":"VIGILANT","toursDeMagie":[],"maitrises":[]}],
                 "sorts":{"toursDeMagie":[],"prepares":[],"grimoire":[],"toursDuTome":[],"rituelsDuTome":[]},
                 "equipementClasse":"A","armurePortee":"COTTE_DE_MAILLES","bouclierEquipe":false}
                """;
        return choix(c,"/dnd/choices",Map.of("preparation",Map.of("preparation",json.readTree(preparation))));
    }
    @Test void publieFinaliseEtRelitLesDouzeHistoriquesDuManuel() throws Exception {
        mvc.perform(get("/api/v1/rule-systems/DND_2024")).andExpect(status().isOk())
                .andExpect(jsonPath("$.dnd.backgroundDefinitions.length()").value(16))
                .andExpect(jsonPath("$.dnd.backgroundBonuses.NOBLE.length()").value(3))
                .andExpect(jsonPath("$.dnd.finalisation.outilsParDon.MUSICIEN.length()").value(10));
        var catalogue = fr.gestionpersonnage.domain.dnd52.creation.CatalogueCreationDD52.manuelJoueur();
        var srd = fr.gestionpersonnage.domain.dnd52.creation.CatalogueCreationDD52.srd();
        for (var historique : catalogue.historiques()) {
            if (srd.historiques().contains(historique)) continue;
            var c = complete();
            var preparation = (com.fasterxml.jackson.databind.node.ObjectNode) c.at("/dnd/donnees/preparation").deepCopy();
            c = choix(c, "/dnd/background", Map.of("background", historique.identifiant()));
            var bonus = historique.abilities().stream().sorted().toList();
            c = choix(c, "/attributes", Map.of("dnd", Map.of("scores", Map.of("FORCE",15,"DEXTERITE",14,"CONSTITUTION",13,"INTELLIGENCE",10,"SAGESSE",12,"CHARISME",8),
                    "bonuses", Map.of(bonus.get(0).name(), 2, bonus.get(1).name(), 1))));
            var competences = catalogue.classe("FIGHTER").configuration().competencesProposees().stream()
                    .filter(id -> !historique.configuration().competencesMaitrisees().contains(id)).sorted().limit(2).toList();
            c = choix(c, "/dnd/choices", Map.of("competencesClasse", Map.of("competences", competences)));
            c = choix(c, "/dnd/choices", Map.of("equipementHistorique", Map.of("option", "A")));
            var outils = historique.configuration().choixOutils().categories().stream()
                    .flatMap(cat -> fr.gestionpersonnage.domain.dnd52.creation.CatalogueOutilsDD52.CATEGORIES.get(cat).stream())
                    .sorted().limit(historique.configuration().choixOutils().nombre()).toList();
            ((com.fasterxml.jackson.databind.node.ObjectNode) preparation.get("capacites")).set("outilsHistorique", json.valueToTree(outils));
            var don = json.createObjectNode(); String idDon = historique.configuration().donOrigine();
            don.put("identifiant", idDon); don.putArray("toursDeMagie"); don.putArray("maitrises");
            if (idDon.startsWith("INITIE_A_LA_MAGIE_")) {
                String liste = fr.gestionpersonnage.domain.dnd52.creation.FinalisationDD52.listeSortsInitiation(idDon);
                var sorts = fr.gestionpersonnage.domain.dnd52.CatalogueSortsDD52.sorts().stream().filter(sort -> sort.classes().contains(liste))
                        .sorted(java.util.Comparator.comparing(fr.gestionpersonnage.domain.dnd52.SortDD52::identifiant)).toList();
                don.put("caracteristiqueMagie", "SAGESSE");
                don.set("toursDeMagie", json.valueToTree(sorts.stream().filter(sort -> sort.niveau() == 0).limit(2).map(fr.gestionpersonnage.domain.dnd52.SortDD52::identifiant).toList()));
                don.put("sortNiveau1", sorts.stream().filter(sort -> sort.niveau() == 1).findFirst().orElseThrow().identifiant());
            } else {
                var exclus = new HashSet<>(outils); exclus.addAll(historique.configuration().outilsMaitrises());
                var autorises = idDon.equals("DOUE") ? fr.gestionpersonnage.domain.dnd52.creation.CatalogueOutilsDD52.tous()
                        : fr.gestionpersonnage.domain.dnd52.creation.CatalogueDonsOrigineDD52.outilsProposes(idDon);
                don.set("maitrises", json.valueToTree(autorises.stream().filter(id -> !exclus.contains(id)).sorted().limit(3).toList()));
            }
            preparation.set("dons", json.createArrayNode().add(don));
            if (historique.identifiant().equals("VOYAGEUR")) preparation.put("outilEquipementHistorique", "JEU_DE_DES");
            c = choix(c, "/dnd/choices", Map.of("preparation", Map.of("preparation", preparation)));
            String id = c.get("id").asText();
            var resultat = mvc.perform(post("/api/v1/character-creations/" + id + "/dnd/finalize").contentType("application/json")
                    .content(json.writeValueAsString(Map.of("version", c.get("version").asLong()))))
                    .andExpect(status().isCreated()).andExpect(jsonPath("$.historique.identifiant").value(historique.identifiant())).andReturn();
            var fiche = json.readTree(resultat.getResponse().getContentAsByteArray());
            var relue = mvc.perform(get("/api/v1/dnd/character-sheets/" + id)).andExpect(status().isOk()).andReturn();
            assertThat(json.treeToValue(json.readTree(relue.getResponse().getContentAsByteArray()), FicheCreeeDD52.class))
                    .isEqualTo(json.treeToValue(fiche, FicheCreeeDD52.class));
        }
    }

    @Test void finaliseRelitEtClotureLaCreationAvecControleDeVersion() throws Exception {
        var c = complete(); String id = c.get("id").asText(); long version = c.get("version").asLong();
        mvc.perform(post("/api/v1/character-creations/" + id + "/dnd/finalize").contentType("application/json").content("{\"version\":0}"))
                .andExpect(status().isConflict());
        var resultat = mvc.perform(post("/api/v1/character-creations/" + id + "/dnd/finalize").contentType("application/json").content(json.writeValueAsString(Map.of("version",version))))
                .andExpect(status().isCreated()).andExpect(header().string("Location","/api/v1/dnd/character-sheets/"+id))
                .andExpect(jsonPath("$.pointsVie").value(13)).andExpect(jsonPath("$.classeArmure").value(17)).andExpect(jsonPath("$.initiative").value(5))
                .andExpect(jsonPath("$.mecanique.reserves.SECOND_SOUFFLE.maximum").value(2)).andReturn();
        var fiche = json.readTree(resultat.getResponse().getContentAsByteArray());
        var relue = mvc.perform(get("/api/v1/dnd/character-sheets/"+id)).andExpect(status().isOk()).andReturn();
        assertThat(json.readTree(relue.getResponse().getContentAsByteArray())).isEqualTo(fiche);
        var f = fiches.trouver(UUID.fromString(id)).orElseThrow().fiche(); f.setPointsVie(0);
        assertThat(fiches.trouver(UUID.fromString(id)).orElseThrow().fiche().pointsVie()).isEqualTo(13);
        mvc.perform(get("/api/v1/character-creations/"+id)).andExpect(jsonPath("$.status").value("FINALIZED")).andExpect(jsonPath("$.version").value(version+1))
                .andExpect(jsonPath("$.links.sheet.href").value("/api/v1/dnd/character-sheets/"+id))
                .andExpect(jsonPath("$.actions").isEmpty());
        mvc.perform(put("/api/v1/character-creations/"+id+"/identity").contentType("application/json").content(json.writeValueAsString(Map.of("version",version+1,"name","Autre"))))
                .andExpect(status().isUnprocessableContent());
        mvc.perform(post("/api/v1/character-creations/"+id+"/dnd/finalize").contentType("application/json").content(json.writeValueAsString(Map.of("version",version+1))))
                .andExpect(status().isConflict());
        mvc.perform(get("/api/v1/dnd/character-sheets/"+UUID.randomUUID())).andExpect(status().isNotFound());
    }
    @Test void prepareEtInterpreteSansRelancerNiModifierLaFiche() throws Exception {
        var c = complete();
        String id = c.get("id").asText();
        long version = c.get("version").asLong();
        String route = "/api/v1/character-creations/" + id + "/tests";
        mvc.perform(get(route)).andExpect(status().isUnprocessableContent());
        var resultat = mvc.perform(post("/api/v1/character-creations/" + id + "/dnd/finalize")
                .contentType("application/json").content(json.writeValueAsString(Map.of("version",version))))
                .andExpect(status().isCreated()).andReturn();
        var fiche = json.readTree(resultat.getResponse().getContentAsByteArray());
        mvc.perform(get(route)).andExpect(status().isOk()).andExpect(jsonPath("$.version").value(version + 1))
                .andExpect(jsonPath("$.tests.length()").value(30));
        for (String test : List.of("caracteristique:FORCE", "competence:ACROBATIES", "sauvegarde:FORCE")) {
            int bonus = switch (test) {
                case "caracteristique:FORCE" -> Math.floorDiv(fiche.at("/caracteristiques/FORCE").asInt() - 10, 2);
                case "competence:ACROBATIES" -> fiche.at("/bonusCompetences/ACROBATIES").asInt();
                default -> fiche.at("/jetsSauvegarde/FORCE").asInt();
            };
            var demande = Map.of("version",version + 1,"test",test,"options",Map.of("mode","avantage","difficulte","15"));
            mvc.perform(post(route + "/prepare").contentType("application/json").content(json.writeValueAsString(demande)))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.groupes[0].faces").value(20)).andExpect(jsonPath("$.groupes[0].quantity").value(2));
            var resolution = Map.of("demande",demande,"des",List.of(List.of(3,14)));
            mvc.perform(post(route + "/resolve").contentType("application/json").content(json.writeValueAsString(resolution)))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(14 + bonus));
            mvc.perform(post(route + "/resolve").contentType("application/json").content(json.writeValueAsString(Map.of("demande",demande,"des",List.of(List.of(3,21))))))
                    .andExpect(status().isUnprocessableContent());
        }
        mvc.perform(post(route + "/prepare").contentType("application/json").content(json.writeValueAsString(Map.of("version",version,"test","sauvegarde:FORCE","options",Map.of()))))
                .andExpect(status().isConflict());
        var relue = mvc.perform(get("/api/v1/dnd/character-sheets/" + id)).andExpect(status().isOk()).andReturn();
        assertThat(json.readTree(relue.getResponse().getContentAsByteArray())).isEqualTo(fiche);
    }
    @Test void annuleLaClotureSiLInsertionDeLaFicheEchoue() throws Exception {
        var c = complete(); UUID id = UUID.fromString(c.get("id").asText()); long version = c.get("version").asLong();
        var domaine = (CreationPersonnageDD52) creations.findById(id).orElseThrow();
        jdbc.update("INSERT INTO dnd_character_sheets (id,details) VALUES (?,?)",id,"{}");
        assertThatThrownBy(() -> fiches.finaliser(FicheCreeeDD52.depuis(domaine.finaliser()),version,Instant.now())).isInstanceOf(DataIntegrityViolationException.class);
        var relue = creations.findById(id).orElseThrow(); assertThat(relue.version()).isEqualTo(version); assertThat(relue.status().name()).isEqualTo("DRAFT");
        assertThat(jdbc.queryForObject("SELECT details FROM dnd_character_sheets WHERE id = ?",String.class,id)).isEqualTo("{}");
    }
    @Test void refuseUneCreationIncompleteEtPublieLesOptions() throws Exception {
        var resultat = mvc.perform(post("/api/v1/character-creations").contentType("application/json").content("{\"system\":\"DND_2024\",\"name\":\"Incomplet\"}"))
                .andExpect(status().isCreated()).andReturn();
        String id = json.readTree(resultat.getResponse().getContentAsByteArray()).get("id").asText();
        mvc.perform(post("/api/v1/character-creations/"+id+"/dnd/finalize").contentType("application/json").content("{\"version\":0}"))
                .andExpect(status().isUnprocessableContent());
        mvc.perform(get("/api/v1/rule-systems/DND_2024")).andExpect(status().isOk())
                .andExpect(jsonPath("$.dnd.finalisation.sorts[?(@.identifiant == 'LUMIERE')].nom").value(org.hamcrest.Matchers.contains("Lumière")))
                .andExpect(jsonPath("$.dnd.finalisation.sorts").isNotEmpty())
                .andExpect(jsonPath("$.dnd.nomsCaracteristiques.FORCE").value("Force"))
                .andExpect(jsonPath("$.dnd.nomsCaracteristiques.SAGESSE").value("Sagesse"))
                .andExpect(jsonPath("$.dnd.finalisation.nomsOutils.OUTILS_DE_VOLEUR").value("Outils de voleur"))
                .andExpect(jsonPath("$.dnd.finalisation.nomsCategoriesOutils.INSTRUMENTS_DE_MUSIQUE").value("Instruments de musique"))
                .andExpect(jsonPath("$.scope").value("LEVEL_ONE_V1"));
    }
    @Test void finaliseUneNouvelleEspeceEtConserveLaLigneeEtSaMagieApresRelecture() throws Exception {
        var c = complete();
        var preparation = (com.fasterxml.jackson.databind.node.ObjectNode) c.at("/dnd/donnees/preparation").deepCopy();
        ((com.fasterxml.jackson.databind.node.ObjectNode) preparation.get("capacites")).set("competencesEspece",json.valueToTree(List.of("INTUITION")));
        preparation.set("heritage",json.valueToTree(Map.of("heritage","DROW","caracteristiqueMagie","SAGESSE")));
        c = choix(c,"/dnd/species",Map.of("species","ELF"));
        assertThat(c.at("/dnd/donnees/preparation/heritage").isMissingNode() || c.at("/dnd/donnees/preparation/heritage").isNull()).isTrue();
        assertThat(c.at("/dnd/donnees/preparation/capacites/styleCombat").asText()).isEqualTo("DEFENSE");
        c = choix(c,"/dnd/choices",Map.of("preparation",Map.of("preparation",preparation)));
        String id = c.get("id").asText();
        mvc.perform(post("/api/v1/character-creations/" + id + "/dnd/finalize").contentType("application/json").content(json.writeValueAsString(Map.of("version",c.get("version").asLong()))))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.mecanique.heritage.identifiant").value("DROW"))
                .andExpect(jsonPath("$.mecanique.visionDansLeNoirPieds").value(120));
        mvc.perform(get("/api/v1/dnd/character-sheets/"+id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.mecanique.magie[0].identifiant").value("MAGIE_ESPECE_ELF"))
                .andExpect(jsonPath("$.mecanique.magie[0].toursDeMagie[0]").value("LUMIERES_DANSANTES"));
        var relue = (CreationPersonnageDD52) creations.findById(UUID.fromString(id)).orElseThrow();
        assertThat(relue.donnees().preparation().heritage().heritage()).isEqualTo("DROW");
        assertThat(relue.donnees().espece().configuration().heritages()).hasSize(3);
        var fiche = fiches.trouver(UUID.fromString(id)).orElseThrow().fiche();
        fiche.lancerSort("MAGIE_ESPECE_ELF","LUMIERES_DANSANTES",fr.gestionpersonnage.domain.dnd52.ModeLancementDD52.A_VOLONTE);
        assertThat(fiche.immuniteSommeilMagique()).isTrue();
        mvc.perform(get("/api/v1/rule-systems/DND_2024")).andExpect(jsonPath("$.dnd.species.length()").value(9));
    }
    @Test void finaliseEtRelitLeSoldeExactEtLesPrixDesAchats() throws Exception {
        mvc.perform(get("/api/v1/rule-systems/DND_2024")).andExpect(status().isOk())
                .andExpect(jsonPath("$.dnd.finalisation.nomsLangues.ELFIQUE").value("Elfique"))
                .andExpect(jsonPath("$.dnd.finalisation.nomsAlignements.NEUTRE_BON").value("Neutre bon"))
                .andExpect(jsonPath("$.dnd.finalisation.nomsOrdres.GARDIEN").value("Gardien"))
                .andExpect(jsonPath("$.dnd.finalisation.nomsStylesCombat.COMBAT_A_DEUX_ARMES").value("Combat à deux armes"))
                .andExpect(jsonPath("$.dnd.methodesCaracteristiques.length()").value(3))
                .andExpect(jsonPath("$.dnd.finalisation.armures.length()").value(12))
                .andExpect(jsonPath("$.dnd.finalisation.nomsCapacites.SECOND_SOUFFLE").value("Second souffle"))
                .andExpect(jsonPath("$.dnd.finalisation.nomsProprietesArmes.LEGERE").value("Légère"))
                .andExpect(jsonPath("$.dnd.finalisation.nomsTypesDegats.PERFORANTS").value("Perforants"))
                .andExpect(jsonPath("$.dnd.finalisation.nomsTailles.MOYENNE").value("Moyenne"))
                .andExpect(jsonPath("$.dnd.finalisation.nomsRessources.EMPLACEMENTS_DE_SORTS").value("Emplacements de sorts"));
        var c = complete();
        c = choix(c,"/dnd/choices",Map.of("equipementHistorique",Map.of("option","B")));
        var modification = json.readTree("""
                {"equipementClasse":"C","armurePortee":"COTTE_DE_MAILLES",
                 "achats":[{"identifiant":"COTTE_DE_MAILLES","quantite":1},{"identifiant":"DAGUE","quantite":2},{"identifiant":"TORCHE","quantite":1}]}
                """);
        String route = "/api/v1/character-creations/" + c.get("id").asText();
        c = json.readTree(mvc.perform(patch(route+"/dnd/preparation").contentType("application/json")
                .content(json.writeValueAsString(Map.of("version",c.get("version").asLong(),"preparation",modification))))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray());
        var resultat = mvc.perform(post(route+"/dnd/finalize").contentType("application/json")
                .content(json.writeValueAsString(Map.of("version",c.get("version").asLong()))))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.mecanique.soldeCuivre").value(12599))
                .andExpect(jsonPath("$.mecanique.piecesOr").value(125))
                .andExpect(jsonPath("$.mecanique.achats[0].totalCuivre").value(7500)).andReturn();
        var relue = mvc.perform(get("/api/v1/dnd/character-sheets/"+c.get("id").asText())).andExpect(status().isOk()).andReturn();
        assertThat(json.readTree(relue.getResponse().getContentAsByteArray())).isEqualTo(json.readTree(resultat.getResponse().getContentAsByteArray()));
        mvc.perform(patch(route+"/dnd/preparation").contentType("application/json")
                .content(json.writeValueAsString(Map.of("version",c.get("version").asLong()+1,"preparation",Map.of("achats",List.of())))))
                .andExpect(status().isUnprocessableContent());
    }

}
