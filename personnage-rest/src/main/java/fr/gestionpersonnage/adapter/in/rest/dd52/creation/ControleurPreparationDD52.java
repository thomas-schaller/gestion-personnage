package fr.gestionpersonnage.adapter.in.rest.dd52.creation;

import java.io.IOException;
import fr.gestionpersonnage.adapter.in.rest.creation.decouverte.DecouverteCreation;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.gestionpersonnage.adapter.in.rest.creation.ReponseCreationPersonnage;
import fr.gestionpersonnage.application.creation.*;
import fr.gestionpersonnage.domain.ViolationRegles;
import fr.gestionpersonnage.domain.dnd52.creation.*;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

@RestController
public final class ControleurPreparationDD52 {
    private final GestionCreationsPersonnages creations;
    private final RegistreGuidesCreation guides;
    private final ObjectMapper json;
    private final DecouverteCreation decouverte;
    public ControleurPreparationDD52(GestionCreationsPersonnages creations, RegistreGuidesCreation guides, ObjectMapper json, DecouverteCreation decouverte) {
        this.creations = creations; this.guides = guides; this.json = json; this.decouverte=decouverte;
    }
    // Jackson construit le corps des requêtes HTTP par réflexion.
    @SuppressWarnings("unused")
    public record Requete(Long version, JsonNode preparation) { }

    @PatchMapping("/api/v1/character-creations/{id}/dnd/preparation")
    public ReponseCreationPersonnage sauvegarder(@PathVariable UUID id, @RequestBody Requete requete) {
        require(requete.version() != null && requete.version() >= 0, "La version courante est obligatoire.");
        require(requete.preparation() != null && requete.preparation().isObject(), "Envoyer un objet de préparation.");
        var creation = creations.get(id);
        if (creation.version() != requete.version()) throw new ConflitVersion();
        require(creation instanceof CreationPersonnageDD52, "Cette création n'est pas une création D&D.");
        var dnd = (CreationPersonnageDD52) creation;
        JsonNode avant = dnd.donnees().preparation() == null ? json.createObjectNode() : json.valueToTree(dnd.donnees().preparation());
        final PreparationFicheDD52 preparation;
        try {
            var lecteur = json.readerFor(PreparationFicheDD52.class).with(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
            lecteur.readValue(requete.preparation()); // vérifier aussi les champs inconnus envoyés avec null
            preparation = lecteur.readValue(fusionner(avant, requete.preparation()));
        } catch (IOException e) {
            throw new ViolationRegles("Préparation invalide : vérifier les champs et leurs types.");
        }
        var resultat = creations.applyDndChoice(id, requete.version(), new ChoixPreparationPartielleDD52(preparation));
        return decouverte.creation(resultat, guides.pourSysteme(resultat.system()));
    }

    public record RequeteMaitrises(Long version, ChoixCompetencesClasseDD52 competencesClasse, JsonNode preparation) { }
    public record RequeteEquipement(Long version, ChoixEquipementHistoriqueDD52 equipementHistorique, JsonNode preparation) { }
    @PutMapping("/api/v1/character-creations/{id}/dnd/origin-proficiencies")
    public ReponseCreationPersonnage maitrisesOrigines(@PathVariable UUID id, @RequestBody RequeteMaitrises requete) {
        var creation = creationCourante(id, requete.version());
        require(requete.competencesClasse() != null, "Renseigner les compétences de classe.");
        var preparation = partie(creation, requete.preparation(), "dons", "capacites.outilsClasse", "capacites.outilsHistorique", "capacites.expertises");
        var resultat = creations.applyDndChoice(id, requete.version(), new ChoixMaitrisesOriginesDD52(requete.competencesClasse().competences(), preparation));
        return decouverte.creation(resultat, guides.pourSysteme(resultat.system()));
    }
    @PutMapping("/api/v1/character-creations/{id}/dnd/starting-equipment")
    public ReponseCreationPersonnage equipementOrigines(@PathVariable UUID id, @RequestBody RequeteEquipement requete) {
        var creation = creationCourante(id, requete.version());
        require(requete.equipementHistorique() != null, "Renseigner l'équipement d'historique.");
        var preparation = partie(creation, requete.preparation(), "equipementClasse", "outilEquipementClasse", "outilEquipementHistorique");
        var resultat = creations.applyDndChoice(id, requete.version(), new ChoixEquipementOriginesDD52(requete.equipementHistorique().option(), preparation));
        return decouverte.creation(resultat, guides.pourSysteme(resultat.system()));
    }
    private CreationPersonnageDD52 creationCourante(UUID id, Long version) {
        require(version != null && version >= 0, "La version courante est obligatoire.");
        var creation = creations.get(id);
        if (creation.version() != version) throw new ConflitVersion();
        require(creation instanceof CreationPersonnageDD52, "Cette création n'est pas une création D&D.");
        return (CreationPersonnageDD52) creation;
    }
    private PreparationFicheDD52 partie(CreationPersonnageDD52 creation, JsonNode changements, String... chemins) {
        require(changements != null && changements.isObject(), "Envoyer un objet de préparation.");
        verifierPartie(changements, java.util.List.of(chemins));
        try {
            JsonNode avant = creation.donnees().preparation() == null ? json.createObjectNode() : json.valueToTree(creation.donnees().preparation());
            return json.readerFor(PreparationFicheDD52.class).with(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).readValue(fusionner(avant, changements));
        } catch (IOException e) { throw new ViolationRegles("Préparation invalide : vérifier les champs et leurs types."); }
    }
    private void verifierPartie(JsonNode valeur, java.util.List<String> chemins) {
        require(valeur.isObject(), "Envoyer un objet pour cette rubrique.");
        valeur.properties().forEach(e -> {
            if (!chemins.contains(e.getKey())) {
                var suite = chemins.stream().filter(c -> c.startsWith(e.getKey() + ".")).map(c -> c.substring(e.getKey().length() + 1)).toList();
                require(!suite.isEmpty(), "Champ non modifiable dans cette étape : " + e.getKey());
                verifierPartie(e.getValue(), suite);
            }
        });
    }
    /** Fusion JSON : objet récursif, liste remplacée, null efface le champ. */
    private ObjectNode fusionner(JsonNode avant, JsonNode modifications) {
        ObjectNode resultat = avant != null && avant.isObject() ? ((ObjectNode) avant).deepCopy() : json.createObjectNode();
        modifications.properties().forEach(e -> {
            if (e.getValue().isNull()) resultat.remove(e.getKey());
            else if (e.getValue().isObject()) resultat.set(e.getKey(), fusionner(resultat.get(e.getKey()), e.getValue()));
            else resultat.set(e.getKey(), e.getValue().deepCopy());
        });
        return resultat;
    }
}
