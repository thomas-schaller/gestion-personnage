package fr.gestionpersonnage.adapter.out.persistence.anneauuniquev2;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.gestionpersonnage.domain.anneauunique2.TraductionsAnneauUnique;
import java.util.*;

/** Conversion ciblée des libellés historiques ; les valeurs acquises de l'équipement restent figées. */
public final class FormatSauvegardeAnneauUnique {
    private FormatSauvegardeAnneauUnique() { }
    private static final Map<String,String> NOMS_EQUIPEMENT=Map.ofEntries(
        Map.entry("Dagger","Dague"),Map.entry("Cudgel","Matraque"),Map.entry("Club","Gourdin"),
        Map.entry("Short sword","Épée courte"),Map.entry("Short Sword","Épée courte"),Map.entry("Sword","Épée"),Map.entry("Long Sword","Épée longue"),
        Map.entry("Short Spear","Lance courte"),Map.entry("Spear","Lance"),Map.entry("Great Spear","Grande lance"),
        Map.entry("Axe","Hache"),Map.entry("Long-hafted Axe","Hache à long manche"),Map.entry("Great Axe","Grande hache"),Map.entry("Mattock","Pioche"),
        Map.entry("Bow","Arc"),Map.entry("Great Bow","Grand arc"),Map.entry("Leather Shirt","Chemise de cuir"),Map.entry("Leather Corslet","Corselet de cuir"),
        Map.entry("Mail-shirt","Chemise de mailles"),Map.entry("Coat of Mail","Cotte de mailles"),Map.entry("Helm","Casque"),
        Map.entry("Buckler","Rondelle"),Map.entry("Shield","Bouclier"),Map.entry("Great Shield","Grand bouclier"));
    public static String ecrire(ObjectMapper json,Object valeur) throws JsonProcessingException {
        ObjectNode racine=json.valueToTree(valeur); racine.put("versionLibelles",1); return json.writeValueAsString(racine);
    }
    public static <T> T lire(ObjectMapper json,String valeur,Class<T> type) throws JsonProcessingException {
        var racine=json.readTree(valeur);
        if(racine instanceof ObjectNode objet) {
            var version=objet.remove("versionLibelles");
            if(version!=null && (!version.isIntegralNumber() || !version.canConvertToInt() || version.intValue()!=1)) throw new IllegalStateException("Version de libellés Anneau Unique inconnue.");
            if(version==null) racine=convertir(json,racine,"");
        }
        return json.treeToValue(racine,type);
    }
    private static String nomEquipement(String nom) {
        return NOMS_EQUIPEMENT.entrySet().stream().filter(e -> e.getKey().equalsIgnoreCase(nom))
                .map(Map.Entry::getValue).findFirst().orElse(nom);
    }
    private static JsonNode convertir(ObjectMapper json,JsonNode valeur,String champ) {
        if(valeur.isObject()) {
            var resultat=json.createObjectNode();
            valeur.properties().forEach(e->{
                if(e.getKey().equals("nom") && Set.of("armes","armure","casque","bouclier").contains(champ) && e.getValue().isTextual())
                    resultat.put("nom",nomEquipement(e.getValue().textValue()));
                else resultat.set(e.getKey(),convertir(json,e.getValue(),e.getKey()));
            }); return resultat;
        }
        if(valeur.isArray()) { var resultat=json.createArrayNode(); valeur.forEach(v->resultat.add(convertir(json,v,champ))); return resultat; }
        if(valeur.isTextual() && Set.of("avantageCulturel","ennemiVocation","ennemi","particularites","particularitesProposees","voieOmbre").contains(champ))
            return json.getNodeFactory().textNode(TraductionsAnneauUnique.particularite(valeur.textValue()));
        return valeur;
    }
}
