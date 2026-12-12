package fr.gestionpersonnage.application.creation;

import fr.gestionpersonnage.application.RegistreSystemes;
import fr.gestionpersonnage.domain.Systeme;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public final class RegistreGuidesCreation {
    private final Map<String, GuideCreation> guides;
    private final RegistreSystemes systemes;

    public RegistreGuidesCreation(Collection<? extends FournisseurGuideCreation> fournisseurs, RegistreSystemes systemes) {
        var index = new HashMap<String, GuideCreation>();
        for (var fournisseur : fournisseurs) {
            var guide = fournisseur.fournir();
            String identifiant = guide.system().identifiant();
            systemes.pourIdentifiant(identifiant);
            if (index.putIfAbsent(identifiant, guide) != null) {
                throw new IllegalArgumentException("Plusieurs guides pour le système " + identifiant);
            }
        }
        for (var systeme : systemes.tous()) {
            if (!index.containsKey(systeme.identifiant())) {
                throw new IllegalArgumentException("Guide manquant pour " + systeme.identifiant());
            }
        }
        this.guides = Map.copyOf(index);
        this.systemes = systemes;
    }

    public GuideCreation pourSysteme(Systeme systeme) {
        return guides.get(systemes.pourIdentifiant(systeme.identifiant()).identifiant());
    }
}
