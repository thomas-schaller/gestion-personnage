package fr.gestionpersonnage.bootstrap;

import fr.gestionpersonnage.application.RegistreSystemes;
import fr.gestionpersonnage.domain.Systeme;
import fr.gestionpersonnage.domain.anneauunique2.FabriqueSysteme;
import fr.gestionpersonnage.domain.dnd52.FabriqueSystemeDD52e;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration(proxyBeanMethods = false)
public class ConfigurationPersonnages {
    @Bean Systeme systemeDD52() { return FabriqueSystemeDD52e.INSTANCE.getSysteme(); }

    @Bean Systeme systemeAnneauUniqueV2() { return FabriqueSysteme.INSTANCE.getSysteme(); }

    @Bean RegistreSystemes registreSystemes(List<Systeme> systemes) { return new RegistreSystemes(systemes); }
}
