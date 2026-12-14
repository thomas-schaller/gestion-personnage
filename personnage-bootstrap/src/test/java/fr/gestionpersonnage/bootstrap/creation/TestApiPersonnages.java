package fr.gestionpersonnage.bootstrap.creation;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.gestionpersonnage.adapter.in.rest.creation.ReponseGuide;
import fr.gestionpersonnage.adapter.out.persistence.anneauuniquev2.creation.CodecCreationPersonnageAnneauUniqueV2;
import fr.gestionpersonnage.adapter.out.persistence.creation.CodecCreationPersonnage;
import fr.gestionpersonnage.application.RegistreSystemes;
import fr.gestionpersonnage.application.anneauuniquev2.creation.FournisseurGuideCreationAnneauUniqueV2;
import fr.gestionpersonnage.application.creation.DepotCreationsPersonnages;
import fr.gestionpersonnage.application.creation.RegistreFabriquesCreations;
import fr.gestionpersonnage.application.creation.RegistreGuidesCreation;
import fr.gestionpersonnage.domain.Systeme;
import fr.gestionpersonnage.domain.anneauunique2.Attributs;
import fr.gestionpersonnage.domain.anneauunique2.Culture;
import fr.gestionpersonnage.domain.anneauunique2.FabriqueSysteme;
import fr.gestionpersonnage.domain.anneauunique2.Vocation;
import fr.gestionpersonnage.domain.anneauunique2.creation.CatalogueCulturesCreation;
import fr.gestionpersonnage.domain.anneauunique2.creation.CreationPersonnageAnneauUnique2;
import fr.gestionpersonnage.domain.anneauunique2.creation.CultureCreation;
import fr.gestionpersonnage.domain.anneauunique2.creation.FabriqueCreationPersonnageAnneauUnique2;
import fr.gestionpersonnage.domain.dnd52.FabriqueSystemeDD52e;
import fr.gestionpersonnage.domain.dnd52.creation.CreationPersonnageDD52;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpMethod;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:character-api;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver", "spring.datasource.username=sa", "spring.datasource.password="
})
@AutoConfigureMockMvc
class TestApiPersonnages {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired DepotCreationsPersonnages repository;
    @Autowired JdbcTemplate jdbc;
    @Autowired ApplicationContext contexte;
    @Autowired RegistreSystemes systemes;
    @Autowired RegistreFabriquesCreations fabriques;
    @Autowired RegistreGuidesCreation guides;

    @Test
    void tousLesComposantsPartagentLesSystemesDesFournisseursSingletons() {
        var attendus = Map.of(
                "systemeDD52", FabriqueSystemeDD52e.INSTANCE.getSysteme(),
                "systemeAnneauUniqueV2", FabriqueSysteme.INSTANCE.getSysteme());
        assertThat(contexte.getBeansOfType(Systeme.class)).containsOnlyKeys(attendus.keySet());
        for (var entree : attendus.entrySet()) {
            var attendu = entree.getValue();
            assertThat(contexte.getBean(entree.getKey())).isSameAs(attendu);
            assertThat(systemes.pourIdentifiant(attendu.identifiant())).isSameAs(attendu);
            assertThat(guides.pourSysteme(attendu).system()).isSameAs(attendu);
            var fabrique = fabriques.pourSysteme(attendu);
            assertThat(fabrique.systeme()).isSameAs(attendu);
            assertThat(fabrique.creer(UUID.randomUUID(), "Test singleton", Instant.now()).system()).isSameAs(attendu);
            var codec = contexte.getBeansOfType(CodecCreationPersonnage.class).values().stream()
                    .filter(c -> c.systeme().identifiant().equals(attendu.identifiant()))
                    .findFirst().orElseThrow();
            assertThat(codec.systeme()).isSameAs(attendu);
            assertThat(codec.systeme()).isSameAs(codec.systeme());
        }
        assertThat(FabriqueSystemeDD52e.INSTANCE.getSysteme()).isSameAs(attendus.get("systemeDD52"));
        assertThat(FabriqueSysteme.INSTANCE.getSysteme()).isSameAs(attendus.get("systemeAnneauUniqueV2"));
        assertThat(attendus.get("systemeDD52")).isNotSameAs(attendus.get("systemeAnneauUniqueV2"));
    }

