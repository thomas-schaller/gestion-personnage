package fr.gestionpersonnage.domain.dnd52.creation;

import java.util.List;
import java.util.Set;

/** Dons d'origine de niveau 1 et maîtrises à choisir à la création. */
public final class CatalogueDonsOrigineDD52 {
    public static final List<String> IDENTIFIANTS = List.of("VIGILANT", "ATTAQUANT_SAUVAGE", "DOUE",
            "INITIE_A_LA_MAGIE_CLERC", "INITIE_A_LA_MAGIE_DRUIDE", "INITIE_A_LA_MAGIE_MAGICIEN",
            "FACONNEUR", "MUSICIEN", "ROBUSTE", "GUERISSEUR", "BAGARREUR_DE_TAVERNE", "CHANCEUX");
    // Le Façonneur choisit dans la table Fabrication rapide, pas parmi tous les outils d'artisan.
    public static final Set<String> OUTILS_FACONNEUR = Set.of("OUTILS_DE_CHARPENTIER", "OUTILS_DE_TRAVAIL_DU_CUIR",
            "OUTILS_DE_MACON", "OUTILS_DE_POTIER", "OUTILS_DE_FORGERON", "OUTILS_DE_BRICOLEUR",
            "OUTILS_DE_TISSERAND", "OUTILS_DE_SCULPTEUR_SUR_BOIS");
    private CatalogueDonsOrigineDD52() { }

    public static Set<String> outilsProposes(String don) {
        return switch (don) {
            case "FACONNEUR" -> OUTILS_FACONNEUR;
            case "MUSICIEN" -> CatalogueOutilsDD52.CATEGORIES.get("INSTRUMENTS_DE_MUSIQUE");
            default -> Set.of();
        };
    }
}
