package fr.gestionpersonnage.adapter.in.rest.configurable;

import com.fasterxml.jackson.databind.JsonNode;
import fr.gestionpersonnage.domain.configurable.RegleConfigurable;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Contrat administratif explicite : aucune désérialisation polymorphique du domaine. */
final class ReglesDto {
    private ReglesDto() { }

    record Creation(String id, String name, Type type, Map<String, JsonNode> parameters) {
        RegleConfigurable domaine() { return regle(id, name, type, parameters); }
    }

    record Modification(Long version, String name, Type type, Map<String, JsonNode> parameters) {
        RegleConfigurable domaine(String id) { return regle(id, name, type, parameters); }
    }

    record Reponse(String id, String name, Type type, String category, Map<String, Integer> parameters, Long version) {
        static Reponse de(RegleConfigurable regle, Long version) {
            var mecanique = regle.mecanique();
            return switch (mecanique) {
                case RegleConfigurable.ValeurFixe m ->
                        reponse(regle, Type.FIXED_VALUE, Map.of("value", m.valeur()), version);
                case RegleConfigurable.GenerationDes m ->
                        reponse(regle, Type.GENERATE_DICE,
                                Map.of("faces", m.faces(), "quantity", m.quantite(), "keep", m.conserver()), version);
                case RegleConfigurable.SousSeuil m ->
                        reponse(regle, Type.ROLL_UNDER, Map.of("faces", m.faces()), version);
                case RegleConfigurable.ContreDifficulte m ->
                        reponse(regle, Type.ROLL_AGAINST_DIFFICULTY,
                                Map.of("faces", m.faces(), "defaultDifficulty", m.difficulteParDefaut()), version);
            };
        }

        private static Reponse reponse(RegleConfigurable regle, Type type, Map<String, Integer> parametres, Long version) {
            return new Reponse(regle.identifiant(), regle.nom(), type, type.category, parametres, version);
        }
    }

    /** Tous les paramètres décrits sont obligatoires et de type entier. */
    record Parametre(Integer minimum, Integer maximum, List<Integer> allowedValues) { }
    record Capacite(Type type, String category, Map<String, Parametre> parameters) { }

    enum Type {
        FIXED_VALUE("CREATION", Map.of("value", entier())),
        GENERATE_DICE("CREATION", Map.of("faces", faces(), "quantity", quantite(), "keep", quantite())),
        ROLL_UNDER("SKILL_TEST", Map.of("faces", faces())),
        ROLL_AGAINST_DIFFICULTY("ATTRIBUTE_TEST", Map.of("faces", faces(), "defaultDifficulty", entier()));

        private final String category;
        private final Map<String, Parametre> parameters;

        Type(String category, Map<String, Parametre> parameters) {
            this.category = category;
            this.parameters = parameters;
        }
    }

    static List<Capacite> capacites() {
        return Arrays.stream(Type.values()).map(t -> new Capacite(t, t.category, t.parameters)).toList();
    }

    private static RegleConfigurable regle(String id, String nom, Type type, Map<String, JsonNode> parametres) {
        require(id != null && id.matches("[A-Za-z0-9][A-Za-z0-9_-]{0,254}"), "Identifiant de règle invalide.");
        require(type != null, "Type de règle obligatoire.");
        Set<String> attendus = type.parameters.keySet();
        require(parametres != null && parametres.keySet().equals(attendus), "Paramètres attendus : " + attendus);
        var mecanique = switch (type) {
            case FIXED_VALUE -> new RegleConfigurable.ValeurFixe(valeur(parametres, "value"));
            case GENERATE_DICE -> new RegleConfigurable.GenerationDes(valeur(parametres, "faces"),
                    valeur(parametres, "quantity"), valeur(parametres, "keep"));
            case ROLL_UNDER -> new RegleConfigurable.SousSeuil(valeur(parametres, "faces"));
            case ROLL_AGAINST_DIFFICULTY -> new RegleConfigurable.ContreDifficulte(
                    valeur(parametres, "faces"), valeur(parametres, "defaultDifficulty"));
        };
        return new RegleConfigurable(id, nom, mecanique);
    }

    private static int valeur(Map<String, JsonNode> parametres, String cle) {
        var valeur = parametres.get(cle);
        require(valeur != null && valeur.isIntegralNumber() && valeur.canConvertToInt(), "Entier attendu : " + cle);
        return valeur.intValue();
    }

    private static Parametre entier() { return new Parametre(Integer.MIN_VALUE, Integer.MAX_VALUE, null); }
    private static Parametre faces() {
        return new Parametre(null, null, RegleConfigurable.facesAutorisees());
    }
    private static Parametre quantite() { return new Parametre(1, RegleConfigurable.quantiteMax(), null); }
}