    @Test
    void lesGuidesExposentLesParcoursPropresAuxJeuxAvecLeursSousEtapes() throws Exception {
        mvc.perform(get("/api/v1/rule-systems/DND_2024"))
                .andExpect(jsonPath("$.steps.length()").value(5))
                .andExpect(jsonPath("$.steps[0].id").value("CLASSE"))
                .andExpect(jsonPath("$.steps[0].substeps[0].id").value("NIVEAU_EXPERIENCE"))
                .andExpect(jsonPath("$.steps[0].substeps[1].id").value("FORMATIONS_ARMURES"))
                .andExpect(jsonPath("$.steps[0].substeps[1].implemented").value(true))
                .andExpect(jsonPath("$.steps[1].substeps[0].substeps[0].id").value("MAITRISES_ORIGINES"))
                .andExpect(jsonPath("$.steps[4].id").value("FINALISATION"));
        mvc.perform(get("/api/v1/rule-systems/THE_ONE_RING_2E"))
                .andExpect(jsonPath("$.steps.length()").value(5))
                .andExpect(jsonPath("$.steps[0].id").value("ORIGINES_AU"))
                .andExpect(jsonPath("$.steps[0].substeps[2].id").value("ATTRIBUTS"))
                .andExpect(jsonPath("$.steps[1].substeps[3].id").value("VOCATION"))
                .andExpect(jsonPath("$.steps[1].substeps[4].id").value("APTITUDES_VOCATION"))
                .andExpect(jsonPath("$.steps[2].substeps[1].id").value("LANGUES_OPTIONNELLES"))
                .andExpect(jsonPath("$.steps[2].substeps[2].id").value("MONTURE"))
                .andExpect(jsonPath("$.steps[3].substeps[2].id").value("VERTU"))
                .andExpect(jsonPath("$.steps[4].substeps[0].actionIds[0]").value("finalize"));
    }

    @Test
    void sauvegardeLaClasseSeulePuisLesChoixOrigineSeparesSansNomInitial() throws Exception {
        var creation = send(HttpMethod.POST, "/character-creations", Map.of("system", "DND_2024"), 201);
        assertThat(creation.get("nextStep").asText()).isEqualTo("CLASSE");
        assertThat(creation.at("/dnd/level").asInt()).isEqualTo(1);
        assertThat(creation.at("/dnd/experience").asInt()).isZero();
        creation = send(HttpMethod.PUT, path(creation) + "/dnd/class",
                Map.of("version", 0, "characterClass", "FIGHTER"), 200);
        var reprise = send(HttpMethod.GET, path(creation), null, 200);
        assertThat(reprise).isEqualTo(creation);
        assertThat(reprise.at("/dnd/origin/characterClass").asText()).isEqualTo("FIGHTER");
        assertThat(reprise.at("/dnd/origin/background").isMissingNode()).isTrue();
        assertThat(reprise.get("nextStep").asText()).isEqualTo("HISTORIQUE");
        send(HttpMethod.PUT, path(creation) + "/dnd/class", Map.of("version", 0, "characterClass", "WIZARD"), 409);
        send(HttpMethod.PUT, path(creation) + "/attributes", Map.of("version", 1, "dnd", dndAbilities(13, 8)), 422);
        send(HttpMethod.PUT, path(creation) + "/one-ring/culture", Map.of("version", 1, "culture", "HOBBITS"), 422);
        creation = send(HttpMethod.PUT, path(creation) + "/dnd/background", Map.of("version", 1, "background", "SOLDAT"), 200);
        creation = send(HttpMethod.PUT, path(creation) + "/dnd/species", Map.of("version", 2, "species", "HUMAN"), 200);
        creation = send(HttpMethod.PUT, path(creation) + "/attributes", Map.of("version", 3, "dnd", dndAbilities(13, 8)), 200);
        assertThat(creation.at("/dnd/calculated/baseHitPoints").asInt()).isEqualTo(12);
        creation = send(HttpMethod.POST, path(creation) + "/validate-core", Map.of("version", 4), 200);
        assertThat(creation.get("nextStep").asText()).isEqualTo("MAITRISES_ORIGINES");
        creation = send(HttpMethod.PUT, path(creation) + "/dnd/class", Map.of("version", 5, "characterClass", "WIZARD"), 200);
        assertThat(creation.at("/dnd/abilities").isObject()).isTrue();
        assertThat(creation.at("/dnd/origin/background").asText()).isEqualTo("SOLDAT");
        assertThat(creation.get("status").asText()).isEqualTo("DRAFT");
    }

