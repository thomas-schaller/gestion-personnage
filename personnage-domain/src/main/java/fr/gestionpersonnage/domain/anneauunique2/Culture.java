package fr.gestionpersonnage.domain.anneauunique2;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Culture du personnage, indépendante des règles de création. */
public record Culture (String nom) {
    public Culture {
        require(nom != null && !nom.isBlank(), "Le nom de la culture ne peut pas être vide.");
    }



}
