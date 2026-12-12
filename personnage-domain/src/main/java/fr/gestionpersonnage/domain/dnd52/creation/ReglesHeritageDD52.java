package fr.gestionpersonnage.domain.dnd52.creation;

import fr.gestionpersonnage.domain.dnd52.*;
import java.util.Set;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

public final class ReglesHeritageDD52 {
    private ReglesHeritageDD52() { }
    public static OptionHeritageDD52 option(DonneesCreationDD52 d) {
        var options = d.espece().configuration().heritages(); var choix = d.preparation().heritage();
        if (options.isEmpty()) { require(choix == null,"Cette espèce ne demande pas de choix d'héritage."); return null; }
        require(choix != null && options.containsKey(choix.heritage()),"Choisir un héritage proposé par l'espèce.");
        var option = options.get(choix.heritage());
        require(option.caracteristiqueMagieAuChoix() ? choix.caracteristiqueMagie() != null
                && Set.of(CaracteristiqueDD52.INTELLIGENCE,CaracteristiqueDD52.SAGESSE,CaracteristiqueDD52.CHARISME).contains(choix.caracteristiqueMagie())
                : choix.caracteristiqueMagie() == null,"Caractéristique de magie d'héritage invalide.");
        CatalogueSortsDD52.verifier(option.toursDeMagie(),null,0,option.toursDeMagie().size());
        CatalogueSortsDD52.verifier(option.sortsPrepares(),null,1,option.sortsPrepares().size());
        return option;
    }
}
