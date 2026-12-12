package fr.gestionpersonnage.bootstrap.creation;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.gestionpersonnage.adapter.out.persistence.dd52.FormatSauvegardeDD52;
import fr.gestionpersonnage.adapter.in.rest.dd52.creation.CaracteristiquesDonjonsEtDragonsDto;
import fr.gestionpersonnage.domain.dnd52.CaracteristiqueDD52;
import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.assertj.core.api.Assertions.*;

class TestFormatSauvegardeDD52 {
    private final ObjectMapper json = new ObjectMapper();

    @Test void convertitLesAnciennesClesEtLesChoixSansModifierLesTextesDuJoueur() throws Exception {
        var ancien = """
                {"origin":{"characterClass":"FIGHTER","species":"HUMAN","background":"SOLDIER"},
                 "abilities":{"scores":{"STRENGTH":15,"DEXTERITY":14,"WISDOM":12,"CHARISMA":8}},
                 "donnees":{"historique":{"identifiant":"CRIMINAL","nom":"Criminel"},
                  "equipementHistorique":{"identifiant":"A","objets":["Spear","Gaming Set (choice)","Arrow (20)"]},
                  "preparation":{"armurePortee":"CHAIN_MAIL","dons":[{"identifiant":"MAGIC_INITIATE_CLERIC","caracteristiqueMagie":"WISDOM"}],
                   "capacites":{"outilsClasse":["THIEVES_TOOLS"],"bottesArmes":["LANCE","SPEAR","LONGSWORD"]},
                   "identite":{"passe":"SOLDIER","present":"MAGIC_INITIATE_CLERIC","nom":"Lance","personnalite":"ALERT"}}},
                 "mecanique":{"reserves":{"MAGIC_INITIATE_0":{"maximum":1}},"bottesArmes":{"LONGSWORD":"SAP"}},
                 "equipement":["Chain Mail","Arcane Focus (Quarterstaff)","THIEVES_TOOLS"]}
                """;
        JsonNode resultat = FormatSauvegardeDD52.lire(json, ancien, JsonNode.class);
        assertThat(resultat.at("/origin/background").asText()).isEqualTo("SOLDAT");
        assertThat(resultat.at("/origin/characterClass").asText()).isEqualTo("FIGHTER");
        assertThat(resultat.at("/abilities/scores/FORCE").asInt()).isEqualTo(15);
        assertThat(resultat.at("/abilities/scores/CHARISME").asInt()).isEqualTo(8);
        assertThat(resultat.at("/donnees/historique/identifiant").asText()).isEqualTo("CRIMINEL");
        assertThat(resultat.at("/donnees/preparation/dons/0/identifiant").asText()).isEqualTo("INITIE_A_LA_MAGIE_CLERC");
        assertThat(resultat.at("/donnees/preparation/dons/0/caracteristiqueMagie").asText()).isEqualTo("SAGESSE");
        assertThat(resultat.at("/donnees/preparation/armurePortee").asText()).isEqualTo("COTTE_DE_MAILLES");
        assertThat(resultat.at("/donnees/preparation/capacites/bottesArmes/0").asText()).isEqualTo("LANCE_D_ARCON");
        assertThat(resultat.at("/donnees/preparation/capacites/bottesArmes/1").asText()).isEqualTo("LANCE");
        assertThat(resultat.at("/donnees/preparation/capacites/outilsClasse/0").asText()).isEqualTo("OUTILS_DE_VOLEUR");
        assertThat(resultat.at("/donnees/preparation/identite")).isEqualTo(json.readTree(ancien).at("/donnees/preparation/identite"));
        assertThat(resultat.at("/donnees/equipementHistorique/objets/1").asText()).isEqualTo("Jeu (au choix)");
        assertThat(resultat.at("/equipement/0").asText()).isEqualTo("Cotte de mailles");
        assertThat(resultat.at("/equipement/1").asText()).isEqualTo("Focaliseur arcanique (Bâton)");
        assertThat(resultat.at("/equipement/2").asText()).isEqualTo("OUTILS_DE_VOLEUR");
        assertThat(resultat.at("/mecanique/reserves/INITIE_A_LA_MAGIE_0/maximum").asInt()).isEqualTo(1);
        assertThat(resultat.at("/mecanique/bottesArmes/EPEE_LONGUE").asText()).isEqualTo("SAPE");
        String sauvegarde = FormatSauvegardeDD52.ecrire(json, resultat);
        assertThat(json.readTree(sauvegarde).get("versionIdentifiants").asInt()).isEqualTo(6);
        assertThat(FormatSauvegardeDD52.lire(json, sauvegarde, JsonNode.class)).isEqualTo(resultat);
    }

