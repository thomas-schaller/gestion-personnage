package fr.gestionpersonnage.domain.dnd52.creation;

import fr.gestionpersonnage.domain.dnd52.CaracteristiqueDD52;
import java.util.Set;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

public record ConfigurationMagieDD52(String listeSorts, CaracteristiqueDD52 caracteristique,
        int toursDeMagie, int sortsPrepares, int sortsGrimoire, int emplacements,
        boolean recuperationReposCourt, Set<String> toujoursPrepares) {
    public ConfigurationMagieDD52 {
        require(listeSorts != null && !listeSorts.isBlank() && caracteristique != null && toursDeMagie >= 0
                && sortsPrepares >= 1 && sortsGrimoire >= 0 && emplacements > 0, "Profil de magie invalide.");
        toujoursPrepares = CollectionsConfigurationDD52.textes(toujoursPrepares);
    }
}
