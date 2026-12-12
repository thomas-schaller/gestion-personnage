package fr.gestionpersonnage.domain.dnd52.creation;

import fr.gestionpersonnage.domain.creation.ChoixPersonnage;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** État du brouillon après fusion des champs modifiés ; ne finalise pas la fiche. */
public record ChoixPreparationPartielleDD52(PreparationFicheDD52 preparation) implements ChoixPersonnage {
    public ChoixPreparationPartielleDD52 { require(preparation != null, "La préparation est obligatoire."); }
}
