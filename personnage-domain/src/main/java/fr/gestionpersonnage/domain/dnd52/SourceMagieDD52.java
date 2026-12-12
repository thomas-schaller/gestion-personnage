package fr.gestionpersonnage.domain.dnd52;

import java.util.Set;

/** Les DD et attaques restent propres à la source, même si deux sources accordent le même sort. */
public record SourceMagieDD52(String identifiant, CaracteristiqueDD52 caracteristique,
        int difficulteSauvegarde, int bonusAttaque, Set<String> toursDeMagie,
        Set<String> prepares, Set<String> grimoire, String reserveGratuite, String nom) {
    public SourceMagieDD52(String identifiant, CaracteristiqueDD52 caracteristique,
            int difficulteSauvegarde, int bonusAttaque, Set<String> toursDeMagie,
            Set<String> prepares, Set<String> grimoire, String reserveGratuite) {
        this(identifiant,caracteristique,difficulteSauvegarde,bonusAttaque,toursDeMagie,prepares,grimoire,reserveGratuite,null);
    }
    public SourceMagieDD52 {
        nom = nom == null ? TraductionsReglesDD52.nomSource(identifiant) : nom;
        toursDeMagie = Set.copyOf(toursDeMagie); prepares = Set.copyOf(prepares); grimoire = Set.copyOf(grimoire);
    }
}
