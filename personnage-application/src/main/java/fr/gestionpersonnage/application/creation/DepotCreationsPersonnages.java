package fr.gestionpersonnage.application.creation;

import fr.gestionpersonnage.domain.Systeme;
import fr.gestionpersonnage.domain.creation.CreationPersonnage;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Port sortant. La mise à jour compare atomiquement la version persistée. */
public interface DepotCreationsPersonnages {
    void insert(CreationPersonnage sheet);
    Optional<CreationPersonnage> findById(UUID id);
    List<CreationPersonnage> findAll(Systeme system, int offset, int limit);
    boolean update(CreationPersonnage sheet, long expectedVersion);
}
