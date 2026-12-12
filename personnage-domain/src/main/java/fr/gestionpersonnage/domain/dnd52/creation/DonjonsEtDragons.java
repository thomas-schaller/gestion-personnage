package fr.gestionpersonnage.domain.dnd52.creation;

import fr.gestionpersonnage.domain.dnd52.CaracteristiqueDD52;
import fr.gestionpersonnage.domain.dnd52.ClassePersonnageDD52;
import fr.gestionpersonnage.domain.dnd52.EspeceDD52;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Noyau de création au niveau 1, trois méthodes de caractéristiques et bonus d'historique 2024. */
public final class DonjonsEtDragons {
    private DonjonsEtDragons() { }

    public static ValeursCalculeesDD52 calculate(ChoixDD52 details) {
        return details.donnees().valeursCalculees();
    }

    static ValeursCalculeesDD52 calculerValeurs(ClassePersonnageDD52 classe, EspeceDD52 espece, CaracteristiquesDD52 caracteristiques) {
        fr.gestionpersonnage.domain.ViolationRegles.require(classe != null && espece != null && caracteristiques != null, "La classe, l'espèce et les caractéristiques sont nécessaires aux calculs.");
        var scores = new EnumMap<CaracteristiqueDD52, Integer>(CaracteristiqueDD52.class);
        var modifiers = new EnumMap<CaracteristiqueDD52, Integer>(CaracteristiqueDD52.class);
        for (var ability : CaracteristiqueDD52.values()) {
            int score = caracteristiques.scores().get(ability)
                    + caracteristiques.bonuses().getOrDefault(ability, 0);
            scores.put(ability, score);
            modifiers.put(ability, Math.floorDiv(score - 10, 2));
        }
        int hitDie = classe.hitDie();
        int hp = hitDie + modifiers.get(CaracteristiqueDD52.CONSTITUTION)
                + espece.bonusPointsVieParNiveau();
        int dexterity = modifiers.get(CaracteristiqueDD52.DEXTERITE);
        return new ValeursCalculeesDD52(1, Map.copyOf(scores), Map.copyOf(modifiers), 2, hitDie,
                hp, dexterity, 10 + dexterity);
    }

    // API publique conservée pour les clients et les extensions du domaine.
    @SuppressWarnings("unused")
    public static OptionsDD52 options() { return options(CatalogueCreationDD52.manuelJoueur()); }

    // API publique conservée pour les clients et les extensions du domaine.
    @SuppressWarnings("unused")
    public static OptionsDD52 options(CatalogueCreationDD52 catalogue) {
        var backgrounds = new java.util.LinkedHashMap<String, Set<CaracteristiqueDD52>>();
        for (var background : catalogue.historiques()) backgrounds.put(background.identifiant(), background.abilities());
        return new OptionsDD52(catalogue.classes().stream().map(ClassePersonnageDD52::identifiant).toList(),
                catalogue.especes().stream().map(EspeceDD52::identifiant).toList(), Map.copyOf(backgrounds), List.of(15, 14, 13, 12, 10, 8),
                catalogue.classes(), catalogue.especes(), catalogue.historiques(), OptionsFinalisationDD52.srd(),
                java.util.Arrays.stream(CaracteristiqueDD52.values()).collect(java.util.stream.Collectors.toUnmodifiableMap(
                        c -> c, CaracteristiqueDD52::nom)), List.of(MethodeCaracteristiquesDD52.values()), CaracteristiquesDD52.COUTS_POINTS);
    }
}
