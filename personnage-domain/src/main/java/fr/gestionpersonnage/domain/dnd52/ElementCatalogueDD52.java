package fr.gestionpersonnage.domain.dnd52;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

public interface ElementCatalogueDD52 {
    String identifiant();
    // API publique conservée pour les clients et les extensions du domaine.
    @SuppressWarnings("unused")
    String nom();
    static void verifierIdentite(String identifiant, String nom) {
        require(identifiant != null && identifiant.matches("[A-Z][A-Z0-9_]*"), "L'identifiant de catalogue est obligatoire.");
        require(nom != null && !nom.isBlank(), "Le nom de l'entrée de catalogue est obligatoire.");
    }
}
