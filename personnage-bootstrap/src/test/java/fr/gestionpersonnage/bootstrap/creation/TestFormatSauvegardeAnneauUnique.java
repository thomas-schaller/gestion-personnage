package fr.gestionpersonnage.bootstrap.creation;
import com.fasterxml.jackson.databind.*;
import fr.gestionpersonnage.adapter.out.persistence.anneauuniquev2.FormatSauvegardeAnneauUnique;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class TestFormatSauvegardeAnneauUnique {
    private final ObjectMapper json=new ObjectMapper();
    @Test void convertitLesLibellesSansChangerLesValeursAcquisesNiLesTextesDuJoueur() throws Exception {
        String ancien="""
                {"nom":"Merry","histoire":"Stout-hearted","origin":{"culture":"HOBBITS","calling":"WARDEN"},
                 "avantageCulturel":"Hobbit-sense","particularites":["Merry","Rustic","Enemy-lore: Spiders"],
                 "donnees":{"preparation":{"ennemiVocation":"Evil Men","objetsUtiles":["Bow"]}},
                 "combat":{"armes":[{"nom":"Bow","degats":7,"charge":1,"qualites":["KEEN"]}]},
                 "recompenses":["KEEN"],"vertus":["CONFIDENCE"]}
                """;
        var f=FormatSauvegardeAnneauUnique.lire(json,ancien,JsonNode.class);
        assertThat(f.at("/nom").asText()).isEqualTo("Merry"); assertThat(f.at("/histoire").asText()).isEqualTo("Stout-hearted");
        assertThat(f.at("/avantageCulturel").asText()).isEqualTo("Sens hobbit");
        assertThat(f.at("/particularites/0").asText()).isEqualTo("Joyeux");
        assertThat(f.at("/particularites/2").asText()).isEqualTo("Connaissance de l’Ennemi: Araignées");
        assertThat(f.at("/donnees/preparation/ennemiVocation").asText()).isEqualTo("Hommes mauvais");
        assertThat(f.at("/donnees/preparation/objetsUtiles/0").asText()).isEqualTo("Bow");
        assertThat(f.at("/combat/armes/0/nom").asText()).isEqualTo("Arc");
        assertThat(f.at("/combat/armes/0/degats").asInt()).isEqualTo(7);
        assertThat(f.at("/origin/calling").asText()).isEqualTo("WARDEN"); assertThat(f.at("/recompenses/0").asText()).isEqualTo("KEEN");
        var sauvegarde=FormatSauvegardeAnneauUnique.ecrire(json,f);
        assertThat(json.readTree(sauvegarde).get("versionLibelles").asInt()).isEqualTo(1);
        assertThat(FormatSauvegardeAnneauUnique.lire(json,sauvegarde,JsonNode.class)).isEqualTo(f);
    }
    @Test void refuseUneVersionInconnue() {
        assertThatThrownBy(()->FormatSauvegardeAnneauUnique.lire(json,"{\"versionLibelles\":2}",JsonNode.class)).isInstanceOf(IllegalStateException.class);
    }
}
