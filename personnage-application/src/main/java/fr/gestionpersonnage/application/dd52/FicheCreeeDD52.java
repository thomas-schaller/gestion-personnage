package fr.gestionpersonnage.application.dd52;

import fr.gestionpersonnage.domain.dnd52.*;
import java.util.*;

/** Cliché initial immuable ; la reconstitution produit une fiche mutable indépendante. */
public record FicheCreeeDD52(UUID id, String nom, int age, ClassePersonnageDD52 classe, int niveau, int experience, Set<String> formationsArmures, HistoriqueDD52 historique, EspeceDD52 espece, Set<String> dons, Set<String> maitrises, List<String> equipement, Set<String> langues, String passe, String present, Map<CaracteristiqueDD52, Integer> caracteristiques, String apparence, String personnalite, String alignement, Set<String> aptitudesClasse, Map<CaracteristiqueDD52, Integer> jetsSauvegarde, Map<String, Integer> bonusCompetences, int perceptionPassive, int pointsVie, int deVie, int initiative, int classeArmure, List<String> armes, List<String> sorts, String genre, MecaniqueFicheDD52 mecanique) {
    public FicheCreeeDD52 {
        formationsArmures = Set.copyOf(formationsArmures);
        dons = Set.copyOf(dons);
        maitrises = Set.copyOf(maitrises);
        equipement = List.copyOf(equipement);
        langues = Set.copyOf(langues);
        caracteristiques = Map.copyOf(caracteristiques);
        aptitudesClasse = Set.copyOf(aptitudesClasse);
        jetsSauvegarde = Map.copyOf(jetsSauvegarde);
        bonusCompetences = Map.copyOf(bonusCompetences);
        armes = List.copyOf(armes);
        sorts = List.copyOf(sorts);
    }
    public static FicheCreeeDD52 depuis(FichePersonnageDD52 fiche) {
        return new FicheCreeeDD52(fiche.id(), fiche.nom(), fiche.getAge(), fiche.classe(), fiche.niveau(), fiche.experience(), fiche.formationsArmures(), fiche.historique(), fiche.espece(), fiche.dons(), fiche.maitrises(), fiche.equipement(), fiche.langues(), fiche.passe(), fiche.present(), fiche.caracteristiques(), fiche.apparence(), fiche.personnalite(), fiche.alignement(), fiche.aptitudesClasse(), fiche.jetsSauvegarde(), fiche.bonusCompetences(), fiche.perceptionPassive(), fiche.pointsVie(), fiche.deVie(), fiche.initiative(), fiche.classeArmure(), fiche.armes(), fiche.sorts(), fiche.genre(), fiche.mecanique());
    }
    public FichePersonnageDD52 fiche() {
        var fiche = new FichePersonnageDD52(id, nom, age, classe, niveau, experience, formationsArmures, historique, espece, dons, maitrises, equipement, langues, passe, present, caracteristiques, apparence, personnalite, alignement, aptitudesClasse, jetsSauvegarde, bonusCompetences, perceptionPassive, pointsVie, deVie, initiative, classeArmure, armes, sorts, genre);
        fiche.initialiserMecanique(mecanique); return fiche;
    }
}
