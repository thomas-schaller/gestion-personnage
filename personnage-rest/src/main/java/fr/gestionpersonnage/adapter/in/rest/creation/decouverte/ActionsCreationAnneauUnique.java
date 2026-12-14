package fr.gestionpersonnage.adapter.in.rest.creation.decouverte;
import fr.gestionpersonnage.adapter.in.rest.creation.ControleurCreationsPersonnages;
import fr.gestionpersonnage.domain.Systeme;
import fr.gestionpersonnage.domain.anneauunique2.FabriqueSysteme;
import java.util.*;
import org.springframework.stereotype.Component;
import static fr.gestionpersonnage.adapter.in.rest.creation.decouverte.RoutesActions.action;

@Component
public final class ActionsCreationAnneauUnique implements FournisseurActionsCreation {
    public Systeme systeme() { return FabriqueSysteme.INSTANCE.getSysteme(); }
    public List<DefinitionAction> actions() {
        var c=ControleurCreationsPersonnages.class;
        return List.of(
            action("set-identity","Nommer le personnage",c,"rename").decision("name"),
            action("choose-culture","Choisir une culture",c,"cultureAnneauUnique","CULTURE").catalogue("culture","/nomsCultures"),
            action("set-attributes","Choisir un profil d'attributs",c,"attributes","ATTRIBUTS").decision("oneRingAttributeSet"),
            action("choose-skills","Choisir les compétences culturelles",c,"competencesAnneauUnique","RANGS_COMPETENCES").champs("version","favorite","primaryCombat","secondaryCombat"),
            action("choose-features","Choisir les particularités",c,"particularitesAnneauUnique","PARTICULARITES").decision("features"),
            action("set-age","Renseigner l'âge",c,"ageAnneauUnique","NOM_AGE").decision("age"),
            action("choose-calling","Choisir une vocation",c,"vocationAnneauUnique","VOCATION").decision("calling"),
            action("choose-cultural-benefit","Choisir le bonus culturel",c,"preparationAnneauUnique","AVANTAGE_CULTUREL").decision("avantage"),
            action("choose-calling-skills","Choisir les aptitudes de vocation",c,"preparationAnneauUnique","APTITUDES_VOCATION").decision("vocation"),
            action("choose-experience","Dépenser l'expérience initiale",c,"preparationAnneauUnique","EXPERIENCE_ACQUISE").decision("experience"),
            action("choose-equipment","Choisir l'équipement",c,"preparationAnneauUnique","EQUIPEMENT_DEPART").decision("equipement"),
            action("choose-virtue","Choisir une vertu",c,"preparationAnneauUnique","VERTU").decision("vertu"),
            action("choose-reward","Choisir une récompense",c,"preparationAnneauUnique","RECOMPENSE").decision("recompense"),
            action("choose-mount","Choisir une monture",c,"preparationAnneauUnique","MONTURE").decision("monture"),
            action("choose-languages","Choisir les langues supplémentaires",c,"preparationAnneauUnique","LANGUES_OPTIONNELLES").decision("langues"),
            action("validate-core","Valider le noyau",c,"validateCore"),
            action("finalize","Finaliser le personnage",c,"finaliserAnneauUnique","FINALISER"));
    }
    public DefinitionAction lectureFiche() { return action("sheet","Lire la fiche",ControleurCreationsPersonnages.class,"ficheAnneauUnique"); }
}
