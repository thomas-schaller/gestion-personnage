package fr.gestionpersonnage.application.configurable;

import fr.gestionpersonnage.domain.configurable.RegleConfigurable;
import fr.gestionpersonnage.domain.configurable.SystemeConfigurable;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

public interface DepotConfigurations {
    record RegleVersionnee(RegleConfigurable regle, long versionTechnique) { }
    record SystemeVersionne(SystemeConfigurable systeme, long versionTechnique) { }

    /** Toutes les écritures administratives passent par cette transaction sérialisée. */
    <T> T dansTransaction(Supplier<T> operation);

    List<RegleVersionnee> regles();
    List<SystemeVersionne> systemes();
    Optional<SystemeVersionne> systeme(String identifiant);
    boolean regleReferencee(String identifiant);
    boolean identifiantRegleUtilise(String identifiant);
    void insererRegle(RegleConfigurable regle);
    boolean modifierRegle(RegleConfigurable regle, long versionAttendue);
    boolean supprimerRegle(String identifiant, long versionAttendue);
    void insererSysteme(SystemeConfigurable systeme);

    /** L'instantané éventuellement publié doit être inséré dans la même transaction. */
    boolean modifierSysteme(SystemeConfigurable systeme, long versionAttendue,
                             Optional<SystemeConfigurable.VersionPubliee> publication);
}
