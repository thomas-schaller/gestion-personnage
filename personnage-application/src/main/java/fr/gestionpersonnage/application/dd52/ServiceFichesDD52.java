package fr.gestionpersonnage.application.dd52;

import fr.gestionpersonnage.application.creation.*;
import fr.gestionpersonnage.domain.dnd52.creation.CreationPersonnageDD52;
import fr.gestionpersonnage.domain.creation.StatutCreationPersonnage;
import java.time.Clock;
import java.util.*;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

public final class ServiceFichesDD52 {
    private final GestionCreationsPersonnages creations;
    private final DepotFichesCreeesDD52 fiches;
    private final Clock clock;
    public ServiceFichesDD52(GestionCreationsPersonnages creations, DepotFichesCreeesDD52 fiches, Clock clock) {
        this.creations = creations; this.fiches = fiches; this.clock = clock;
    }
    public FicheCreeeDD52 finaliser(UUID id, long version) {
        require(version >= 0, "La version doit être positive ou nulle.");
        var creation = creations.get(id);
        if (creation.version() != version || creation.status() == StatutCreationPersonnage.FINALIZED) throw new ConflitVersion();
        require(creation instanceof CreationPersonnageDD52, "Cette création n'est pas une création D&D.");
        var fiche = FicheCreeeDD52.depuis( ((CreationPersonnageDD52) creation).finaliser());
        fiches.finaliser(fiche, version, clock.instant());
        return fiche;
    }
    public Optional<FicheCreeeDD52> trouver(UUID id) { return fiches.trouver(id); }
}