    @Test void relitLesScoresAnglaisEtEcritDesClesFrancaises() throws Exception {
        var valeurs = FormatSauvegardeDD52.lire(json,
                "{\"scores\":{\"STRENGTH\":15,\"DEXTERITY\":14,\"WISDOM\":12,\"CHARISMA\":8},\"bonuses\":{}}",
                CaracteristiquesDonjonsEtDragonsDto.class);
        assertThat(valeurs.scores()).containsEntry(CaracteristiqueDD52.FORCE, 15);
        JsonNode ecrit = json.readTree(FormatSauvegardeDD52.ecrire(json, valeurs));
        assertThat(ecrit.at("/scores/DEXTERITE").asInt()).isEqualTo(14);
        assertThat(ecrit.at("/scores/STRENGTH").isMissingNode()).isTrue();
        assertThat(json.writeValueAsString(Map.of(CaracteristiqueDD52.CHARISME, 8))).isEqualTo("{\"CHARISME\":8}");
    }

    @Test void conserveLesIdentifiantsDesExtensionsHorsDesCategoriesRenommees() throws Exception {
        var ancien = """
                {"origin":{"characterClass":"SOLDIER","species":"CLUB","background":"LANCE"},
                 "donnees":{"classe":{"identifiant":"CLUB"},"espece":{"identifiant":"ALERT"},
                            "historique":{"identifiant":"LANCE"}}}
                """;
        assertThat(FormatSauvegardeDD52.lire(json, ancien, JsonNode.class)).isEqualTo(json.readTree(ancien));
    }

    @Test void convertitLesMaitrisesDeLaVersionDeuxSansRetoucherLesAutresIdentifiants() throws Exception {
        var ancien = """
                {"versionIdentifiants":2,
                 "maitrises":["ATHLETICS","SLEIGHT_OF_HAND","SIMPLE","OUTILS_DE_VOLEUR"],
                 "bonusCompetences":{"STEALTH":5,"INSIGHT":2},
                 "donnees":{"classe":{"identifiant":"ATHLETICS","configuration":{
                   "competencesProposees":["ARCANA","ANIMAL_HANDLING"],"formationsArmures":["LIGHT","MEDIUM","HEAVY","SHIELD"],
                   "maitrisesArmes":["MARTIAL_LIGHT","MARTIAL_FINESSE_OR_LIGHT"]}},
                   "preparation":{"capacites":{"expertises":["HISTORY"],"competencesEspece":["SURVIVAL"],"bottesArmes":["LANCE"]},
                   "dons":[{"maitrises":["DECEPTION","MEDICINE"]}],"identite":{"nom":"STEALTH","passe":"ATHLETICS","taille":"MEDIUM"}}},
                 "mecanique":{"bottesArmes":{"LANCE":"SLOW"},"attaques":[{"arme":"LANCE","botte":"TOPPLE","profil":{"proprietes":["LIGHT","HEAVY"]}}],
                   "effets":[{"identifiant":"SAP","effet":"SLOW"}],"magie":[{"toursDeMagie":["LIGHT"],"prepares":["SHIELD"]}]}}
                """;
        JsonNode resultat = FormatSauvegardeDD52.lire(json, ancien, JsonNode.class);
        assertThat(resultat.at("/maitrises")).isEqualTo(json.readTree("[\"ATHLETISME\",\"ESCAMOTAGE\",\"ARMES_COURANTES\",\"OUTILS_DE_VOLEUR\"]"));
        assertThat(resultat.at("/bonusCompetences/DISCRETION").asInt()).isEqualTo(5);
        assertThat(resultat.at("/bonusCompetences/INTUITION").asInt()).isEqualTo(2);
        assertThat(resultat.at("/donnees/classe/identifiant").asText()).isEqualTo("ATHLETICS");
        assertThat(resultat.at("/donnees/classe/configuration/competencesProposees")).isEqualTo(json.readTree("[\"ARCANES\",\"DRESSAGE\"]"));
        assertThat(resultat.at("/donnees/classe/configuration/formationsArmures")).isEqualTo(json.readTree("[\"ARMURES_LEGERES\",\"ARMURES_INTERMEDIAIRES\",\"ARMURES_LOURDES\",\"BOUCLIERS\"]"));
        assertThat(resultat.at("/donnees/classe/configuration/maitrisesArmes")).isEqualTo(json.readTree("[\"ARMES_DE_GUERRE_LEGERES\",\"ARMES_DE_GUERRE_FINESSE_OU_LEGERES\"]"));
        assertThat(resultat.at("/donnees/preparation/capacites/expertises/0").asText()).isEqualTo("HISTOIRE");
        assertThat(resultat.at("/donnees/preparation/capacites/competencesEspece/0").asText()).isEqualTo("SURVIE");
        assertThat(resultat.at("/donnees/preparation/dons/0/maitrises")).isEqualTo(json.readTree("[\"TROMPERIE\",\"MEDECINE\"]"));
        assertThat(resultat.at("/donnees/preparation/capacites/bottesArmes/0").asText()).isEqualTo("LANCE");
        assertThat(resultat.at("/mecanique/bottesArmes/LANCE").asText()).isEqualTo("RALENTISSEMENT");
        assertThat(resultat.at("/mecanique/attaques/0/botte").asText()).isEqualTo("RENVERSEMENT");
        assertThat(resultat.at("/mecanique/effets/0/identifiant").asText()).isEqualTo("SAPE");
        assertThat(resultat.at("/mecanique/effets/0/effet").asText()).isEqualTo("SLOW");
        assertThat(resultat.at("/mecanique/magie/0/toursDeMagie/0").asText()).isEqualTo("LUMIERE");
        assertThat(resultat.at("/mecanique/magie/0/prepares/0").asText()).isEqualTo("BOUCLIER");
        assertThat(resultat.at("/mecanique/attaques/0/profil/proprietes")).isEqualTo(json.readTree("[\"LEGERE\",\"LOURDE\"]"));
        assertThat(resultat.at("/donnees/preparation/identite/taille").asText()).isEqualTo("MOYENNE");
        assertThat(resultat.at("/donnees/preparation/identite/passe").asText()).isEqualTo("ATHLETICS");
        assertThat(FormatSauvegardeDD52.lire(json, FormatSauvegardeDD52.ecrire(json, resultat), JsonNode.class)).isEqualTo(resultat);
    }

