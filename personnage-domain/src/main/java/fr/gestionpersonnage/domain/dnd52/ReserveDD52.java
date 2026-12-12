package fr.gestionpersonnage.domain.dnd52;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Définition d'une réserve de niveau 1, indépendante de son état courant. */
public record ReserveDD52(int maximum, int recuperationReposCourt) {
    public ReserveDD52 { require(maximum >= 1 && recuperationReposCourt >= 0 && recuperationReposCourt <= maximum, "Réserve invalide."); }
}
