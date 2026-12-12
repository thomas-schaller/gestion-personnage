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
