package fr.gestionpersonnage.domain;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Description d'un système de jeu ; il possède un identifiant et un nom. */
public record Systeme(String identifiant, String nom) {
    public Systeme {
        require(identifiant != null && !identifiant.isBlank(), "L'identifiant du système de règles est obligatoire.");
        require(nom != null && !nom.isBlank(), "Le nom du système de règles est obligatoire.");
    }
}
