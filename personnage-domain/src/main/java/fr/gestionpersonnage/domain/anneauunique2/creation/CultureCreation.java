package fr.gestionpersonnage.domain.anneauunique2.creation;

import java.util.Objects;

import fr.gestionpersonnage.domain.anneauunique2.Attributs;
import fr.gestionpersonnage.domain.anneauunique2.CaracteristiquesDerivees;
import fr.gestionpersonnage.domain.anneauunique2.Culture;

import java.util.List;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Configuration de création d'une culture ; l'identifiant sert au catalogue et aux sauvegardes. */
public record CultureCreation(String identifiant, Culture culture, int enduranceBase, int espoirBase,
                              int paradeBase, List<Attributs> presets, ReglesCulturelles reglesCulturelles) {
    public CultureCreation {
        require(identifiant != null && identifiant.matches("[A-Z][A-Z0-9_]*"), "L'identifiant de culture est obligatoire.");
        require(culture != null, "La culture est obligatoire.");
        require(enduranceBase > 0 && espoirBase > 0 && paradeBase >= 0, "Les bases culturelles doivent être valides.");
        require(presets != null && !presets.isEmpty() && presets.stream().allMatch(Objects::nonNull),
                "Au moins un profil d'attributs doit être proposé.");
        require(reglesCulturelles != null, "Les règles culturelles sont obligatoires.");
        presets = List.copyOf(presets);
    }

    public CaracteristiquesDerivees calculerCaracteristiques(Attributs attributs) {
        require(attributs != null, "Les attributs sont obligatoires pour calculer les caractéristiques dérivées.");
        return new CaracteristiquesDerivees(attributs.corps() + enduranceBase,
                attributs.coeur() + espoirBase, attributs.esprit() + paradeBase);
    }
}
