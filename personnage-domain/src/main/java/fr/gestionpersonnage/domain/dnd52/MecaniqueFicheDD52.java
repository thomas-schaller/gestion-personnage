package fr.gestionpersonnage.domain.dnd52;

import java.util.*;
import fr.gestionpersonnage.domain.dnd52.creation.LigneAchatDD52;

/** Valeurs et effets acquis lors de la finalisation, conservés dans le cliché de la fiche. */
public record MecaniqueFicheDD52(String armurePortee, boolean bouclierEquipe, String taille, String typeCreature, int vitessePieds,
        int visionDansLeNoirPieds, Set<String> resistances, Set<String> avantagesSauvegarde,
        Set<String> maitrisesArmes, Set<String> outils, Set<String> expertises,
        Map<String,String> bottesArmes, int bonusMaitrise, List<AttaqueDD52> attaques, int piecesOr, int pointsVieMaximum,
        List<SourceMagieDD52> magie, Map<String,ReserveDD52> reserves, List<EffetCapaciteDD52> effets, HeritageEspeceDD52 heritage, Long soldeCuivre, List<LigneAchatDD52> achats) {
    public MecaniqueFicheDD52(String armurePortee, boolean bouclierEquipe, String taille, String typeCreature, int vitessePieds,
            int visionDansLeNoirPieds, Set<String> resistances, Set<String> avantagesSauvegarde,
            Set<String> maitrisesArmes, Set<String> outils, Set<String> expertises,
            Map<String,String> bottesArmes, int bonusMaitrise, List<AttaqueDD52> attaques, int piecesOr, int pointsVieMaximum,
            List<SourceMagieDD52> magie, Map<String,ReserveDD52> reserves, List<EffetCapaciteDD52> effets, HeritageEspeceDD52 heritage) {
        this(armurePortee,bouclierEquipe,taille,typeCreature,vitessePieds,visionDansLeNoirPieds,resistances,avantagesSauvegarde,
                maitrisesArmes,outils,expertises,bottesArmes,bonusMaitrise,attaques,piecesOr,pointsVieMaximum,magie,reserves,effets,heritage,null,List.of());
    }
    public MecaniqueFicheDD52 {
        soldeCuivre = soldeCuivre == null ? (long) piecesOr * 100 : soldeCuivre;
        fr.gestionpersonnage.domain.ViolationRegles.require(soldeCuivre >= 0 && piecesOr == soldeCuivre / 100, "Solde monétaire incohérent.");
        achats = achats == null ? List.of() : List.copyOf(achats);
        resistances = Set.copyOf(resistances); avantagesSauvegarde = Set.copyOf(avantagesSauvegarde);
        maitrisesArmes = Set.copyOf(maitrisesArmes); outils = Set.copyOf(outils); expertises = Set.copyOf(expertises);
        bottesArmes = Map.copyOf(bottesArmes); attaques = List.copyOf(attaques); magie = List.copyOf(magie); reserves = Map.copyOf(reserves); effets = List.copyOf(effets);
    }
}
