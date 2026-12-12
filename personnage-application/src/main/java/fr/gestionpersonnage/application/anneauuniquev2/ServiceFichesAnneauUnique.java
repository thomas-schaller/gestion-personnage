package fr.gestionpersonnage.application.anneauuniquev2;

import fr.gestionpersonnage.application.creation.*;
import fr.gestionpersonnage.domain.anneauunique2.creation.CreationPersonnageAnneauUnique2;
import fr.gestionpersonnage.domain.creation.StatutCreationPersonnage;
import java.time.Clock;
import java.util.*;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

public final class ServiceFichesAnneauUnique {
    private final GestionCreationsPersonnages creations;
    private final DepotFichesCreeesAnneauUnique fiches;
    private final Clock clock;
    public ServiceFichesAnneauUnique(GestionCreationsPersonnages creations, DepotFichesCreeesAnneauUnique fiches, Clock clock) {
        this.creations = creations; this.fiches = fiches; this.clock = clock;
    }
    public FicheCreeeAnneauUnique finaliser(UUID id, long version) {
        require(version >= 0, "La version doit être positive ou nulle.");
        var creation = creations.get(id);
        if (creation.version() != version || creation.status() == StatutCreationPersonnage.FINALIZED) throw new ConflitVersion();
        require(creation instanceof CreationPersonnageAnneauUnique2, "Cette création n'est pas une création Anneau Unique.");
        var fiche = FicheCreeeAnneauUnique.depuis(id, ((CreationPersonnageAnneauUnique2) creation).finaliser());
        fiches.finaliser(fiche, version, clock.instant());
        return fiche;
    }
    public Optional<FicheCreeeAnneauUnique> trouver(UUID id) { return fiches.trouver(id); }
}