    @Test
    void sauvegardeLesAttributsCulturelsAvantLaVocation() throws Exception {
        var creation = send(HttpMethod.POST, "/character-creations", Map.of("system", "THE_ONE_RING_2E"), 201);
        assertThat(creation.get("nextStep").asText()).isEqualTo("CULTURE");
        creation = send(HttpMethod.PUT, path(creation) + "/one-ring/culture", Map.of("version", 0, "culture", "HOBBITS"), 200);
        creation = send(HttpMethod.PUT, path(creation) + "/attributes", Map.of("version", 1, "oneRingAttributeSet", 1), 200);
        assertThat(creation.at("/oneRing/calculated/endurance").asInt()).isEqualTo(21);
        assertThat(creation.at("/oneRing/origin/calling").isMissingNode()).isTrue();
        assertThat(send(HttpMethod.GET, path(creation), null, 200)).isEqualTo(creation);
        send(HttpMethod.POST, path(creation) + "/validate-core", Map.of("version", 2), 422);
        creation = send(HttpMethod.PUT, path(creation) + "/one-ring/calling", Map.of("version", 2, "calling", "WARDEN"), 200);
        assertThat(creation.at("/oneRing/attributeSet").asInt()).isEqualTo(1);
        creation = send(HttpMethod.POST, path(creation) + "/validate-core", Map.of("version", 3), 200);
        assertThat(creation.get("status").asText()).isEqualTo("CORE_VALIDATED");
        assertThat(creation.get("nextStep").asText()).isEqualTo("RANGS_COMPETENCES");
    }

    @Test
    void lesIdentifiantsCultureRestentStrictsEtSontConservesEnBase() throws Exception {
        var creation = create("THE_ONE_RING_2E");
        send(HttpMethod.PUT, path(creation) + "/one-ring/culture", Map.of("version", 0, "culture", 0), 400);
        var erreur = send(HttpMethod.PUT, path(creation) + "/one-ring/culture", Map.of("version", 0, "culture", "INCONNUE"), 400);
        assertThat(erreur.get("code").asText()).isEqualTo("INVALID_REQUEST");
        send(HttpMethod.PUT, path(creation) + "/origin", Map.of("version", 0, "oneRing",
                Map.of("culture", "INCONNUE", "calling", "WARDEN")), 400);
        creation = send(HttpMethod.PUT, path(creation) + "/one-ring/culture", Map.of("version", 0, "culture", "HOBBITS"), 200);
        String valeur = jdbc.queryForObject("SELECT details FROM character_creations WHERE id = ?", String.class,
                UUID.fromString(creation.get("id").asText()));
        assertThat(json.readTree(valeur).at("/origin/culture").asText()).isEqualTo("HOBBITS");
        assertThat(send(HttpMethod.GET, path(creation), null, 200)).isEqualTo(creation);
    }

    @Test
    void lesQuatreCulturesAjouteesSontProposeesEtPeuventEtreSauvegardees() throws Exception {
        var guide = send(HttpMethod.GET, "/rule-systems/THE_ONE_RING_2E", null, 200);
        assertThat(guide.at("/oneRing/culturalAttributes").size()).isEqualTo(6);
        for (var identifiant : List.of("DWARVES_OF_DURINS_FOLK", "ELVES_OF_LINDON",
                "MEN_OF_BREE", "RANGERS_OF_THE_NORTH")) {
            assertThat(guide.at("/oneRing/culturalAttributes/" + identifiant).size()).isEqualTo(6);
            var creation = create("THE_ONE_RING_2E");
            creation = send(HttpMethod.PUT, path(creation) + "/one-ring/culture",
                    Map.of("version", 0, "culture", identifiant), 200);
            creation = send(HttpMethod.PUT, path(creation) + "/attributes",
                    Map.of("version", 1, "oneRingAttributeSet", 6), 200);
            assertThat(creation.at("/oneRing/origin/culture").asText()).isEqualTo(identifiant);
            assertThat(creation.at("/oneRing/calculated/endurance").asInt()).isPositive();
            assertThat(send(HttpMethod.GET, path(creation), null, 200)).isEqualTo(creation);
        }
    }

