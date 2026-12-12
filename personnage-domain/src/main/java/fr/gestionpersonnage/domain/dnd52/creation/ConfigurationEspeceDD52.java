package fr.gestionpersonnage.domain.dnd52.creation;

import java.util.*;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Les distances du SRD sont conservées en pieds, sans conversion implicite. */
public record ConfigurationEspeceDD52(String typeCreature, Set<String> taillesProposees,
        int vitessePieds, int visionDansLeNoirPieds, Set<String> traits, Set<String> resistances,
        Set<String> avantagesSauvegarde, int nombreCompetencesAuChoix, boolean donOrigineAuChoix,
        Set<String> competencesProposees, Map<String,OptionHeritageDD52> heritages) {
    public ConfigurationEspeceDD52(String typeCreature, Set<String> taillesProposees,
            int vitessePieds, int visionDansLeNoirPieds, Set<String> traits, Set<String> resistances,
            Set<String> avantagesSauvegarde, int nombreCompetencesAuChoix, boolean donOrigineAuChoix) {
        this(typeCreature,taillesProposees,vitessePieds,visionDansLeNoirPieds,traits,resistances,avantagesSauvegarde,
                nombreCompetencesAuChoix,donOrigineAuChoix,null,null);
    }
    public ConfigurationEspeceDD52 {
        require(typeCreature == null || !typeCreature.isBlank(), "Le type de créature ne peut pas être vide.");
        // Les anciens instantanés ne possédaient pas ces deux composantes.
        competencesProposees = CollectionsConfigurationDD52.textes(competencesProposees == null
                ? (nombreCompetencesAuChoix == 0 ? Set.of() : ConfigurationsSRDDD52.COMPETENCES) : competencesProposees);
        heritages = heritages == null ? Map.of() : Map.copyOf(heritages);
        require(heritages.entrySet().stream().allMatch(e -> e.getKey().equals(e.getValue().identifiant())), "Identifiants d'héritage incohérents.");
        require(nombreCompetencesAuChoix <= competencesProposees.size(), "Nombre de compétences d'espèce invalide.");
        taillesProposees = CollectionsConfigurationDD52.textes(taillesProposees);
        traits = CollectionsConfigurationDD52.textes(traits);
        resistances = CollectionsConfigurationDD52.textes(resistances);
        avantagesSauvegarde = CollectionsConfigurationDD52.textes(avantagesSauvegarde);
        require(vitessePieds >= 0 && visionDansLeNoirPieds >= 0 && nombreCompetencesAuChoix >= 0, "Valeurs de configuration d'espèce invalides.");
    }
    public static ConfigurationEspeceDD52 vide() { return new ConfigurationEspeceDD52(null, Set.of(), 0, 0, Set.of(), Set.of(), Set.of(), 0, false); }
}
