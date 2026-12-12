package fr.gestionpersonnage.domain.dnd52.creation;

import java.util.List;

/** Budget nul tant que les deux équipements de départ n'ont pas été choisis. */
public record BilanAchatsDD52(Long budgetCuivre, long depensesCuivre, Long soldeCuivre,
        int reductionPourcent, List<LigneAchatDD52> lignes) {
    public BilanAchatsDD52 { lignes = List.copyOf(lignes); }
}
