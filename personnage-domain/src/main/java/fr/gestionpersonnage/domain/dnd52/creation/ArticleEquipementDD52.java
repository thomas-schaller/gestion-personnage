package fr.gestionpersonnage.domain.dnd52.creation;

import fr.gestionpersonnage.domain.dnd52.ElementCatalogueDD52;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Le prix en pièces de cuivre est celui d'un lot (par exemple vingt flèches). */
public record ArticleEquipementDD52(String identifiant, String nom, String categorie, long prixCuivre, int quantiteParLot) implements ElementCatalogueDD52 {
    public ArticleEquipementDD52 {
        ElementCatalogueDD52.verifierIdentite(identifiant, nom);
        require(prixCuivre >= 0 && quantiteParLot > 0, "Prix ou conditionnement invalide.");
    }
    public String inventaire(int lots) {
        long nombre = Math.multiplyExact((long) lots, quantiteParLot);
        return nombre == 1 ? nom : nom + " (" + nombre + ")";
    }
}
