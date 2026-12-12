package fr.gestionpersonnage.domain.dnd52.creation;

/** Prix et quantités figés à la finalisation ; la quantité désigne des lots. */
public record LigneAchatDD52(String identifiant, String nom, int quantite, int quantiteParLot,
        long prixUnitaireCuivre, long totalCuivre) { }
