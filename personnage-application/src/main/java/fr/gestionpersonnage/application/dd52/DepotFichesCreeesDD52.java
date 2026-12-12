package fr.gestionpersonnage.application.dd52;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface DepotFichesCreeesDD52 {
    void finaliser(FicheCreeeDD52 fiche, long versionCreation, Instant instant);
    Optional<FicheCreeeDD52> trouver(UUID id);
}
