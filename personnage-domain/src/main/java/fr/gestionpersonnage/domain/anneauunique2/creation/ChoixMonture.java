package fr.gestionpersonnage.domain.anneauunique2.creation;
import fr.gestionpersonnage.domain.creation.ChoixPersonnage;
import static fr.gestionpersonnage.domain.ViolationRegles.require;
public record ChoixMonture(String type,String nom) implements ChoixPersonnage {
    public ChoixMonture {
        require(type!=null && java.util.Set.of("AUCUNE","PONEY","CHEVAL").contains(type),"Choisir AUCUNE, PONEY ou CHEVAL.");
        require(nom==null || !nom.isBlank() && nom.length()<=100,"Nom de monture invalide.");
        require(!type.equals("AUCUNE") || nom==null,"Une absence de monture ne porte pas de nom.");
    }
}
