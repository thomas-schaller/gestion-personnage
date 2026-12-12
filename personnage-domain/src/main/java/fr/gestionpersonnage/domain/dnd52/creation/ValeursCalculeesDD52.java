package fr.gestionpersonnage.domain.dnd52.creation;

import fr.gestionpersonnage.domain.dnd52.CaracteristiqueDD52;

import java.util.Map;

public record ValeursCalculeesDD52(int level, Map<CaracteristiqueDD52, Integer> scores, Map<CaracteristiqueDD52, Integer> modifiers,
                    int proficiencyBonus, int hitDie, int baseHitPoints,
                    int baseInitiative, int baseUnarmoredArmorClass) {
    public ValeursCalculeesDD52 {
        scores = Map.copyOf(scores);
        modifiers = Map.copyOf(modifiers);
    }
}
