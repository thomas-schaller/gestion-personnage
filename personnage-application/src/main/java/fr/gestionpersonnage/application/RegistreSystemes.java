package fr.gestionpersonnage.application;

import fr.gestionpersonnage.domain.Systeme;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Registre ouvert : aucune liste globale de valeurs autorisées. */
public final class RegistreSystemes {
    private final Map<String, Systeme> parIdentifiant;
    private final List<Systeme> systemes;

    public RegistreSystemes(Collection<? extends Systeme> systemes) {
        var index = new LinkedHashMap<String, Systeme>();
        for (var systeme : systemes) {
            if (systeme == null || systeme.identifiant() == null
                    || !systeme.identifiant().matches("[A-Z][A-Z0-9_]{0,31}")
                    || systeme.nom() == null || systeme.nom().isBlank()) {
                throw new IllegalArgumentException("Chaque système doit déclarer un identifiant stable de 1 à 32 caractères et un nom.");
            }
            if (index.putIfAbsent(systeme.identifiant(), systeme) != null) {
                throw new IllegalArgumentException("Identifiant de système dupliqué : " + systeme.identifiant());
            }
        }
        this.parIdentifiant = Map.copyOf(index);
        this.systemes = List.copyOf(index.values());
    }

    public List<Systeme> tous() { return systemes; }

    public Systeme pourIdentifiant(String identifiant) {
        require(identifiant != null, "Le système de règles est obligatoire.");
        var systeme = parIdentifiant.get(identifiant);
        if (systeme == null) throw new SystemeInconnu(identifiant);
        return systeme;
    }
}
