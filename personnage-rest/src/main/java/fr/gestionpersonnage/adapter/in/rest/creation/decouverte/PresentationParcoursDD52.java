package fr.gestionpersonnage.adapter.in.rest.creation.decouverte;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.gestionpersonnage.domain.creation.CreationPersonnage;
import fr.gestionpersonnage.domain.dnd52.creation.*;
import java.util.*;

/** Le service publie le découpage des formulaires et les acquis ; le client les présente. */
public final class PresentationParcoursDD52 {
    private PresentationParcoursDD52() { }
    public record Fait(String label, List<String> values) { }
    public record Section(String id, String title, List<String> fields, List<Fait> facts) { }
    public static List<String> champs(String etape) {
        return switch(etape) {
            case "HERITAGE_ESPECE" -> List.of("preparation.heritage");
            case "TAILLE" -> List.of("preparation.identite.taille");
            case "CHOIX_ESPECE" -> List.of("preparation.capacites.competencesEspece", "preparation.dons");
            case "PASSE_PRESENT" -> List.of("preparation.identite.passe", "preparation.identite.present");
            case "APPARENCE_PERSONNALITE", "AFFINER_PERSONNALITE" -> List.of("preparation.identite.apparence", "preparation.identite.personnalite");
            case "ALIGNEMENT" -> List.of("preparation.identite.alignement");
            case "APTITUDES_CLASSE" -> List.of("preparation.capacites.ordre", "preparation.capacites.styleCombat", "preparation.capacites.invocation", "preparation.capacites.bottesArmes", "preparation.capacites.langueRoublard");
            case "SORTS_DEPART" -> List.of("preparation.sorts");
            case "EQUIPEMENT_CLASSE" -> List.of("preparation.armurePortee", "preparation.bouclierEquipe", "preparation.achats");
            case "CLASSE_ARMURE" -> List.of("preparation.armurePortee", "preparation.bouclierEquipe");
            case "ARMES_DEPART" -> List.of("preparation.achats");
            case "AGE" -> List.of("preparation.identite.age");
            case "GENRE" -> List.of("preparation.identite.genre");
            default -> List.of();
        };
    }
    private static Fait fait(String label, Collection<String> valeurs) { return new Fait(label,List.copyOf(valeurs)); }
    public static ObjectNode enrichir(String action, ObjectNode schema, CreationPersonnage creation, ObjectMapper json) {
        if (!Set.of("choose-origin-proficiencies", "choose-starting-equipment").contains(action)) return schema;
        var d = creation instanceof CreationPersonnageDD52 c ? c.donnees() : DonneesCreationDD52.vide();
        var classe = d.classe(); var historique = d.historique();
        String nomClasse = classe == null ? "Classe" : classe.nom(), nomHistorique = historique == null ? "Historique" : historique.nom();
        var sections = new ArrayList<Section>();
        if (action.equals("choose-origin-proficiencies")) {
            var faitsHistorique = new ArrayList<Fait>();
            if (historique != null) {
                faitsHistorique.add(fait("Compétences acquises",historique.configuration().competencesMaitrisees()));
                faitsHistorique.add(fait("Outils acquis",historique.configuration().outilsMaitrises()));
                faitsHistorique.add(fait("Don",List.of(historique.configuration().donOrigine())));
            }
            sections.add(new Section("historique","Historique — "+nomHistorique,List.of("preparation.dons","preparation.capacites.outilsHistorique"),faitsHistorique));
            sections.add(new Section("classe","Classe — "+nomClasse,List.of("competencesClasse","preparation.capacites.outilsClasse"),classe == null ? List.of() : List.of(fait("Outils acquis",classe.configuration().outilsMaitrises()))));
            // Le champ reste publié pour validation même avant le choix de la classe.
            if (classe == null || classe.configuration().profilCapacites().nombreExpertises() > 0)
                sections.add(new Section("aptitudes","Aptitudes de classe — Expertise",List.of("preparation.capacites.expertises"),List.of()));
            var chemins = new ArrayList<>(sections.stream().flatMap(s->s.fields().stream()).toList()); chemins.add("version");
            // Garder le champ pour les classes n'accordant aucune expertise (liste vide).
            chemins.add("preparation.capacites.expertises");
            schema = restreindre(schema, chemins);
            ((ObjectNode)schema.at("/properties/preparation/properties/dons")).put("x-single-item",true);
        } else {
            sections.add(new Section("historique","Équipement de l’historique — "+nomHistorique,List.of("equipementHistorique","preparation.outilEquipementHistorique"),List.of()));
            sections.add(new Section("classe","Équipement de la classe — "+nomClasse,List.of("preparation.equipementClasse","preparation.outilEquipementClasse"),List.of()));
            var chemins = new ArrayList<>(sections.stream().flatMap(s->s.fields().stream()).toList()); chemins.add("version");
            schema = restreindre(schema,chemins);
            for(String nom:List.of("outilEquipementClasse","outilEquipementHistorique")) ((ObjectNode)schema.at("/properties/preparation/properties/"+nom)).put("x-clear-when-hidden",true);
        }
        schema.set("x-sections",json.valueToTree(sections));
        return schema;
    }
    private static ObjectNode restreindre(ObjectNode schema, List<String> chemins) {
        var copie = schema.deepCopy(); var proprietes = (ObjectNode)copie.path("properties");
        var noms = new ArrayList<String>(); proprietes.fieldNames().forEachRemaining(noms::add);
        for (String nom:noms) if (!chemins.contains(nom)) {
            var suite = chemins.stream().filter(c->c.startsWith(nom+".")).map(c->c.substring(nom.length()+1)).toList();
            if(suite.isEmpty()) proprietes.remove(nom); else proprietes.set(nom,restreindre((ObjectNode)proprietes.get(nom),suite));
        }
        if(copie.path("required").isArray()) {
            var requis = copie.putArray("required");
            schema.path("required").forEach(n->{ if(proprietes.has(n.asText())) requis.add(n.asText()); });
        }
        return copie;
    }
}
