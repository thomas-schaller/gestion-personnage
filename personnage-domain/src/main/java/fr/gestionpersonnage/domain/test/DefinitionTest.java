package fr.gestionpersonnage.domain.test;

import java.util.List;
import java.util.Map;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Contrat descriptif : le client présente les options, le domaine les valide. */
public record DefinitionTest(String id, String libelle, String categorie, List<Option> options) {
    public DefinitionTest { options = List.copyOf(options); }
    public record Choix(String valeur, String libelle) {}
    public record Option(String id, String libelle, String type, String defaut,
                         Integer minimum, Integer maximum, List<Choix> choix, boolean avancee) {
        public Option(String id, String libelle, String type, String defaut, Integer minimum, Integer maximum, List<Choix> choix) {
            this(id, libelle, type, defaut, minimum, maximum, choix, false);
        }
        public Option avecChoix(Choix... choix) {
            return new Option(id, libelle, type, defaut, minimum, maximum, List.of(choix), avancee);
        }
        public Option avanceeOption() {
            return new Option(id, libelle, type, defaut, minimum, maximum, choix, true);
        }
        public Option { choix = List.copyOf(choix); }
        public static Option entier(String id, String libelle, Integer defaut, int min, int max) {
            return new Option(id, libelle, "integer", defaut == null ? null : defaut.toString(), min, max, List.of());
        }
        public static Option selection(String id, String libelle, String defaut, Choix... choix) {
            return new Option(id, libelle, "select", defaut, null, null, List.of(choix));
        }
        public static Option booleen(String id, String libelle, boolean defaut) {
            return new Option(id, libelle, "boolean", Boolean.toString(defaut), null, null, List.of());
        }
        public String lire(Map<String,String> valeurs) {
            String valeur = valeurs.getOrDefault(id, defaut);
            if (valeur == null) return null;
            switch (type) {
                case "integer" -> {
                    if ("none".equals(valeur) && !choix.isEmpty()) return valeur;
                    int entier;
                    try { entier = Integer.parseInt(valeur); }
                    catch (NumberFormatException e) { throw new fr.gestionpersonnage.domain.ViolationRegles("Entier invalide : " + id); }
                    require(entier >= minimum && entier <= maximum, "Option hors limites : " + id);
                }
                case "select" -> require(choix.stream().anyMatch(c -> c.valeur().equals(valeur)), "Choix invalide : " + id);
                case "boolean" -> require("true".equals(valeur) || "false".equals(valeur), "Booléen invalide : " + id);
                default -> throw new IllegalStateException("Type d'option inconnu.");
            }
            return valeur;
        }
    }
    public Map<String,String> valider(Map<String,String> valeurs) {
        require(valeurs != null && valeurs.keySet().stream().allMatch(k -> options.stream().anyMatch(o -> o.id().equals(k)))
                && valeurs.values().stream().allMatch(java.util.Objects::nonNull), "Options de test inconnues ou invalides.");
        var normalisees = new java.util.LinkedHashMap<String,String>();
        for (var option : options) {
            String valeur = option.lire(valeurs);
            if (valeur != null) normalisees.put(option.id(), valeur);
        }
        return Map.copyOf(normalisees);
    }
}
