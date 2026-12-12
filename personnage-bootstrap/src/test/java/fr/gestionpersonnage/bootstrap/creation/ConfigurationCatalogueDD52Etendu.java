package fr.gestionpersonnage.bootstrap.creation;

import fr.gestionpersonnage.domain.dnd52.*;
import fr.gestionpersonnage.domain.dnd52.creation.CatalogueCreationDD52;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import java.util.*;

@TestConfiguration(proxyBeanMethods = false)
public class ConfigurationCatalogueDD52Etendu {
    @Bean @Primary CatalogueCreationDD52 catalogueEtendu() {
        var initial = CatalogueCreationDD52.srd();
        var classes = new ArrayList<>(initial.classes());
        classes.add(new ClassePersonnageDD52("TEST_CLASS", "Classe supplémentaire", 8));
        var especes = new ArrayList<>(initial.especes());
        especes.add(new EspeceDD52("TEST_SPECIES", "Espèce supplémentaire", 2));
        var historiques = new ArrayList<>(initial.historiques());
        historiques.add(new HistoriqueDD52("TEST_BACKGROUND", "Historique supplémentaire", HistoriqueDD52.SOLDAT.abilities()));
        return new CatalogueCreationDD52(classes, especes, historiques);
    }
}
