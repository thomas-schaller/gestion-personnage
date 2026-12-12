package fr.gestionpersonnage.application.creation;

import fr.gestionpersonnage.application.RegistreSystemes;
import fr.gestionpersonnage.domain.Systeme;
import fr.gestionpersonnage.domain.creation.FabriqueCreationPersonnage;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Sélection des fabriques injectées ; aucune construction propre à un jeu ici. */
public final class RegistreFabriquesCreations {
    private final Map<String, FabriqueCreationPersonnage> fabriques;
    private final RegistreSystemes systemes;

    public RegistreFabriquesCreations(List<FabriqueCreationPersonnage> fabriques, RegistreSystemes systemes) {
        var index = new HashMap<String, FabriqueCreationPersonnage>();
        for (var fabrique : fabriques) {
            String identifiant = fabrique.systeme().identifiant();
            systemes.pourIdentifiant(identifiant);
            if (index.putIfAbsent(identifiant, fabrique) != null) {
                throw new IllegalArgumentException("Plusieurs fabriques pour le système " + identifiant);
            }
        }
        for (var systeme : systemes.tous()) {
            if (!index.containsKey(systeme.identifiant())) {
                throw new IllegalArgumentException("Fabrique manquante pour " + systeme.identifiant());
            }
        }
        this.fabriques = Map.copyOf(index);
        this.systemes = systemes;
    }

    public FabriqueCreationPersonnage pourSysteme(Systeme systeme) {
        require(systeme != null, "Le système de règles est obligatoire.");
        return fabriques.get(systemes.pourIdentifiant(systeme.identifiant()).identifiant());
    }
}
