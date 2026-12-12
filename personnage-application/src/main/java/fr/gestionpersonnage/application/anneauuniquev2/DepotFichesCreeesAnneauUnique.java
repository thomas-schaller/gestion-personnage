package fr.gestionpersonnage.application.anneauuniquev2;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface DepotFichesCreeesAnneauUnique {
    void finaliser(FicheCreeeAnneauUnique fiche, long versionCreation, Instant instant);
    Optional<FicheCreeeAnneauUnique> trouver(UUID id);
}
