package fr.gestionpersonnage.domain.dnd52.creation;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Le client sélectionne uniquement l'article et le nombre de lots ; jamais le prix. */
public record AchatEquipementDD52(String identifiant, int quantite) {
    public AchatEquipementDD52 { require(identifiant != null && !identifiant.isBlank() && quantite > 0, "Article et quantité positive obligatoires."); }
}
