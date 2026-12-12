package fr.gestionpersonnage.domain.dnd52.creation;

import java.util.Set;

public record ChoixCapacitesDD52(String ordre, String styleCombat, String invocation,
        Set<String> expertises, Set<String> bottesArmes, Set<String> outilsClasse,
        Set<String> outilsHistorique, Set<String> competencesEspece, String langueRoublard) {
    public ChoixCapacitesDD52 {
        expertises = CollectionsConfigurationDD52.textes(expertises == null ? Set.of() : expertises);
        bottesArmes = CollectionsConfigurationDD52.textes(bottesArmes == null ? Set.of() : bottesArmes);
        outilsClasse = CollectionsConfigurationDD52.textes(outilsClasse == null ? Set.of() : outilsClasse);
        outilsHistorique = CollectionsConfigurationDD52.textes(outilsHistorique == null ? Set.of() : outilsHistorique);
        competencesEspece = CollectionsConfigurationDD52.textes(competencesEspece == null ? Set.of() : competencesEspece);
    }
    public static ChoixCapacitesDD52 vide() { return new ChoixCapacitesDD52(null, null, null, null, null, null, null, null, null); }
}
