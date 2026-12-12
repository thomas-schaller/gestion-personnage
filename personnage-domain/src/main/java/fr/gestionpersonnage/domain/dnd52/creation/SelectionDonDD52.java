package fr.gestionpersonnage.domain.dnd52.creation;

import fr.gestionpersonnage.domain.dnd52.CaracteristiqueDD52;
import java.util.Set;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Une occurrence de don, avec ses décisions propres (historique ou espèce). */
public record SelectionDonDD52(String identifiant, CaracteristiqueDD52 caracteristiqueMagie,
        Set<String> toursDeMagie, String sortNiveau1, Set<String> maitrises) {
    public SelectionDonDD52 {
        require(identifiant != null, "Le don est obligatoire.");
        toursDeMagie = CollectionsConfigurationDD52.textes(toursDeMagie == null ? Set.of() : toursDeMagie);
        maitrises = CollectionsConfigurationDD52.textes(maitrises == null ? Set.of() : maitrises);
    }
}
