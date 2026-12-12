package fr.gestionpersonnage.domain.dnd52.creation;

import java.util.*;
import java.util.random.RandomGenerator;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

public final class TiragesCaracteristiquesDD52 {
    private TiragesCaracteristiquesDD52() { }
    public static List<List<Integer>> generer(RandomGenerator hasard) {
        return java.util.stream.IntStream.range(0, 6).mapToObj(i ->
                java.util.stream.IntStream.range(0, 4).map(j -> hasard.nextInt(1, 7)).boxed().toList()).toList();
    }
    public static List<List<Integer>> copier(List<List<Integer>> tirages) {
        require(tirages != null && tirages.size() == 6, "Fournir six tirages de quatre d6.");
        require(tirages.stream().allMatch(t -> t != null && t.size() == 4 && t.stream().allMatch(v -> v != null && v >= 1 && v <= 6)), "Chaque tirage contient quatre résultats de d6 entre 1 et 6.");
        return tirages.stream().map(List::copyOf).toList();
    }
    public static List<Integer> valeurs(List<List<Integer>> tirages) {
        return copier(tirages).stream().map(t -> t.stream().sorted(Comparator.reverseOrder()).limit(3).mapToInt(Integer::intValue).sum()).toList();
    }
}
