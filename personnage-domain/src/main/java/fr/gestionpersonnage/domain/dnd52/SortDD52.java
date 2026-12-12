package fr.gestionpersonnage.domain.dnd52;

import java.util.Set;

public record SortDD52(String identifiant, String nom, int niveau, Set<String> classes, boolean rituel) implements ElementCatalogueDD52 {
    public SortDD52(String identifiant, int niveau, Set<String> classes, boolean rituel) {
        this(identifiant, TraductionsSortsDD52.NOMS.getOrDefault(identifiant, identifiant), niveau, classes, rituel);
    }
    public SortDD52 {
        ElementCatalogueDD52.verifierIdentite(identifiant, nom);
        classes = Set.copyOf(classes);
    }
}
