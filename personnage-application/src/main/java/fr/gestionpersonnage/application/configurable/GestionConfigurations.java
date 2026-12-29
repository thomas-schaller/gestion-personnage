package fr.gestionpersonnage.application.configurable;

import fr.gestionpersonnage.application.RegistreSystemes;
import fr.gestionpersonnage.domain.configurable.ConfigurationSysteme;
import fr.gestionpersonnage.domain.configurable.RegleConfigurable;
import fr.gestionpersonnage.domain.configurable.SystemeConfigurable;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

public final class GestionConfigurations {
    private final DepotConfigurations depot;
    private final RegistreSystemes historiques;

    public GestionConfigurations(DepotConfigurations depot, RegistreSystemes historiques) {
        this.depot = depot;
        this.historiques = historiques;
    }

    public List<DepotConfigurations.RegleVersionnee> regles() { return depot.regles(); }
    public DepotConfigurations.RegleVersionnee regle(String identifiant) {
        return regles().stream().filter(r -> r.regle().identifiant().equals(identifiant)).findFirst()
                .orElseThrow(() -> new ConfigurationIntrouvable(identifiant));
    }

    /** Références de travail uniquement, jamais les instantanés publiés. */
    public List<String> referencesRegle(String identifiant) {
        regle(identifiant);
        return systemes().stream().filter(s -> champs(s.systeme().travail())
                        .anyMatch(c -> identifiant.equals(c.regleCreation()) || identifiant.equals(c.regleTest())))
                .map(s -> s.systeme().travail().systeme().identifiant()).toList();
    }

    public List<DepotConfigurations.SystemeVersionne> systemes() { return depot.systemes(); }
    public DepotConfigurations.SystemeVersionne systeme(String identifiant) {
        return depot.systeme(identifiant).orElseThrow(() -> new ConfigurationIntrouvable(identifiant));
    }

    public void creerRegle(RegleConfigurable regle) {
        depot.dansTransaction(() -> {
            require(!depot.identifiantRegleUtilise(regle.identifiant()),
                    "Identifiant de règle déjà utilisé.");
            depot.insererRegle(regle);
            return null;
        });
    }

    public void modifierRegle(RegleConfigurable regle, long versionAttendue) {
        depot.dansTransaction(() -> {
            verifier(regle(regle.identifiant()).versionTechnique() == versionAttendue, regle.identifiant());
            verifier(depot.modifierRegle(regle, versionAttendue), regle.identifiant());
            return null;
        });
    }

    public void supprimerRegle(String id, long versionAttendue) {
        depot.dansTransaction(() -> {
            verifier(regle(id).versionTechnique() == versionAttendue, id);
            require(!depot.regleReferencee(id),
                    "La règle est encore référencée par une configuration de travail.");
            verifier(depot.supprimerRegle(id, versionAttendue), id);
            return null;
        });
    }

    public DepotConfigurations.SystemeVersionne creerSysteme(ConfigurationSysteme configuration) {
        return depot.dansTransaction(() -> {
            var id = configuration.systeme().identifiant();
            require(historiques.tous().stream().noneMatch(s -> id.equals(s.identifiant()))
                    && depot.systeme(id).isEmpty(), "Identifiant de système déjà utilisé.");
            verifierAssociations(configuration);
            var systeme = new SystemeConfigurable(configuration);
            depot.insererSysteme(systeme);
            return new DepotConfigurations.SystemeVersionne(systeme, 0);
        });
    }

    public DepotConfigurations.SystemeVersionne modifierSysteme(ConfigurationSysteme configuration, long versionAttendue) {
        return modifier(configuration.systeme().identifiant(), versionAttendue, systeme -> {
            verifierAssociations(configuration);
            systeme.modifier(configuration);
        });
    }

    public DepotConfigurations.SystemeVersionne archiver(String id, long versionAttendue) {
        return modifier(id, versionAttendue, SystemeConfigurable::archiver);
    }

    public SystemeConfigurable.VersionPubliee publier(String id, long versionAttendue) {
        return depot.dansTransaction(() -> {
            var systeme = chargerPourModification(id, versionAttendue);
            var publication = systeme.publier(catalogue());
            verifier(depot.modifierSysteme(systeme, versionAttendue, Optional.of(publication)), id);
            return publication;
        });
    }

    private DepotConfigurations.SystemeVersionne modifier(String id, long versionAttendue, Consumer<SystemeConfigurable> operation) {
        return depot.dansTransaction(() -> {
            var systeme = chargerPourModification(id, versionAttendue);
            operation.accept(systeme);
            verifier(depot.modifierSysteme(systeme, versionAttendue, Optional.empty()), id);
            return new DepotConfigurations.SystemeVersionne(systeme, versionAttendue + 1);
        });
    }

    private SystemeConfigurable chargerPourModification(String id, long versionAttendue) {
        var courant = systeme(id);
        verifier(courant.versionTechnique() == versionAttendue, id);
        return courant.systeme();
    }

    private Map<String, RegleConfigurable> catalogue() {
        return regles().stream().map(DepotConfigurations.RegleVersionnee::regle)
                .collect(Collectors.toMap(RegleConfigurable::identifiant, r -> r));
    }

    private void verifierAssociations(ConfigurationSysteme configuration) {
        var catalogue = catalogue();
        champs(configuration).forEach(champ -> {
            require(champ.regleCreation() == null || catalogue.containsKey(champ.regleCreation()),
                    "Règle de création inconnue : " + champ.regleCreation());
            require(champ.regleTest() == null || catalogue.containsKey(champ.regleTest()),
                    "Règle de test inconnue : " + champ.regleTest());
        });
    }

    private static Stream<ConfigurationSysteme.Champ> champs(ConfigurationSysteme configuration) {
        return Stream.concat(configuration.caracteristiques().stream(), configuration.competences().stream());
    }

    private static void verifier(boolean condition, String id) {
        if (!condition) throw new ConflitConfiguration(id);
    }
}
