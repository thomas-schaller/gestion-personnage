package fr.gestionpersonnage.domain.anneauunique2.creation;
import fr.gestionpersonnage.domain.anneauunique2.*;
import fr.gestionpersonnage.domain.creation.ChoixPersonnage;
import java.util.*;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

public record ChoixEquipement(EquipementCombat combat, List<String> objetsUtiles, SelectionEquipement selection) implements ChoixPersonnage {
    public ChoixEquipement(EquipementCombat combat,List<String> objetsUtiles) { this(combat,objetsUtiles,null); }
    public ChoixEquipement {
        require((combat==null)!=(selection==null),"Envoyer une sélection du catalogue ou un équipement structuré.");
        require(objetsUtiles != null && objetsUtiles.stream().allMatch(s -> s != null && !s.isBlank()),"Objets utiles invalides.");
        objetsUtiles=List.copyOf(objetsUtiles);
    }
    public EquipementCombat resoudre() { return selection == null ? CatalogueEquipement.verifierValeurs(combat) : CatalogueEquipement.resoudre(selection); }
}
