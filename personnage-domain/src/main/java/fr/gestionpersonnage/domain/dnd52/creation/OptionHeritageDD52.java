package fr.gestionpersonnage.domain.dnd52.creation;

import java.util.Set;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Une ascendance ou lignée ouverte, et ses bénéfices accessibles au niveau 1. */
public record OptionHeritageDD52(String identifiant, String nom, int vitessePieds, int visionDansLeNoirPieds,
        Set<String> traits, Set<String> resistances, Set<String> toursDeMagie, Set<String> sortsPrepares,
        int utilisationsGratuitesParBonusMaitrise, boolean caracteristiqueMagieAuChoix) {
    public OptionHeritageDD52 {
        require(identifiant != null && !identifiant.isBlank() && nom != null && !nom.isBlank()
                && vitessePieds >= 0 && visionDansLeNoirPieds >= 0 && utilisationsGratuitesParBonusMaitrise >= 0, "Héritage invalide.");
        traits = CollectionsConfigurationDD52.textes(traits); resistances = CollectionsConfigurationDD52.textes(resistances);
        toursDeMagie = CollectionsConfigurationDD52.textes(toursDeMagie); sortsPrepares = CollectionsConfigurationDD52.textes(sortsPrepares);
    }
}
