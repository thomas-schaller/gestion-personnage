package fr.gestionpersonnage.domain.anneauunique2.creation;

import fr.gestionpersonnage.domain.anneauunique2.*;
import java.util.*;

/** Choix restant à valider pour produire la fiche ; les collections sont des copies protégées. */
public record PreparationFiche(Caracteristique bonusCulturel, Set<Competence> favoritesVocation, String ennemiVocation, Map<Competence, Integer> rangsExperience, EquipementCombat equipement, List<String> objetsUtiles, ChoixVertu vertu, ChoixRecompense recompense, Set<String> languesSupplementaires, ChoixMonture monture) {
    public PreparationFiche(Caracteristique bonusCulturel,Set<Competence> favoritesVocation,String ennemiVocation,
            Map<Competence,Integer> rangsExperience,EquipementCombat equipement,List<String> objetsUtiles,ChoixVertu vertu,ChoixRecompense recompense) {
        this(bonusCulturel,favoritesVocation,ennemiVocation,rangsExperience,equipement,objetsUtiles,vertu,recompense,Set.of(),null);
    }
    public PreparationFiche {
        languesSupplementaires=languesSupplementaires==null ? Set.of() : Set.copyOf(languesSupplementaires);
        favoritesVocation = favoritesVocation == null ? Set.of() : Collections.unmodifiableSet(new TreeSet<>(favoritesVocation));
        rangsExperience = rangsExperience == null ? Map.of() : Map.copyOf(rangsExperience);
        objetsUtiles = objetsUtiles == null ? List.of() : List.copyOf(objetsUtiles);
        if (vertu != null) vertu = new ChoixVertu(vertu.vertu(), vertu.favorites() == null ? Set.of() : Collections.unmodifiableSet(new TreeSet<>(vertu.favorites())), vertu.seuil());
    }
    public static PreparationFiche vide() { return new PreparationFiche(null, Set.of(), null, Map.of(), null, List.of(), null, null); }
    public PreparationFiche avecBonus(Caracteristique bonusCulturel) {
        return new PreparationFiche(bonusCulturel, favoritesVocation, ennemiVocation, rangsExperience, equipement, objetsUtiles, vertu, recompense, languesSupplementaires, monture);
    }
    public PreparationFiche avecVocation(Set<Competence> favoritesVocation, String ennemiVocation) {
        return new PreparationFiche(bonusCulturel, favoritesVocation, ennemiVocation, rangsExperience, equipement, objetsUtiles, vertu, recompense, languesSupplementaires, monture);
    }
    public PreparationFiche avecExperience(Map<Competence, Integer> rangsExperience) {
        return new PreparationFiche(bonusCulturel, favoritesVocation, ennemiVocation, rangsExperience, equipement, objetsUtiles, vertu, recompense, languesSupplementaires, monture);
    }
    public PreparationFiche avecEquipement(EquipementCombat equipement, List<String> objetsUtiles) {
        return new PreparationFiche(bonusCulturel, favoritesVocation, ennemiVocation, rangsExperience, equipement, objetsUtiles, vertu, recompense, languesSupplementaires, monture);
    }
    public PreparationFiche avecVertu(ChoixVertu vertu) {
        return new PreparationFiche(bonusCulturel, favoritesVocation, ennemiVocation, rangsExperience, equipement, objetsUtiles, vertu, recompense, languesSupplementaires, monture);
    }
    public PreparationFiche avecRecompense(ChoixRecompense recompense) {
        return new PreparationFiche(bonusCulturel, favoritesVocation, ennemiVocation, rangsExperience, equipement, objetsUtiles, vertu, recompense, languesSupplementaires, monture);
    }
    public PreparationFiche avecLangues(Set<String> langues) {
        return new PreparationFiche(bonusCulturel,favoritesVocation,ennemiVocation,rangsExperience,equipement,objetsUtiles,vertu,recompense,langues,monture);
    }
    public PreparationFiche avecMonture(ChoixMonture choix) {
        return new PreparationFiche(bonusCulturel,favoritesVocation,ennemiVocation,rangsExperience,equipement,objetsUtiles,vertu,recompense,languesSupplementaires,choix);
    }

}
