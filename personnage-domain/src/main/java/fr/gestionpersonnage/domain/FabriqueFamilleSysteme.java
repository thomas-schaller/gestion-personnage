package fr.gestionpersonnage.domain;

import fr.gestionpersonnage.domain.creation.CreationPersonnage;

/** Fournit les parcours de la famille propre à un système de jeu. */
public interface FabriqueFamilleSysteme {
    Systeme getSysteme();

    CreationPersonnage commencerCreation();

    /** Le parcours de progression n'est pas encore implémenté. */
    // API publique conservée pour les clients et les extensions du domaine.
    @SuppressWarnings("unused")
    default ProgressionPersonnage commencerProgression(FichePersonnage fiche) {
        ViolationRegles.require(fiche != null && getSysteme().equals(fiche.systeme()),
                "La fiche doit appartenir au système de cette fabrique.");
        throw new UnsupportedOperationException("Le parcours de progression n'est pas encore implémenté.");
    }
}