    @Test void convertitLesSortsDeToutesLesAnciennesVersionsEtConserveLesTextesEtProprietes() throws Exception {
        String contenu = """
                {"sorts":["MAGE_ARMOR","FIND_FAMILIAR"],
                 "donnees":{"preparation":{"sorts":{"toursDeMagie":["LIGHT"],"grimoire":["ALARM"]},
                    "dons":[{"toursDeMagie":["GUIDANCE"],"sortNiveau1":"BLESS"}],"identite":{"passe":"LIGHT"}}},
                 "mecanique":{"reserves":{"HUNTERS_MARK":{"maximum":2}},
                    "magie":[{"identifiant":"WIZARD","prepares":["HUNTERS_MARK"],"reserveGratuite":"HUNTERS_MARK"}],
                    "effets":[{"ressource":"HUNTERS_MARK"}],"attaques":[{"profil":{"proprietes":["LIGHT"]}}]}}
                """;
        for (Integer version : java.util.Arrays.asList(null, 2, 3)) {
            var original = (com.fasterxml.jackson.databind.node.ObjectNode) json.readTree(contenu);
            if (version != null) original.put("versionIdentifiants", version);
            var converti = FormatSauvegardeDD52.lire(json, json.writeValueAsString(original), JsonNode.class);
            assertThat(converti.at("/sorts/0").asText()).isEqualTo("ARMURE_DU_MAGE");
            assertThat(converti.at("/sorts/1").asText()).isEqualTo("APPEL_DE_FAMILIER");
            assertThat(converti.at("/donnees/preparation/sorts/toursDeMagie/0").asText()).isEqualTo("LUMIERE");
            assertThat(converti.at("/donnees/preparation/sorts/grimoire/0").asText()).isEqualTo("ALARME");
            assertThat(converti.at("/donnees/preparation/dons/0/toursDeMagie/0").asText()).isEqualTo("ASSISTANCE");
            assertThat(converti.at("/donnees/preparation/dons/0/sortNiveau1").asText()).isEqualTo("BENEDICTION");
            assertThat(converti.at("/donnees/preparation/identite/passe").asText()).isEqualTo("LIGHT");
            assertThat(converti.at("/mecanique/magie/0/identifiant").asText()).isEqualTo("WIZARD");
            assertThat(converti.at("/mecanique/magie/0/prepares/0").asText()).isEqualTo("MARQUE_DU_CHASSEUR");
            assertThat(converti.at("/mecanique/magie/0/reserveGratuite").asText()).isEqualTo("MARQUE_DU_CHASSEUR");
            assertThat(converti.at("/mecanique/reserves/MARQUE_DU_CHASSEUR/maximum").asInt()).isEqualTo(2);
            assertThat(converti.at("/mecanique/effets/0/ressource").asText()).isEqualTo("MARQUE_DU_CHASSEUR");
            assertThat(converti.at("/mecanique/attaques/0/profil/proprietes/0").asText()).isEqualTo("LEGERE");
            assertThat(FormatSauvegardeDD52.lire(json, FormatSauvegardeDD52.ecrire(json, converti), JsonNode.class)).isEqualTo(converti);
        }
    }

