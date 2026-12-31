package fr.gestionpersonnage.bootstrap.creation;

import fr.gestionpersonnage.application.RegistreSystemes;
import fr.gestionpersonnage.application.configurable.DepotConfigurations;
import fr.gestionpersonnage.application.configurable.ServiceCreationsConfigurables;
import fr.gestionpersonnage.application.anneauuniquev2.creation.FournisseurGuideCreationAnneauUniqueV2;
import fr.gestionpersonnage.application.creation.DepotCreationsPersonnages;
import fr.gestionpersonnage.application.creation.FournisseurGuideCreation;
import fr.gestionpersonnage.application.creation.GestionCreationsPersonnages;
import fr.gestionpersonnage.application.creation.RegistreFabriquesCreations;
import fr.gestionpersonnage.application.creation.RegistreGuidesCreation;
import fr.gestionpersonnage.application.creation.ServiceCreationsPersonnages;
import fr.gestionpersonnage.application.dd52.creation.FournisseurGuideCreationDD52;
import fr.gestionpersonnage.domain.anneauunique2.creation.CatalogueCulturesCreation;
import fr.gestionpersonnage.domain.creation.FabriqueCreationPersonnage;
import fr.gestionpersonnage.domain.dnd52.creation.FabriqueCreationPersonnageDD52;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import fr.gestionpersonnage.application.anneauuniquev2.ServiceFichesAnneauUnique;
import fr.gestionpersonnage.application.anneauuniquev2.DepotFichesCreeesAnneauUnique;
import java.util.List;

@Configuration(proxyBeanMethods = false)
public class ConfigurationCreationsPersonnages {
    @Bean CatalogueCulturesCreation culturesAnneauUnique() {
        return CatalogueCulturesCreation.livreDeBase();
    }

    @Bean fr.gestionpersonnage.domain.dnd52.creation.CatalogueCreationDD52 catalogueDD52() { return fr.gestionpersonnage.domain.dnd52.creation.CatalogueCreationDD52.manuelJoueur(); }

    @Bean Clock clock() { return Clock.systemUTC(); }

    @Bean FabriqueCreationPersonnageDD52 fabriqueDD52() { return new FabriqueCreationPersonnageDD52(); }

    @Bean fr.gestionpersonnage.domain.anneauunique2.creation.FabriqueCreationPersonnageAnneauUnique2 fabriqueAnneauUniqueV2() {
        return new fr.gestionpersonnage.domain.anneauunique2.creation.FabriqueCreationPersonnageAnneauUnique2();
    }

    @Bean FournisseurGuideCreationDD52 guideDD52(fr.gestionpersonnage.domain.dnd52.creation.CatalogueCreationDD52 catalogue) { return new FournisseurGuideCreationDD52(catalogue); }

    @Bean FournisseurGuideCreationAnneauUniqueV2 guideAnneauUniqueV2(CatalogueCulturesCreation cultures) {
        return new FournisseurGuideCreationAnneauUniqueV2(cultures);
    }

    @Bean RegistreGuidesCreation registreGuides(List<FournisseurGuideCreation> guides, RegistreSystemes systemes) {
        return new RegistreGuidesCreation(guides, systemes);
    }

    @Bean RegistreFabriquesCreations registreFabriques(List<FabriqueCreationPersonnage> fabriques, RegistreSystemes systemes) {
        return new RegistreFabriquesCreations(fabriques, systemes);
    }

    @Bean GestionCreationsPersonnages creations(DepotCreationsPersonnages repository, Clock clock, RegistreFabriquesCreations fabriques) {
        return new ServiceCreationsPersonnages(repository, clock, fabriques);
    }
    @Bean ServiceCreationsConfigurables creationsConfigurables(DepotConfigurations configurations,
                                                                  DepotCreationsPersonnages creations, Clock clock) {
        return new ServiceCreationsConfigurables(configurations, creations, clock);
    }

    @Bean ServiceFichesAnneauUnique fichesAnneauUnique(GestionCreationsPersonnages creations, DepotFichesCreeesAnneauUnique fiches, Clock clock) {
        return new ServiceFichesAnneauUnique(creations, fiches, clock);
    }
    @Bean fr.gestionpersonnage.application.dd52.ServiceFichesDD52 fichesDD52(GestionCreationsPersonnages creations, fr.gestionpersonnage.application.dd52.DepotFichesCreeesDD52 fiches, Clock clock) {
        return new fr.gestionpersonnage.application.dd52.ServiceFichesDD52(creations, fiches, clock);
    }
    @Bean fr.gestionpersonnage.application.test.ServiceTestsPersonnages testsPersonnages(GestionCreationsPersonnages creations,
            fr.gestionpersonnage.application.dd52.ServiceFichesDD52 dnd, ServiceFichesAnneauUnique anneau) {
        return new fr.gestionpersonnage.application.test.ServiceTestsPersonnages(creations, dnd, anneau);
    }
}
