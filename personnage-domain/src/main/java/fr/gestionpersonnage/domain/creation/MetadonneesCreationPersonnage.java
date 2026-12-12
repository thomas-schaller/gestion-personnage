package fr.gestionpersonnage.domain.creation;

import java.time.Instant;
import java.util.UUID;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** État commun immuable, partagé par composition entre les différents jeux. */
public record MetadonneesCreationPersonnage(UUID id, String name, long version, StatutCreationPersonnage status,
                                        Instant createdAt, Instant updatedAt) {
    public MetadonneesCreationPersonnage {
        require(id != null && status != null, "L'identifiant et le statut sont obligatoires.");
        name = name == null ? "" : name.strip();
        require(name.length() <= 120, "Le nom ne doit pas dépasser 120 caractères.");
        require(version >= 0 && createdAt != null && updatedAt != null, "Métadonnées de création invalides.");
    }

    public static MetadonneesCreationPersonnage brouillon(UUID id, String nom, Instant instant) {
        return new MetadonneesCreationPersonnage(id, nom, 0, StatutCreationPersonnage.DRAFT, instant, instant);
    }

    public MetadonneesCreationPersonnage renommer(String nom, Instant instant) {
        require(nom != null && !nom.isBlank(), "Le nom doit contenir entre 1 et 120 caractères.");
        return new MetadonneesCreationPersonnage(id, nom, version + 1, status, createdAt, instant);
    }

    public MetadonneesCreationPersonnage modifierChoix(Instant instant) {
        return new MetadonneesCreationPersonnage(id, name, version + 1, StatutCreationPersonnage.DRAFT, createdAt, instant);
    }

    public MetadonneesCreationPersonnage valider(Instant instant) {
        return new MetadonneesCreationPersonnage(id, name, version + 1, StatutCreationPersonnage.CORE_VALIDATED, createdAt, instant);
    }
}