    @Test
    void lesDonneesCulturellesEtLesChoixCumulesSontConservesParLApi() throws Exception {
        var creation = create("THE_ONE_RING_2E");
        creation = send(HttpMethod.PUT, path(creation) + "/one-ring/culture",
                Map.of("version", 0, "culture", "HOBBITS"), 200);
        assertThat(creation.at("/oneRing/donnees/avantageCulturel").asText()).isEqualTo("Sens hobbit");
        assertThat(creation.at("/oneRing/donnees/niveauDeVie").asText()).isEqualTo("COURANT");
        assertThat(creation.at("/oneRing/donnees/competences/DISCRETION").asText()).isEqualTo("ADEPTE");
        creation = send(HttpMethod.PUT, path(creation) + "/attributes",
                Map.of("version", 1, "oneRingAttributeSet", 1), 200);
        creation = send(HttpMethod.PUT, path(creation) + "/one-ring/skills",
                Map.of("version", 2, "favorite", "DISCRETION", "primaryCombat", "ARCS", "secondaryCombat", "EPEES"), 200);
        creation = send(HttpMethod.PUT, path(creation) + "/one-ring/distinctive-features",
                Map.of("version", 3, "features", List.of("Joyeux", "Rustique")), 200);
        creation = send(HttpMethod.PUT, path(creation) + "/one-ring/age",
                Map.of("version", 4, "age", 45), 200);
        creation = send(HttpMethod.PUT, path(creation) + "/one-ring/calling",
                Map.of("version", 5, "calling", "WARDEN"), 200);
        var relue = send(HttpMethod.GET, path(creation), null, 200);
        assertThat(relue).isEqualTo(creation);
        assertThat(relue.at("/oneRing/donnees/age").asInt()).isEqualTo(45);
        assertThat(relue.at("/oneRing/donnees/competences/ARCS").asText()).isEqualTo("APPRENTI");
        assertThat(relue.at("/oneRing/donnees/competencesFavorites/0").asText()).isEqualTo("DISCRETION");
        assertThat(relue.at("/oneRing/donnees/particularites").size()).isEqualTo(2);
        assertThat(relue.at("/oneRing/donnees/attributs/corps").asInt()).isEqualTo(3);
        assertThat(relue.at("/oneRing/donnees/caracteristiquesDerivees/enduranceMax").asInt()).isEqualTo(21);
        send(HttpMethod.PUT, path(creation) + "/one-ring/age", Map.of("version", 5, "age", 46), 409);
        send(HttpMethod.PUT, path(creation) + "/one-ring/distinctive-features",
                Map.of("version", 6, "features", List.of("Joyeux", "Grand")), 422);
        assertThat(send(HttpMethod.GET, path(creation), null, 200)).isEqualTo(relue);
        var guide = send(HttpMethod.GET, "/rule-systems/THE_ONE_RING_2E", null, 200);
        assertThat(guide.at("/oneRing/cultureRules/HOBBITS/particularitesProposees").size()).isEqualTo(8);
    }

    @Test
    void uneSauvegardeRecenteConserveSesValeursMemeSiLeCatalogueEvolue() throws Exception {
        var culture = CatalogueCulturesCreation.livreDeBase().pourIdentifiant("HOBBITS");
        var creation = new FabriqueCreationPersonnageAnneauUnique2().creer(UUID.randomUUID(), "Bilbo", Instant.now())
                .choisirCulture(culture, Instant.now()).choisirAttributs(6, Instant.now());
        var codec = new CodecCreationPersonnageAnneauUniqueV2(new CatalogueCulturesCreation(List.of(culture)));
        var valeur = codec.encoder(json, creation);
        var nouvelleConfiguration = new CultureCreation("HOBBITS", culture.culture(), 30, 8, 10,
                List.of(new Attributs(4, 5, 5)), culture.reglesCulturelles());
        var nouveauCodec = new CodecCreationPersonnageAnneauUniqueV2(new CatalogueCulturesCreation(List.of(nouvelleConfiguration)));
        var relue = nouveauCodec.decoder(json, creation.metadonnees(), valeur);
        assertThat(relue.donnees()).isEqualTo(creation.donnees());
        assertThat(relue.calculerValeurs()).isEqualTo(creation.calculerValeurs());
        var ancienne = nouveauCodec.decoder(json, creation.metadonnees(),
                "{\"origin\":{\"culture\":\"HOBBITS\"},\"attributeSet\":1}");
        assertThat(ancienne.donnees().attributs()).isEqualTo(new Attributs(4, 5, 5));
        assertThat(ancienne.calculerValeurs().endurance()).isEqualTo(34);
    }

