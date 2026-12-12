package fr.gestionpersonnage.domain;

import fr.gestionpersonnage.domain.anneauunique2.Attributs;
import fr.gestionpersonnage.domain.anneauunique2.SeuilsReussite;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TestAttributsAnneauUnique {
    @Test
    void lesSeuilsSontCalculesDepuisLesAttributs() {
        var attributs = new Attributs(3, 6, 5);
        assertEquals(17, SeuilsReussite.depuis(attributs).corps());
        assertEquals(14, SeuilsReussite.depuis(attributs).coeur());
        assertEquals(15, SeuilsReussite.depuis(attributs).esprit());
        assertEquals(new SeuilsReussite(17, 14, 15), SeuilsReussite.depuis(attributs));
    }

    @Test
    void lesSeuilsNeSontPasLimitesCommeLesAttributs() {
        assertEquals(new SeuilsReussite(20, 20, 20), SeuilsReussite.depuis(new Attributs(0, 0, 0)));
        assertEquals(new SeuilsReussite(10, 10, 10), SeuilsReussite.depuis(new Attributs(10, 10, 10)));
    }
}
