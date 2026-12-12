package fr.gestionpersonnage.adapter.in.rest.anneauuniquev2.creation;

import fr.gestionpersonnage.domain.anneauunique2.creation.ValeursCalculees;

public record ValeursAnneauUniqueDto(AttributsAnneauUniqueDto attributes, AttributsAnneauUniqueDto targetNumbers,
                              int endurance, int hope, int parry, int valour, int wisdom) {
    public static ValeursAnneauUniqueDto from(ValeursCalculees stats) {
        return stats == null ? null : new ValeursAnneauUniqueDto(AttributsAnneauUniqueDto.from(stats.attributes()),
                AttributsAnneauUniqueDto.from(stats.targetNumbers()), stats.endurance(), stats.hope(),
                stats.parry(), stats.valour(), stats.wisdom());
    }
}