    @Test void refuseUneVersionInconnue() {
        assertThatThrownBy(() -> FormatSauvegardeDD52.lire(json, "{\"versionIdentifiants\":7}", JsonNode.class))
                .isInstanceOf(IllegalStateException.class);
    }
    @Test void migreLesLanguesAlignementsOrdresEtStylesSansChangerLesEspecesEtRecits() throws Exception {
        var resultat = FormatSauvegardeDD52.lire(json, """
                {"versionIdentifiants":4,"origin":{"species":"ORC"},
                 "langues":["COMMON","ELVISH","ORC","DRUIDIC"],"alignement":"NEUTRAL_GOOD",
                 "donnees":{"preparation":{"capacites":{"ordre":"WARDEN","styleCombat":"TWO_WEAPON_FIGHTING","langueRoublard":"DEEP_SPEECH"},
                  "identite":{"passe":"WARDEN","personnalite":"NEUTRAL"}}},
                 "aptitudesClasse":["THIEVES_CANT","ARCHERY"],"effets":[{"identifiant":"PROTECTOR"}]}
                """, JsonNode.class);
        assertThat(resultat.at("/origin/species").asText()).isEqualTo("ORC");
        assertThat(resultat.at("/langues/0").asText()).isEqualTo("COMMUN");
        assertThat(resultat.at("/langues/3").asText()).isEqualTo("DRUIDIQUE");
        assertThat(resultat.at("/alignement").asText()).isEqualTo("NEUTRE_BON");
        assertThat(resultat.at("/donnees/preparation/capacites/ordre").asText()).isEqualTo("GARDIEN");
        assertThat(resultat.at("/donnees/preparation/capacites/styleCombat").asText()).isEqualTo("COMBAT_A_DEUX_ARMES");
        assertThat(resultat.at("/donnees/preparation/capacites/langueRoublard").asText()).isEqualTo("PROFOND");
        assertThat(resultat.at("/donnees/preparation/identite/passe").asText()).isEqualTo("WARDEN");
        assertThat(resultat.at("/aptitudesClasse/0").asText()).isEqualTo("ARGOT_DES_VOLEURS");
        assertThat(resultat.at("/effets/0/identifiant").asText()).isEqualTo("PROTECTEUR");
    }

