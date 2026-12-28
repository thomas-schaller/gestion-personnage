package fr.gestionpersonnage.domain.test;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Plan immuable, aucun tirage aléatoire ni mutation de fiche. */
public record TestPrepare(List<Groupe> groupes, Function<List<List<Integer>>, Resultat> interpretation) {
    public TestPrepare { groupes = List.copyOf(groupes); }
    public record Groupe(int faces, int quantity) {}
    public record Resultat(Integer total, Boolean reussite, String description, Map<String,String> details) {
        public Resultat { details = Map.copyOf(details); }
    }
    public Resultat resoudre(List<List<Integer>> des) {
        require(des != null && des.size() == groupes.size(), "Nombre de groupes de dés invalide.");
        for (int i = 0; i < groupes.size(); i++) {
            var groupe = groupes.get(i);
            var valeurs = des.get(i);
            require(valeurs != null && valeurs.size() == groupe.quantity()
                    && valeurs.stream().allMatch(v -> v != null && v >= 1 && v <= groupe.faces()), "Résultat de dés invalide.");
        }
        return interpretation.apply(des.stream().map(List::copyOf).toList());
    }
}
