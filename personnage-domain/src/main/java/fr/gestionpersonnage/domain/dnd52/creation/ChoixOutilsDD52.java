package fr.gestionpersonnage.domain.dnd52.creation;

import java.util.Set;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Catégories proposées, distinctes des outils effectivement choisis et maîtrisés. */
public record ChoixOutilsDD52(int nombre, Set<String> categories) {
    public ChoixOutilsDD52 {
        categories = CollectionsConfigurationDD52.textes(categories);
        require(nombre >= 0 && ((nombre == 0) == categories.isEmpty()), "Nombre ou catégories de choix d'outils invalides.");
    }
    public static ChoixOutilsDD52 aucun() { return new ChoixOutilsDD52(0, Set.of()); }
}
