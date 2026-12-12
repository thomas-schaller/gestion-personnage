package fr.gestionpersonnage.domain.dnd52.creation;

import fr.gestionpersonnage.domain.creation.ChoixPersonnage;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

public record ChoixPreparationDD52(PreparationFicheDD52 preparation) implements ChoixPersonnage {
    public ChoixPreparationDD52 { require(preparation != null, "La préparation est obligatoire."); }
}
