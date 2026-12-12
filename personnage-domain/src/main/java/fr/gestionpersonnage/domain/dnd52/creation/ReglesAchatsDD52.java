package fr.gestionpersonnage.domain.dnd52.creation;

import java.util.ArrayList;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Panier recalculé depuis le budget initial, sans prix ni solde fournis par le client. */
public final class ReglesAchatsDD52 {
    private ReglesAchatsDD52() { }
    public static BilanAchatsDD52 calculer(DonneesCreationDD52 d) {
        var p = d.preparation();
        var lot = p == null || d.classe() == null ? null : d.classe().configuration().equipementsProposes().stream()
                .filter(e -> e.identifiant().equals(p.equipementClasse())).findFirst().orElse(null);
        Long budget = lot == null || d.equipementHistorique() == null ? null
                : ((long) lot.piecesOr() + d.equipementHistorique().piecesOr()) * 100;
        int reduction = p != null && p.dons().stream().anyMatch(don -> don.identifiant().equals("FACONNEUR")) ? 20 : 0;
        var lignes = new ArrayList<LigneAchatDD52>(); long depenses = 0;
        if (p != null) for (var achat : p.achats()) {
            var article = CatalogueEquipementDD52.article(achat.identifiant());
            // Arrondir une seule fois par ligne à la pièce de cuivre supérieure.
            long prix = (article.prixCuivre() * achat.quantite() * (100 - reduction) + 99) / 100;
            depenses += prix;
            lignes.add(new LigneAchatDD52(article.identifiant(), article.nom(), achat.quantite(), article.quantiteParLot(), article.prixCuivre(), prix));
        }
        return new BilanAchatsDD52(budget, depenses, budget == null ? null : budget - depenses, reduction, lignes);
    }
    public static void verifier(DonneesCreationDD52 d) {
        var bilan = calculer(d);
        require(bilan.soldeCuivre() == null || bilan.soldeCuivre() >= 0, "Le coût des achats dépasse le budget d'équipement.");
    }
}
