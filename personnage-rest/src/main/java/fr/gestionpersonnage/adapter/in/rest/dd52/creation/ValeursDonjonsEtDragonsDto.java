package fr.gestionpersonnage.adapter.in.rest.dd52.creation;

import fr.gestionpersonnage.domain.dnd52.CaracteristiqueDD52;
import fr.gestionpersonnage.domain.dnd52.creation.ValeursCalculeesDD52;

import java.util.Map;

public record ValeursDonjonsEtDragonsDto(int level, Map<CaracteristiqueDD52, Integer> scores, Map<CaracteristiqueDD52, Integer> modifiers,
                          int proficiencyBonus, int hitDie, int baseHitPoints,
                          int baseInitiative, int baseUnarmoredArmorClass) {
    public static ValeursDonjonsEtDragonsDto from(ValeursCalculeesDD52 stats) {
        return stats == null ? null : new ValeursDonjonsEtDragonsDto(stats.level(), stats.scores(), stats.modifiers(),
                stats.proficiencyBonus(), stats.hitDie(), stats.baseHitPoints(), stats.baseInitiative(),
                stats.baseUnarmoredArmorClass());
    }
}
