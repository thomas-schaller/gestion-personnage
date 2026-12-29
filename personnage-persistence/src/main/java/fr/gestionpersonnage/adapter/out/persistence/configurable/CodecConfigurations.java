package fr.gestionpersonnage.adapter.out.persistence.configurable;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.gestionpersonnage.domain.configurable.ConfigurationSysteme;
import fr.gestionpersonnage.domain.configurable.RegleConfigurable;
import fr.gestionpersonnage.domain.configurable.SystemeConfigurable;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/** Format de stockage explicite, indépendant des noms de classes Java. */
final class CodecConfigurations {
    private static final int SCHEMA = 1;
    private final ObjectMapper json;

    CodecConfigurations(ObjectMapper json) {
        this.json = json.copy()
                .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES);
    }

    record RegleDocument(int schemaVersion, String identifiant, String nom, String type,
                         Integer valeur, Integer faces, Integer quantite, Integer conserver,
                         Integer difficulteParDefaut) {
        static RegleDocument de(RegleConfigurable regle) {
            var id = regle.identifiant();
            var nom = regle.nom();
            return switch (regle.mecanique()) {
                case RegleConfigurable.ValeurFixe m ->
                        new RegleDocument(SCHEMA, id, nom, "FIXED_VALUE", m.valeur(), null, null, null, null);
                case RegleConfigurable.GenerationDes m ->
                        new RegleDocument(SCHEMA, id, nom, "GENERATE_DICE", null, m.faces(), m.quantite(), m.conserver(), null);
                case RegleConfigurable.SousSeuil m ->
                        new RegleDocument(SCHEMA, id, nom, "ROLL_UNDER", null, m.faces(), null, null, null);
                case RegleConfigurable.ContreDifficulte m ->
                        new RegleDocument(SCHEMA, id, nom, "ROLL_AGAINST_DIFFICULTY", null, m.faces(), null, null, m.difficulteParDefaut());
            };
        }

        RegleConfigurable versDomaine() {
            verifierSchema(schemaVersion);
            RegleConfigurable.Mecanique mecanique = switch (type) {
                case "FIXED_VALUE" -> new RegleConfigurable.ValeurFixe(parametre(valeur));
                case "GENERATE_DICE" -> new RegleConfigurable.GenerationDes(
                        parametre(faces), parametre(quantite), parametre(conserver));
                case "ROLL_UNDER" -> new RegleConfigurable.SousSeuil(parametre(faces));
                case "ROLL_AGAINST_DIFFICULTY" -> new RegleConfigurable.ContreDifficulte(
                        parametre(faces), parametre(difficulteParDefaut));
                default -> throw new IllegalStateException("Type de règle stocké inconnu : " + type);
            };
            var regle = new RegleConfigurable(identifiant, nom, mecanique);
            if (!equals(de(regle))) throw new IllegalStateException("Paramètres de règle stockés incompatibles.");
            return regle;
        }
    }

    record ConfigurationDocument(int schemaVersion, ConfigurationSysteme configuration) { }
    record PublicationDocument(int schemaVersion, ConfigurationSysteme configuration,
                               List<RegleDocument> regles) { }
    record Publication(ConfigurationSysteme configuration, Map<String, RegleConfigurable> regles) { }

    String encoderRegle(RegleConfigurable regle) { return ecrire(RegleDocument.de(regle)); }
    RegleConfigurable decoderRegle(String texte) { return lire(texte, RegleDocument.class).versDomaine(); }

    String encoderConfiguration(ConfigurationSysteme configuration) {
        return ecrire(new ConfigurationDocument(SCHEMA, configuration));
    }

    ConfigurationSysteme decoderConfiguration(String texte) {
        var document = lire(texte, ConfigurationDocument.class);
        verifierSchema(document.schemaVersion());
        return Objects.requireNonNull(document.configuration());
    }

    String encoderPublication(SystemeConfigurable.VersionPubliee publication) {
        var regles = publication.regles().values().stream()
                .map(RegleDocument::de).sorted(java.util.Comparator.comparing(RegleDocument::identifiant)).toList();
        return ecrire(new PublicationDocument(SCHEMA, publication.configuration(), regles));
    }

    Publication decoderPublication(String texte) {
        var document = lire(texte, PublicationDocument.class);
        verifierSchema(document.schemaVersion());
        var regles = document.regles().stream().map(RegleDocument::versDomaine)
                .collect(Collectors.toUnmodifiableMap(RegleConfigurable::identifiant, r -> r));
        return new Publication(Objects.requireNonNull(document.configuration()), regles);
    }

    private static int parametre(Integer valeur) {
        if (valeur == null) throw new IllegalStateException("Paramètre de règle stocké absent.");
        return valeur;
    }

    private static void verifierSchema(int version) {
        if (version != SCHEMA) throw new IllegalStateException("Version de schéma inconnue : " + version);
    }

    private String ecrire(Object document) {
        try {
            return json.writeValueAsString(document);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Impossible de sérialiser la configuration.", e);
        }
    }

    private <T> T lire(String texte, Class<T> type) {
        try {
            return json.readValue(texte, type);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Impossible de relire la configuration.", e);
        }
    }
}