    @Test
    void uneCultureSupplementaireEstExposeeParLeGuideEtRelueParLeCodec() throws Exception {
        var culture = new CultureCreation("TEST", new Culture("Culture de test"),
                22, 8, 10, List.of(new Attributs(4, 6, 4)),
                CatalogueCulturesCreation.livreDeBase().pourIdentifiant("HOBBITS").reglesCulturelles());
        var catalogue = new CatalogueCulturesCreation(List.of(culture));
        var creation = new FabriqueCreationPersonnageAnneauUnique2().creer(UUID.randomUUID(), "Test", Instant.now())
                .choisirCulture(culture, Instant.now()).choisirAttributs(1, Instant.now())
                .choisirVocation(Vocation.WARDEN, Instant.now());
        var codec = new CodecCreationPersonnageAnneauUniqueV2(catalogue);
        String valeur = codec.encoder(json, creation);
        assertThat(json.readTree(valeur).at("/origin/culture").asText()).isEqualTo("TEST");
        var relue = codec.decoder(json, creation.metadonnees(), valeur);
        assertThat(relue.details().origin().culture()).isSameAs(culture);
        assertThat(relue.calculerValeurs().endurance()).isEqualTo(26);
        var guide = new FournisseurGuideCreationAnneauUniqueV2(catalogue).fournir();
        var reponse = json.valueToTree(ReponseGuide.from(guide));
        assertThat(reponse.at("/oneRing/culturalAttributes/TEST").size()).isEqualTo(1);
        assertThat(reponse.at("/oneRing/culturalAttributes/HOBBITS").isMissingNode()).isTrue();
    }

    @Test
    void lesDonneesDndSeCumulentEtSontReluesApresUnChangementEspece() throws Exception {
        var c = create("DND_2024");
        c = send(HttpMethod.PUT, path(c) + "/origin", Map.of("version", 0, "dnd", dndOrigin("HUMAN")), 200);
        c = send(HttpMethod.PUT, path(c) + "/dnd/choices", Map.of("version", 1,
                "competencesClasse", Map.of("competences", List.of("INTUITION", "PERCEPTION"))), 200);
        c = send(HttpMethod.PUT, path(c) + "/dnd/choices", Map.of("version", 2,
                "langues", Map.of("langues", List.of("ELFIQUE", "NAIN"))), 200);
        c = send(HttpMethod.PUT, path(c) + "/dnd/choices", Map.of("version", 3,
                "equipementHistorique", Map.of("option", "B")), 200);
        c = send(HttpMethod.PUT, path(c) + "/attributes", Map.of("version", 4, "dnd", dndAbilities(13, 8)), 200);
        assertThat(c.at("/dnd/donnees/classe/configuration/formationsArmures").size()).isEqualTo(4);
        assertThat(c.at("/dnd/donnees/historique/configuration/donOrigine").asText()).isEqualTo("ATTAQUANT_SAUVAGE");
        assertThat(c.at("/dnd/donnees/valeursCalculees/baseHitPoints").asInt()).isEqualTo(12);
        c = send(HttpMethod.PUT, path(c) + "/dnd/species", Map.of("version", 5, "species", "DWARF"), 200);
        assertThat(c.at("/dnd/calculated/baseHitPoints").asInt()).isEqualTo(13);
        assertThat(c.at("/dnd/abilities").isObject()).isTrue();
        assertThat(c.at("/dnd/donnees/equipementHistorique/piecesOr").asInt()).isEqualTo(50);
        assertThat(c.at("/dnd/donnees/competencesClasse").size()).isEqualTo(2);
        assertThat(c.at("/dnd/donnees/languesChoisies").size()).isEqualTo(2);
        assertThat(send(HttpMethod.GET, path(c), null, 200)).isEqualTo(c);
        send(HttpMethod.PUT, path(c) + "/dnd/choices", Map.of("version", 6,
                "competencesClasse", Map.of("competences", List.of("ARCANES", "INTUITION"))), 422);
        send(HttpMethod.PUT, path(c) + "/dnd/choices", Map.of("version", 5,
                "equipementHistorique", Map.of("option", "A")), 409);
        assertThat(send(HttpMethod.GET, path(c), null, 200)).isEqualTo(c);
        c = send(HttpMethod.PUT, path(c) + "/dnd/background", Map.of("version", 6, "background", "CRIMINEL"), 200);
        assertThat(c.at("/dnd/abilities").isMissingNode()).isTrue();
        assertThat(c.at("/dnd/donnees/scoresInitiaux/FORCE").asInt()).isEqualTo(15);
        assertThat(c.at("/dnd/donnees/equipementHistorique").isMissingNode()).isTrue();
        assertThat(send(HttpMethod.GET, path(c), null, 200)).isEqualTo(c);
    }

