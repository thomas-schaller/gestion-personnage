package fr.gestionpersonnage.adapter.in.rest.creation.decouverte;
import fr.gestionpersonnage.adapter.in.rest.creation.ControleurCreationsPersonnages;
import fr.gestionpersonnage.adapter.in.rest.dd52.ControleurFichesDD52;
import fr.gestionpersonnage.adapter.in.rest.dd52.creation.ControleurPreparationDD52;
import fr.gestionpersonnage.domain.Systeme;
import fr.gestionpersonnage.domain.dnd52.FabriqueSystemeDD52e;
import fr.gestionpersonnage.domain.dnd52.creation.PreparationFicheDD52;
import java.util.*;
import org.springframework.stereotype.Component;
import static fr.gestionpersonnage.adapter.in.rest.creation.decouverte.RoutesActions.action;

@Component
public final class ActionsCreationDD52 implements FournisseurActionsCreation {
    public Systeme systeme() { return FabriqueSystemeDD52e.INSTANCE.getSysteme(); }
    public List<DefinitionAction> actions() {
        var c=ControleurCreationsPersonnages.class;
        return List.of(
            action("set-identity","Nommer le personnage",c,"rename","NOM").decision("name"),
            action("choose-class","Choisir une classe",c,"classeDD52","CLASSE").catalogue("characterClass","/classDefinitions"),
            action("choose-background","Choisir un historique",c,"historiqueDD52","HISTORIQUE").catalogue("background","/backgroundDefinitions"),
            action("choose-species","Choisir une espèce",c,"especeDD52","ESPECE").catalogue("species","/speciesDefinitions"),
            action("set-attributes","Répartir les caractéristiques",c,"attributes","GENERER_VALEURS","ATTRIBUER_VALEURS","AJUSTER_VALEURS").decision("dnd"),
            action("roll-attributes","Tirer les caractéristiques",c,"tirerCaracteristiquesDD52","GENERER_VALEURS"),
            action("choose-origin-proficiencies","Maîtrises et don",ControleurPreparationDD52.class,"maitrisesOrigines","MAITRISES_ORIGINES").champs("version","competencesClasse","preparation").structure("preparation",PreparationFicheDD52.class),
            action("choose-starting-equipment","Équipement de départ",ControleurPreparationDD52.class,"equipementOrigines","EQUIPEMENT_ORIGINES").champs("version","equipementHistorique","preparation").structure("preparation",PreparationFicheDD52.class),
            action("choose-skills","Choisir les compétences de classe",c,"choixDD52").decision("competencesClasse"),
            action("choose-languages","Choisir les langues",c,"choixDD52","LANGUES").decision("langues"),
            action("choose-background-equipment","Choisir l'équipement d'historique",c,"choixDD52").decision("equipementHistorique"),
            action("save-preparation","Sauvegarder la préparation",ControleurPreparationDD52.class,"sauvegarder",
                "HERITAGE_ESPECE","TAILLE","CHOIX_ESPECE","PASSE_PRESENT","APPARENCE_PERSONNALITE","ALIGNEMENT","AFFINER_PERSONNALITE",
                "APTITUDES_CLASSE","SORTS_DEPART","EQUIPEMENT_CLASSE","CLASSE_ARMURE","ARMES_DEPART","AGE","GENRE").decision("preparation").structure("preparation",PreparationFicheDD52.class),
            action("validate-core","Valider le noyau",c,"validateCore"),
            action("finalize","Finaliser le personnage",ControleurFichesDD52.class,"finaliser","VERIFICATION_FINALE"));
    }
    public DefinitionAction lectureFiche() { return action("sheet","Lire la fiche",ControleurFichesDD52.class,"trouver"); }
}
