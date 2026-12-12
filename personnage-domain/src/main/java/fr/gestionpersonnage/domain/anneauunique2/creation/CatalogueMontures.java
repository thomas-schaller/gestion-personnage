package fr.gestionpersonnage.domain.anneauunique2.creation;
import fr.gestionpersonnage.domain.anneauunique2.*;
import java.util.*;
import static fr.gestionpersonnage.domain.ViolationRegles.require;
public final class CatalogueMontures {
    private CatalogueMontures() { }
    public static final Map<String,String> TYPES=Map.of("AUCUNE","Aucune monture","PONEY","Poney","CHEVAL","Cheval");
    public static final Map<NiveauDeVie,Integer> VIGUEUR=Map.of(NiveauDeVie.PAUVRE,0,NiveauDeVie.FRUGAL,0,NiveauDeVie.COURANT,1,NiveauDeVie.PROSPERE,2,NiveauDeVie.RICHE,3,NiveauDeVie.TRES_RICHE,3);
    public static Monture resoudre(ChoixMonture choix,NiveauDeVie niveau) {
        if(choix==null || choix.type().equals("AUCUNE")) return null;
        require(niveau!=null && VIGUEUR.get(niveau)>0,"Ce niveau de vie ne permet pas de monture de départ.");
        return new Monture(choix.type(),choix.nom()==null ? TYPES.get(choix.type()) : choix.nom().strip(),VIGUEUR.get(niveau),10);
    }
}
