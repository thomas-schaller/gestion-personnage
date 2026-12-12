package fr.gestionpersonnage.domain.dnd52.creation;

import fr.gestionpersonnage.domain.dnd52.ClassePersonnageDD52;
import fr.gestionpersonnage.domain.dnd52.EspeceDD52;
import fr.gestionpersonnage.domain.dnd52.HistoriqueDD52;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

public record OrigineDD52(ClassePersonnageDD52 characterClass, EspeceDD52 species, HistoriqueDD52 background) {
    public OrigineDD52 {
        require(characterClass != null, "Choisir la classe avant les origines.");
    }
    public boolean complete() { return species != null && background != null; }
}
