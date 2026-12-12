package fr.gestionpersonnage.domain.dnd52.creation;

import fr.gestionpersonnage.domain.dnd52.CaracteristiqueDD52;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

public record SelectionHeritageDD52(String heritage, CaracteristiqueDD52 caracteristiqueMagie) {
    public SelectionHeritageDD52 { require(heritage != null && !heritage.isBlank(), "Choisir un héritage."); }
}
