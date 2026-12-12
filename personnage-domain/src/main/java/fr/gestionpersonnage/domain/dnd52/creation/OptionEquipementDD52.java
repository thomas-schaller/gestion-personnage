package fr.gestionpersonnage.domain.dnd52.creation;

import java.util.List;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Lot proposé à la création, sans inventer de statistiques pour les pièces. */
public record OptionEquipementDD52(String identifiant, List<String> objets, int piecesOr) {
    public OptionEquipementDD52 {
        require(identifiant != null && !identifiant.isBlank(), "L'identifiant de l'option est obligatoire.");
        require(objets != null && objets.stream().allMatch(v -> v != null && !v.isBlank()), "Les objets doivent être renseignés.");
        require(piecesOr >= 0, "Le nombre de pièces d'or doit être positif ou nul.");
        objets = List.copyOf(objets);
    }
}
