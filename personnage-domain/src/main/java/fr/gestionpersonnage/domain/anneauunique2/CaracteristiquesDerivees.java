package fr.gestionpersonnage.domain.anneauunique2;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Valeurs de base issues de la culture et des attributs, avant vertus et équipement. */
public record CaracteristiquesDerivees(int enduranceMax, int espoirMax, int paradeDeBase) {
    public CaracteristiquesDerivees {
        require(enduranceMax > 0 && espoirMax > 0 && paradeDeBase >= 0,
                "Les maxima d'Endurance et d'Espoir doivent être positifs et la Parade positive ou nulle.");
    }

}
