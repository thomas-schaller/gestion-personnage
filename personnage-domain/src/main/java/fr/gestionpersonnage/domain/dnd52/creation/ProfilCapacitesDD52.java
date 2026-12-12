package fr.gestionpersonnage.domain.dnd52.creation;

import fr.gestionpersonnage.domain.dnd52.CaracteristiqueDD52;
import java.util.Set;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Paramètres de niveau 1 utilisables aussi par une classe fournie par une extension. */
public record ProfilCapacitesDD52(ConfigurationMagieDD52 magie, int nombreBottes, int nombreExpertises,
        Set<String> ordres, Set<String> stylesCombat, Set<String> invocations,
        CaracteristiqueDD52 defenseSansArmure) {
    public ProfilCapacitesDD52 {
        require(nombreBottes >= 0 && nombreExpertises >= 0, "Profil de capacités invalide.");
        ordres = CollectionsConfigurationDD52.textes(ordres); stylesCombat = CollectionsConfigurationDD52.textes(stylesCombat);
        invocations = CollectionsConfigurationDD52.textes(invocations);
    }
    public static ProfilCapacitesDD52 vide() { return new ProfilCapacitesDD52(null,0,0,Set.of(),Set.of(),Set.of(),null); }
}
