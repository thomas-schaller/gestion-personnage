package fr.gestionpersonnage.domain.anneauunique2.creation;
import java.util.List;
import static fr.gestionpersonnage.domain.ViolationRegles.require;
/** Identifiants uniquement ; les valeurs sont résolues par le serveur. */
public record SelectionEquipement(List<String> armes, String armure, String casque, String bouclier) {
    public SelectionEquipement {
        require(armes != null && armes.stream().allMatch(id -> id != null && !id.isBlank()), "Choisir les identifiants des armes.");
        armes = List.copyOf(armes);
        require(armes.stream().distinct().count() == armes.size(), "Une arme ne peut pas être sélectionnée deux fois.");
    }
}
