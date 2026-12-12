package fr.gestionpersonnage.domain.dnd52.creation;

import java.util.*;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Copies défensives communes aux configurations et instantanés. */
public final class CollectionsConfigurationDD52 {
    private CollectionsConfigurationDD52() { }
    public static <T extends Comparable<? super T>> Set<T> ensemble(Set<T> valeurs) {
        require(valeurs != null && valeurs.stream().allMatch(Objects::nonNull), "Une collection de configuration ne peut pas contenir de valeur nulle.");
        return Collections.unmodifiableSet(new TreeSet<>(valeurs));
    }
    public static Set<String> textes(Set<String> valeurs) {
        require(valeurs != null && valeurs.stream().allMatch(v -> v != null && !v.isBlank()), "Les identifiants doivent être renseignés.");
        return ensemble(valeurs);
    }
    public static List<OptionEquipementDD52> equipements(List<OptionEquipementDD52> valeurs) {
        require(valeurs != null && valeurs.stream().allMatch(Objects::nonNull), "Les options d'équipement sont obligatoires.");
        require(valeurs.stream().map(OptionEquipementDD52::identifiant).distinct().count() == valeurs.size(), "Identifiants d'options d'équipement dupliqués.");
        return List.copyOf(valeurs);
    }
}
