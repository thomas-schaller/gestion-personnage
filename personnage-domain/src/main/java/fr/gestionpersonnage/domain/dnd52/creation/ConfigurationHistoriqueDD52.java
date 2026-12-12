package fr.gestionpersonnage.domain.dnd52.creation;

import java.util.*;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

public record ConfigurationHistoriqueDD52(String donOrigine, Set<String> competencesMaitrisees,
        Set<String> outilsMaitrises, ChoixOutilsDD52 choixOutils, List<OptionEquipementDD52> equipementsProposes) {
    public ConfigurationHistoriqueDD52 {
        require(donOrigine == null || !donOrigine.isBlank(), "Le don d'origine ne peut pas être vide.");
        competencesMaitrisees = CollectionsConfigurationDD52.textes(competencesMaitrisees);
        outilsMaitrises = CollectionsConfigurationDD52.textes(outilsMaitrises);
        require(choixOutils != null, "Les choix d'outils doivent être renseignés.");
        equipementsProposes = CollectionsConfigurationDD52.equipements(equipementsProposes);
    }
    public static ConfigurationHistoriqueDD52 vide() { return new ConfigurationHistoriqueDD52(null, Set.of(), Set.of(), ChoixOutilsDD52.aucun(), List.of()); }
}
