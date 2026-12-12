package fr.gestionpersonnage.domain.dnd52.creation;

import java.util.Objects;

import fr.gestionpersonnage.domain.dnd52.CaracteristiqueDD52;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

public record CaracteristiquesDD52(Map<CaracteristiqueDD52, Integer> scores, Map<CaracteristiqueDD52, Integer> bonuses,
        MethodeCaracteristiquesDD52 methode, List<List<Integer>> tirages) {
    public static final Map<Integer,Integer> COUTS_POINTS = Map.of(8,0,9,1,10,2,11,3,12,4,13,5,14,7,15,9);
    public CaracteristiquesDD52(Map<CaracteristiqueDD52,Integer> scores, Map<CaracteristiqueDD52,Integer> bonuses) {
        this(scores, bonuses, MethodeCaracteristiquesDD52.TABLEAU_STANDARD, List.of());
    }
    public CaracteristiquesDD52 {
        require(scores != null && scores.size() == 6 && scores.keySet().containsAll(Set.of(CaracteristiqueDD52.values()))
                        && scores.values().stream().allMatch(Objects::nonNull),
                "Les six caractéristiques doivent être renseignées.");
        methode = methode == null ? MethodeCaracteristiquesDD52.TABLEAU_STANDARD : methode;
        tirages = tirages == null ? List.of() : tirages;
        switch (methode) {
            case TABLEAU_STANDARD -> {
                require(tirages.isEmpty(), "Le tableau standard n'utilise pas de tirage.");
                require(scores.values().stream().sorted().toList().equals(List.of(8, 10, 12, 13, 14, 15)), "Répartir exactement le tableau standard : 15, 14, 13, 12, 10, 8.");
            }
            case ACHAT_DE_POINTS -> {
                require(tirages.isEmpty(), "L'achat de points n'utilise pas de tirage.");
                require(COUTS_POINTS.keySet().containsAll(scores.values()), "L'achat de points autorise des valeurs de 8 à 15 avant bonus.");
                require(scores.values().stream().mapToInt(COUTS_POINTS::get).sum() <= 27, "Le budget de caractéristiques est de 27 points.");
            }
            case TIRAGE_AUX_DES -> {
                tirages = TiragesCaracteristiquesDD52.copier(tirages);
                require(TiragesCaracteristiquesDD52.valeurs(tirages).stream().sorted().toList().equals(scores.values().stream().sorted().toList()), "Répartir les six valeurs tirées, sans les modifier.");
            }
        }
        require(bonuses != null && bonuses.keySet().stream().allMatch(Objects::nonNull)
                        && bonuses.values().stream().allMatch(v -> v != null && v >= 1 && v <= 2),
                "Chaque bonus renseigné doit valoir 1 ou 2.");
        var distribution = bonuses.values().stream().sorted().toList();
        require(distribution.equals(List.of(1, 2)) || distribution.equals(List.of(1, 1, 1)),
                "Choisir +2 et +1 sur deux caractéristiques différentes, ou trois bonus de +1.");
        scores = Map.copyOf(scores);
        bonuses = Map.copyOf(bonuses);
        tirages = List.copyOf(tirages);
    }
}
