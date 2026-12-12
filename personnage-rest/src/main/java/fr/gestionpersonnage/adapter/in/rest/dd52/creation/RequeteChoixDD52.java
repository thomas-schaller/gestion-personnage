package fr.gestionpersonnage.adapter.in.rest.dd52.creation;

import fr.gestionpersonnage.domain.creation.ChoixPersonnage;
import fr.gestionpersonnage.domain.dnd52.creation.*;
import java.util.Objects;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

// Point d’entrée appelé par Spring ou Jackson via réflexion.
@SuppressWarnings("unused")
public record RequeteChoixDD52(Long version, ChoixCompetencesClasseDD52 competencesClasse,
        ChoixLanguesDD52 langues, ChoixEquipementHistoriqueDD52 equipementHistorique, ChoixPreparationDD52 preparation) {
    public ChoixPersonnage choix() {
        var decisions = java.util.stream.Stream.of(competencesClasse, langues, equipementHistorique, preparation).filter(Objects::nonNull).toList();
        require(decisions.size() == 1, "Renseigner exactement une décision D&D.");
        return decisions.getFirst();
    }
}