    @Test void migreToutLeVocabulaireDesAnciennesFichesEnPreservantLeRoleDeChaqueChamp() throws Exception {
        String contenu = """
                {"aptitudesClasse":["SPELLCASTING","SECOND_WIND"],
                 "donnees":{"classe":{"identifiant":"SECOND_WIND","nom":"SPELLCASTING","configuration":{"aptitudesNiveau1":["FIGHTING_STYLE"],"profilCapacites":{"invocations":["PACT_OF_TOME"]}}},
                    "espece":{"identifiant":"ELF","configuration":{"traits":["VERSATILE","DARKVISION"],"typeCreature":"HUMANOID","taillesProposees":["MEDIUM","SMALL"],
                      "avantagesSauvegarde":["CHARMED"],"heritages":{"HIGH_ELF":{"identifiant":"HIGH_ELF","nom":"Haut-elfe","traits":["HIGH_ELF_CANTRIP"],"resistances":["FIRE"]}}}},
                    "preparation":{"capacites":{"invocation":"PACT_OF_TOME"},"heritage":{"heritage":"HIGH_ELF"},"identite":{"taille":"MEDIUM","passe":"SECOND_WIND","personnalite":"LIGHT"}}},
                 "mecanique":{"resistances":["FIRE","NECROTIC"],"reserves":{"SPELL_SLOTS":{"maximum":2},"SECOND_WIND":{"maximum":2}},
                    "heritage":{"identifiant":"HIGH_ELF","typeDegats":"FIRE"},"magie":[{"identifiant":"SPECIES_ELF","reserveGratuite":"SPECIES_MAGIC"},{"identifiant":"ARMOR_OF_SHADOWS"}],
                    "effets":[{"identifiant":"SECOND_WIND","action":"ATTACK / BONUS_ACTION","ressource":"SECOND_WIND","effet":"SECOND_WIND"}],
                    "attaques":[{"profil":{"typeDegats":"PIERCING","proprietes":["LIGHT","VERSATILE"]}}]}}
                """;
        for (Integer version : java.util.Arrays.asList(null,2,3,4,5)) {
            var ancien = (com.fasterxml.jackson.databind.node.ObjectNode) json.readTree(contenu);
            if (version!=null) ancien.put("versionIdentifiants",version);
            var f = FormatSauvegardeDD52.lire(json,json.writeValueAsString(ancien),JsonNode.class);
            assertThat(f.at("/donnees/classe/identifiant").asText()).isEqualTo("SECOND_WIND");
            assertThat(f.at("/donnees/classe/nom").asText()).isEqualTo("SPELLCASTING");
            assertThat(f.at("/donnees/classe/configuration/aptitudesNiveau1/0").asText()).isEqualTo("STYLE_DE_COMBAT");
            assertThat(f.at("/donnees/preparation/capacites/invocation").asText()).isEqualTo("PACTE_DU_GRIMOIRE");
            assertThat(f.at("/donnees/preparation/identite/taille").asText()).isEqualTo("MOYENNE");
            assertThat(f.at("/donnees/preparation/identite/passe").asText()).isEqualTo("SECOND_WIND");
            assertThat(f.at("/donnees/preparation/identite/personnalite").asText()).isEqualTo("LIGHT");
            assertThat(f.at("/donnees/espece/configuration/traits/0").asText()).isEqualTo("POLYVALENT");
            assertThat(f.at("/donnees/espece/configuration/heritages/HAUT_ELFE/identifiant").asText()).isEqualTo("HAUT_ELFE");
            assertThat(f.at("/donnees/espece/configuration/heritages/HAUT_ELFE/traits/0").asText()).isEqualTo("SORT_MINEUR_DE_HAUT_ELFE");
            assertThat(f.at("/donnees/espece/configuration/heritages/HAUT_ELFE/resistances/0").asText()).isEqualTo("FEU");
            assertThat(f.at("/donnees/preparation/heritage/heritage").asText()).isEqualTo("HAUT_ELFE");
            assertThat(f.at("/mecanique/heritage/identifiant").asText()).isEqualTo("HAUT_ELFE");
            assertThat(f.at("/mecanique/reserves/SECOND_SOUFFLE/maximum").asInt()).isEqualTo(2);
            assertThat(f.at("/mecanique/reserves/EMPLACEMENTS_DE_SORTS/maximum").asInt()).isEqualTo(2);
            assertThat(f.at("/mecanique/magie/0/identifiant").asText()).isEqualTo("MAGIE_ESPECE_ELF");
            assertThat(f.at("/mecanique/magie/0/reserveGratuite").asText()).isEqualTo("MAGIE_ESPECE");
            assertThat(f.at("/mecanique/magie/1/identifiant").asText()).isEqualTo("ARMURE_D_OMBRES");
            assertThat(f.at("/mecanique/effets/0/identifiant").asText()).isEqualTo("SECOND_SOUFFLE");
            assertThat(f.at("/mecanique/effets/0/action").asText()).isEqualTo("ATTAQUE / ACTION_BONUS");
            assertThat(f.at("/mecanique/effets/0/effet").asText()).isEqualTo("SECOND_WIND");
            assertThat(f.at("/mecanique/attaques/0/profil/typeDegats").asText()).isEqualTo("PERFORANTS");
            assertThat(f.at("/mecanique/attaques/0/profil/proprietes")).isEqualTo(json.readTree("[\"LEGERE\",\"POLYVALENTE\"]"));
            assertThat(FormatSauvegardeDD52.lire(json,FormatSauvegardeDD52.ecrire(json,f),JsonNode.class)).isEqualTo(f);
        }
    }

}
