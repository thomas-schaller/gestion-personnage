package fr.gestionpersonnage.domain.dnd52.creation;

import java.util.Set;

/** Le grimoire est distinct des sorts préparés ; les choix du Tome ont leur propre source. */
public record SelectionSortsDD52(Set<String> toursDeMagie, Set<String> prepares, Set<String> grimoire,
        Set<String> toursDuTome, Set<String> rituelsDuTome) {
    public SelectionSortsDD52 {
        toursDeMagie = CollectionsConfigurationDD52.textes(toursDeMagie == null ? Set.of() : toursDeMagie);
        prepares = CollectionsConfigurationDD52.textes(prepares == null ? Set.of() : prepares);
        grimoire = CollectionsConfigurationDD52.textes(grimoire == null ? Set.of() : grimoire);
        toursDuTome = CollectionsConfigurationDD52.textes(toursDuTome == null ? Set.of() : toursDuTome);
        rituelsDuTome = CollectionsConfigurationDD52.textes(rituelsDuTome == null ? Set.of() : rituelsDuTome);
    }
    public static SelectionSortsDD52 vide() { return new SelectionSortsDD52(Set.of(), Set.of(), Set.of(), Set.of(), Set.of()); }
}