    @Test
    void lesDonneesDndModernesSontFigeesEtLesAnciensJsonRestentLisibles() throws Exception {
        var initial = fr.gestionpersonnage.domain.dnd52.creation.CatalogueCreationDD52.srd();
        var creation = new fr.gestionpersonnage.domain.dnd52.creation.FabriqueCreationPersonnageDD52()
                .creer(UUID.randomUUID(), "Aria", Instant.now())
                .choisirOrigine(new fr.gestionpersonnage.domain.dnd52.creation.OrigineDD52(initial.classe("FIGHTER"), initial.espece("HUMAN"), initial.historique("SOLDAT")), Instant.now())
                .choisirCaracteristiques(json.convertValue(dndAbilities(13, 8), fr.gestionpersonnage.adapter.in.rest.dd52.creation.CaracteristiquesDonjonsEtDragonsDto.class).toDomain(), Instant.now());
        var codec = new fr.gestionpersonnage.adapter.out.persistence.dd52.creation.CodecCreationPersonnageDD52(initial);
        var sauvegarde = codec.encoder(json, creation);
        var classe = new fr.gestionpersonnage.domain.dnd52.ClassePersonnageDD52("FIGHTER", "Classe modifiée", 12, initial.classe("FIGHTER").configuration());
        var catalogue = new fr.gestionpersonnage.domain.dnd52.creation.CatalogueCreationDD52(List.of(classe), initial.especes(), initial.historiques());
        var nouveauCodec = new fr.gestionpersonnage.adapter.out.persistence.dd52.creation.CodecCreationPersonnageDD52(catalogue);
        var relue = nouveauCodec.decoder(json, creation.metadonnees(), sauvegarde);
        assertThat(relue.donnees()).isEqualTo(creation.donnees());
        assertThat(relue.calculerValeurs().baseHitPoints()).isEqualTo(12);
        var ancien = (com.fasterxml.jackson.databind.node.ObjectNode) json.readTree(sauvegarde);
        ancien.remove("donnees");
        var ancienne = nouveauCodec.decoder(json, creation.metadonnees(), ancien.toString());
        assertThat(ancienne.calculerValeurs().baseHitPoints()).isEqualTo(14);
        assertThat(ancienne.donnees().formationsArmures()).contains("ARMURES_LOURDES");
    }

    private JsonNode send(HttpMethod method, String path, Object body, int expectedStatus) throws Exception {
        var response = mvc.perform(request(method, "/api/v1" + path).contentType("application/json")
                        .content(json.writeValueAsBytes(body)))
                .andExpect(status().is(expectedStatus)).andReturn().getResponse();
        return json.readTree(response.getContentAsByteArray());
    }

