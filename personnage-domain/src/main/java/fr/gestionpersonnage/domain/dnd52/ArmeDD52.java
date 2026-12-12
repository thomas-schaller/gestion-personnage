package fr.gestionpersonnage.domain.dnd52;

public record ArmeDD52(String identifiant, String nom, String categorie, boolean distance,
        boolean finesse, boolean legere, String botte, ProfilArmeDD52 profil) { }
