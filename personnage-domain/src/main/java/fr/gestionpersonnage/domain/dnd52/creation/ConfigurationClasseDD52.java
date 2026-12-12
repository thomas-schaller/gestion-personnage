package fr.gestionpersonnage.domain.dnd52.creation;

import fr.gestionpersonnage.domain.dnd52.CaracteristiqueDD52;
import java.util.*;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

public record ConfigurationClasseDD52(Set<CaracteristiqueDD52> caracteristiquesPrincipales,
        Set<CaracteristiqueDD52> sauvegardesMaitrisees, Set<String> formationsArmures,
        Set<String> maitrisesArmes, Set<String> outilsMaitrises, ChoixOutilsDD52 choixOutils,
        int nombreCompetences, Set<String> competencesProposees, Set<String> aptitudesNiveau1,
        Set<String> languesFixes, List<OptionEquipementDD52> equipementsProposes, ProfilCapacitesDD52 profilCapacites) {
    public ConfigurationClasseDD52(Set<CaracteristiqueDD52> caracteristiquesPrincipales,
            Set<CaracteristiqueDD52> sauvegardesMaitrisees, Set<String> formationsArmures,
            Set<String> maitrisesArmes, Set<String> outilsMaitrises, ChoixOutilsDD52 choixOutils,
            int nombreCompetences, Set<String> competencesProposees, Set<String> aptitudesNiveau1,
            Set<String> languesFixes, List<OptionEquipementDD52> equipementsProposes) {
        this(caracteristiquesPrincipales,sauvegardesMaitrisees,formationsArmures,maitrisesArmes,outilsMaitrises,choixOutils,
                nombreCompetences,competencesProposees,aptitudesNiveau1,languesFixes,equipementsProposes,null);
    }
    public ConfigurationClasseDD52 {
        caracteristiquesPrincipales = CollectionsConfigurationDD52.ensemble(caracteristiquesPrincipales);
        sauvegardesMaitrisees = CollectionsConfigurationDD52.ensemble(sauvegardesMaitrisees);
        require(sauvegardesMaitrisees.isEmpty() || sauvegardesMaitrisees.size() == 2, "Une configuration de classe fournit deux maîtrises de sauvegarde.");
        formationsArmures = CollectionsConfigurationDD52.textes(formationsArmures);
        maitrisesArmes = CollectionsConfigurationDD52.textes(maitrisesArmes);
        outilsMaitrises = CollectionsConfigurationDD52.textes(outilsMaitrises);
        competencesProposees = CollectionsConfigurationDD52.textes(competencesProposees);
        aptitudesNiveau1 = CollectionsConfigurationDD52.textes(aptitudesNiveau1);
        languesFixes = CollectionsConfigurationDD52.textes(languesFixes);
        if (profilCapacites == null) profilCapacites = ProfilsCapacitesSRDDD52.pourAptitudes(aptitudesNiveau1);
        require(choixOutils != null && nombreCompetences >= 0 && nombreCompetences <= competencesProposees.size(), "Choix de maîtrises de classe invalides.");
        equipementsProposes = CollectionsConfigurationDD52.equipements(equipementsProposes);
    }
    public boolean renseignee() { return !sauvegardesMaitrisees.isEmpty(); }
    public static ConfigurationClasseDD52 vide() {
        return new ConfigurationClasseDD52(Set.of(), Set.of(), Set.of(), Set.of(), Set.of(), ChoixOutilsDD52.aucun(), 0, Set.of(), Set.of(), Set.of(), List.of());
    }
}