    private JsonNode create(String system) throws Exception {
        var result = mvc.perform(post("/api/v1/character-creations").contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("name", "Test " + UUID.randomUUID(), "system", system))))
                .andExpect(status().isCreated()).andReturn().getResponse();
        var sheet = json.readTree(result.getContentAsByteArray());
        assertThat(result.getHeader("Location")).isEqualTo("/api/v1/character-creations/" + sheet.get("id").asText());
        return sheet;
    }

    private String path(JsonNode sheet) { return "/character-creations/" + sheet.get("id").asText(); }
    private long version(JsonNode sheet) { return sheet.get("version").asLong(); }
    private Map<String, Object> dndOrigin(String species) {
        return Map.of("characterClass", "FIGHTER", "species", species, "background", "SOLDAT");
    }
    private Map<String, Object> dndAbilities(int constitution, int charisma) {
        return Map.of("scores", Map.of("FORCE", 15, "DEXTERITE", 14, "CONSTITUTION", constitution,
                        "INTELLIGENCE", 12, "SAGESSE", 10, "CHARISME", charisma),
                "bonuses", Map.of("FORCE", 2, "CONSTITUTION", 1));
    }

    @Test
    void relitLesCreationsEnregistreesAvecLeModelePrecedent() throws Exception {
        String choixDD52 = """
                {"origin":{"characterClass":"FIGHTER","species":"DWARF","background":"SOLDAT"},
                 "abilities":{"scores":{"FORCE":15,"DEXTERITE":14,"CONSTITUTION":13,
                 "INTELLIGENCE":12,"SAGESSE":10,"CHARISME":8},"bonuses":{"FORCE":2,"CONSTITUTION":1}}}
                """;
        String choixAnneauUnique = """
                {"origin":{"culture":"HOBBITS","calling":"TREASURE_HUNTER"},"attributeSet":1}
                """;
        for (var systeme : new String[]{"DND_2024", "THE_ONE_RING_2E"}) {
            var id = UUID.randomUUID();
            var date = OffsetDateTime.parse("2026-12-11T00:00:00Z");
            jdbc.update("""
                    INSERT INTO character_creations (id, name, rule_system, version, status, created_at, updated_at, details)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                    """, id, "Ancienne creation", systeme, 3L, "CORE_VALIDATED", date, date,
                    systeme.equals("DND_2024") ? choixDD52 : choixAnneauUnique);
            var creation = repository.findById(id).orElseThrow();
            assertThat(creation.nextStep().identifiant()).isEqualTo(systeme.equals("DND_2024")
                    ? "MAITRISES_ORIGINES" : "RANGS_COMPETENCES");
            if (systeme.equals("DND_2024")) {
                assertThat(creation).isInstanceOf(CreationPersonnageDD52.class);
                assertThat(((CreationPersonnageDD52) creation).calculerValeurs().baseHitPoints()).isEqualTo(13);
            } else {
                assertThat(creation).isInstanceOf(CreationPersonnageAnneauUnique2.class);
                assertThat(((CreationPersonnageAnneauUnique2) creation).calculerValeurs().endurance()).isEqualTo(21);
            }
            mvc.perform(get("/api/v1/character-creations/" + id)).andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("CORE_VALIDATED"));
            send(HttpMethod.PUT, "/character-creations/" + id + "/identity", Map.of("version", 3, "name", "Fiche renommée"), 200);
            assertThat(repository.findById(id).orElseThrow().version()).isEqualTo(4);
        }
    }

    @Test
    void dndGuidedCreationPersistsAndRecalculatesAfterModification() throws Exception {
        var sheet = create("DND_2024");
        assertThat(sheet.get("nextStep").asText()).isEqualTo("CLASSE");
        sheet = send(HttpMethod.PUT, path(sheet) + "/origin", Map.of("version", version(sheet), "dnd", dndOrigin("DWARF")), 200);
        assertThat(sheet.get("nextStep").asText()).isEqualTo("MAITRISES_ORIGINES");
        sheet = send(HttpMethod.PUT, path(sheet) + "/attributes", Map.of("version", version(sheet), "dnd", dndAbilities(13, 8)), 200);
        assertThat(sheet.at("/dnd/calculated/baseHitPoints").asInt()).isEqualTo(13);
        assertThat(sheet.at("/dnd/calculated/modifiers/CHARISME").asInt()).isEqualTo(-1);
        sheet = send(HttpMethod.POST, path(sheet) + "/validate-core", Map.of("version", version(sheet)), 200);
        assertThat(sheet.get("status").asText()).isEqualTo("CORE_VALIDATED");
        assertThat(sheet.get("nextStep").asText()).isEqualTo("MAITRISES_ORIGINES");
        assertThat(sheet.get("limitations").isEmpty()).isFalse();
        mvc.perform(get("/api/v1" + path(sheet))).andExpect(status().isOk())
                .andExpect(jsonPath("$.dnd.calculated.baseHitPoints").value(13));
        sheet = send(HttpMethod.PUT, path(sheet) + "/attributes", Map.of("version", version(sheet), "dnd", dndAbilities(8, 13)), 200);
        assertThat(sheet.at("/dnd/calculated/baseHitPoints").asInt()).isEqualTo(10);
        assertThat(sheet.get("status").asText()).isEqualTo("DRAFT");
    }

    @Test
    void oneRingCreationAndCultureChangeResetOldAttributes() throws Exception {
        var sheet = create("THE_ONE_RING_2E");
        sheet = send(HttpMethod.PUT, path(sheet) + "/origin", Map.of("version", version(sheet), "oneRing",
                Map.of("culture", "BARDINGS", "calling", "CAPTAIN")), 200);
        sheet = send(HttpMethod.PUT, path(sheet) + "/attributes", Map.of("version", version(sheet), "oneRingAttributeSet", 1), 200);
        assertThat(sheet.at("/oneRing/calculated/endurance").asInt()).isEqualTo(25);
        assertThat(sheet.at("/oneRing/calculated/targetNumbers/heart").asInt()).isEqualTo(13);
        sheet = send(HttpMethod.POST, path(sheet) + "/validate-core", Map.of("version", version(sheet)), 200);
        sheet = send(HttpMethod.PUT, path(sheet) + "/origin", Map.of("version", version(sheet), "oneRing",
                Map.of("culture", "HOBBITS", "calling", "TREASURE_HUNTER")), 200);
        assertThat(sheet.get("nextStep").asText()).isEqualTo("ATTRIBUTS");
        assertThat(sheet.at("/oneRing/calculated").isMissingNode()).isTrue();
        sheet = send(HttpMethod.PUT, path(sheet) + "/attributes", Map.of("version", version(sheet), "oneRingAttributeSet", 1), 200);
        assertThat(sheet.at("/oneRing/calculated/endurance").asInt()).isEqualTo(21);
        mvc.perform(get("/api/v1" + path(sheet))).andExpect(status().isOk())
                .andExpect(jsonPath("$.oneRing.calculated.hope").value(16));
    }

    @Test
    void rejectsIncompleteCrossSystemAndInvalidChoicesWithoutSaving() throws Exception {
        var sheet = create("THE_ONE_RING_2E");
        send(HttpMethod.POST, path(sheet) + "/validate-core", Map.of("version", 0), 422);
        send(HttpMethod.PUT, path(sheet) + "/attributes", Map.of("version", 0, "oneRingAttributeSet", 1), 422);
        send(HttpMethod.PUT, path(sheet) + "/origin", Map.of("version", 0, "dnd", dndOrigin("HUMAN")), 422);
        sheet = send(HttpMethod.PUT, path(sheet) + "/origin", Map.of("version", 0, "oneRing",
                Map.of("culture", "HOBBITS", "calling", "WARDEN")), 200);
        send(HttpMethod.PUT, path(sheet) + "/attributes", Map.of("version", 1, "oneRingAttributeSet", 7), 422);
        mvc.perform(get("/api/v1" + path(sheet))).andExpect(jsonPath("$.version").value(1));
    }

    @Test
    void staleVersionReturnsConflictAndKeepsLastSavedName() throws Exception {
        var sheet = create("DND_2024");
        send(HttpMethod.PUT, path(sheet) + "/identity", Map.of("version", 0, "name", "Nouveau nom"), 200);
        var error = send(HttpMethod.PUT, path(sheet) + "/identity", Map.of("version", 0, "name", "Nom périmé"), 409);
        assertThat(error.get("code").asText()).isEqualTo("VERSION_CONFLICT");
        mvc.perform(get("/api/v1" + path(sheet))).andExpect(jsonPath("$.name").value("Nouveau nom"));
        send(HttpMethod.PUT, path(sheet) + "/identity", Map.of("name", "Sans version"), 422);
    }

    @Test
    void databaseCompareAndSwapRejectsAConcurrentWrite() throws Exception {
        var sheet = create("DND_2024");
        var id = UUID.fromString(sheet.get("id").asText());
        var original = repository.findById(id).orElseThrow();
        assertThat(repository.update(original.rename("Premier", Instant.now()), 0)).isTrue();
        assertThat(repository.update(original.rename("Second", Instant.now()), 0)).isFalse();
        assertThat(repository.findById(id).orElseThrow().name()).isEqualTo("Premier");
    }

    @Test
    void guidesExposeChoicesAndListsAreBoundedAndFilterable() throws Exception {
        var sheet = create("THE_ONE_RING_2E");
        mvc.perform(get("/api/v1" + path(sheet) + "/guide")).andExpect(status().isOk())
                .andExpect(jsonPath("$.oneRing.culturalAttributes.HOBBITS.length()").value(6));
        mvc.perform(get("/api/v1/rule-systems/DND_2024")).andExpect(status().isOk())
                .andExpect(jsonPath("$.system").value("DND_2024"))
                .andExpect(jsonPath("$.name").value("Donjons & Dragons 2024 — SRD 5.2"))
                .andExpect(jsonPath("$.dnd.standardArray[0]").value(15))
                .andExpect(jsonPath("$.dnd.classes.length()").value(12));
        mvc.perform(get("/api/v1/character-creations?system=THE_ONE_RING_2E&limit=1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].system").value("THE_ONE_RING_2E"));
        mvc.perform(get("/api/v1/character-creations?limit=101")).andExpect(status().isUnprocessableContent());
        mvc.perform(get("/api/v1/character-creations?offset=-1")).andExpect(status().isUnprocessableContent());
    }

    @Test
    void malformedRequestsAndUnknownCharactersHaveStableErrors() throws Exception {
        mvc.perform(get("/api/v1/character-creations/" + UUID.randomUUID())).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CREATION_NOT_FOUND"));
        mvc.perform(get("/api/v1/character-creations/not-a-uuid")).andExpect(status().isBadRequest());
        send(HttpMethod.POST, "/character-creations", Map.of("name", "X", "system", "DND_2014"), 400);
        mvc.perform(get("/api/v1/rule-systems/INCONNU")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/character-creations?system=INCONNU")).andExpect(status().isBadRequest());
        send(HttpMethod.POST, "/character-creations", Map.of("name", "X", "system", 0), 400);
        send(HttpMethod.POST, "/character-creations", Map.of("name", "X", "system", "DND_2024", "hitPoints", 999), 400);
        var sheet = create("THE_ONE_RING_2E");
        send(HttpMethod.PUT, path(sheet) + "/identity", Map.of("version", version(sheet), "name", " "), 422);
        send(HttpMethod.PUT, path(sheet) + "/attributes", Map.of("version", 0, "oneRingAttributeSet", 1.5), 400);
    }
}
