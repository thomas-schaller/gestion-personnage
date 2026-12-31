package fr.gestionpersonnage.application.configurable;

import fr.gestionpersonnage.application.creation.ConflitVersion;
import fr.gestionpersonnage.application.creation.CreationPersonnageIntrouvable;
import fr.gestionpersonnage.application.creation.DepotCreationsPersonnages;
import fr.gestionpersonnage.domain.configurable.CreationPersonnageConfigurable;
import fr.gestionpersonnage.domain.configurable.FichePersonnageConfigurable;
import fr.gestionpersonnage.domain.creation.StatutCreationPersonnage;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import java.util.List;
import java.util.Optional;
import fr.gestionpersonnage.domain.configurable.SystemeConfigurable;
import java.util.function.Consumer;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Cas d'utilisation génériques ; aucune fabrique ni service spécifique au jeu configuré. */
public final class ServiceCreationsConfigurables {
    private final DepotConfigurations configurations;
    private final DepotCreationsPersonnages creations;
    private final Clock clock;

    public ServiceCreationsConfigurables(DepotConfigurations configurations, DepotCreationsPersonnages creations, Clock clock) {
        this.configurations = configurations;
        this.creations = creations;
        this.clock = clock;
    }

    public List<SystemeConfigurable.VersionPubliee> publicationsDisponibles() {
        return configurations.systemes().stream().map(DepotConfigurations.SystemeVersionne::systeme)
                .filter(s -> !s.estArchive() && !s.versions().isEmpty())
                .map(s -> s.versions().getLast()).toList();
    }

    public Optional<SystemeConfigurable> systeme(String identifiant) {
        return identifiant == null ? Optional.empty()
                : configurations.systeme(identifiant).map(DepotConfigurations.SystemeVersionne::systeme);
    }

    public CreationPersonnageConfigurable creer(String systemeId, String nom) {
        // La sélection de la dernière publication et l'insertion sont sérialisées
        // avec l'administration (publication/archivage).
        return configurations.dansTransaction(() -> {
            var systeme = configurations.systeme(systemeId)
                    .orElseThrow(() -> new ConfigurationIntrouvable(systemeId)).systeme();
            require(!systeme.estArchive() && !systeme.versions().isEmpty(), "Système configurable non disponible.");
            var creation = CreationPersonnageConfigurable.demarrer(UUID.randomUUID(), nom,
                    systeme.versions().getLast(), maintenant());
            creations.insert(creation);
            return creation;
        });
    }

    public CreationPersonnageConfigurable consulter(UUID id) {
        var creation = creations.findById(id).orElseThrow(() -> new CreationPersonnageIntrouvable(id));
        require(creation instanceof CreationPersonnageConfigurable, "Cette création n'est pas configurable.");
        return (CreationPersonnageConfigurable) creation;
    }

    public CreationPersonnageConfigurable renommer(UUID id, long version, String nom) {
        return modifier(id, version, c -> c.rename(nom, maintenant()));
    }

    public CreationPersonnageConfigurable enregistrerTirage(UUID id, long version,
                                                            CreationPersonnageConfigurable.ChoixTirage choix) {
        return modifier(id, version, c -> c.appliquerChoix(choix, maintenant()));
    }

    public FichePersonnageConfigurable finaliser(UUID id, long version) {
        return modifier(id, version, c -> c.cloturer(maintenant())).finaliser();
    }

    public FichePersonnageConfigurable fiche(UUID id) {
        var creation = consulter(id);
        require(creation.status() == StatutCreationPersonnage.FINALIZED, "La création n'est pas finalisée.");
        return creation.finaliser();
    }

    private CreationPersonnageConfigurable modifier(UUID id, long version, Consumer<CreationPersonnageConfigurable> operation) {
        require(version >= 0, "Version technique invalide.");
        var creation = consulter(id);
        if (creation.version() != version || creation.status() == StatutCreationPersonnage.FINALIZED) {
            throw new ConflitVersion();
        }
        operation.accept(creation);
        if (!creations.update(creation, version)) throw new ConflitVersion();
        return creation;
    }

    private Instant maintenant() { return clock.instant().truncatedTo(ChronoUnit.MICROS); }
}
