package fr.gestionpersonnage.adapter.in.rest.dd52.creation;

import fr.gestionpersonnage.domain.dnd52.CaracteristiqueDD52;
import fr.gestionpersonnage.domain.dnd52.creation.CaracteristiquesDD52;
import fr.gestionpersonnage.domain.dnd52.creation.MethodeCaracteristiquesDD52;
import java.util.List;

import java.util.Map;

public record CaracteristiquesDonjonsEtDragonsDto(Map<CaracteristiqueDD52, Integer> scores, Map<CaracteristiqueDD52, Integer> bonuses, MethodeCaracteristiquesDD52 methode, List<List<Integer>> tirages) {
    public CaracteristiquesDD52 toDomain() { return new CaracteristiquesDD52(scores, bonuses, methode, tirages); }
    public static CaracteristiquesDonjonsEtDragonsDto from(CaracteristiquesDD52 abilities) {
        return abilities == null ? null : new CaracteristiquesDonjonsEtDragonsDto(abilities.scores(), abilities.bonuses(), abilities.methode(), abilities.tirages());
    }
}
