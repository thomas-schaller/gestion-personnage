package fr.gestionpersonnage.domain.dnd52.creation;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

public final class CatalogueOutilsDD52 {
    public static final Map<String,Set<String>> CATEGORIES = Map.of(
        "OUTILS_D_ARTISAN", Set.of("MATERIEL_D_ALCHIMISTE", "MATERIEL_DE_BRASSEUR", "MATERIEL_DE_CALLIGRAPHE", "OUTILS_DE_CHARPENTIER", "OUTILS_DE_CARTOGRAPHE", "OUTILS_DE_CORDONNIER", "USTENSILES_DE_CUISINIER", "OUTILS_DE_SOUFFLEUR_DE_VERRE", "OUTILS_DE_JOAILLIER", "OUTILS_DE_TRAVAIL_DU_CUIR", "OUTILS_DE_MACON", "MATERIEL_DE_PEINTRE", "OUTILS_DE_POTIER", "OUTILS_DE_FORGERON", "OUTILS_DE_BRICOLEUR", "OUTILS_DE_TISSERAND", "OUTILS_DE_SCULPTEUR_SUR_BOIS"),
        "INSTRUMENTS_DE_MUSIQUE", Set.of("CORNEMUSE", "TAMBOUR", "TYMPANON", "FLUTE", "COR", "LUTH", "LYRE", "FLUTE_DE_PAN", "CHALEMIE", "VIOLE"),
        "JEUX", Set.of("JEU_DE_DES", "JEU_D_ECHECS_DRACONIQUES", "JEU_DE_CARTES", "JEU_DE_L_ANTE_DES_TROIS_DRAGONS"));
    /** Noms français indexés par les identifiants stables utilisés dans les choix. */
    public static final Map<String,String> NOMS = Map.ofEntries(
        Map.entry("MATERIEL_D_ALCHIMISTE", "Matériel d’alchimiste"),
        Map.entry("MATERIEL_DE_BRASSEUR", "Matériel de brasseur"),
        Map.entry("MATERIEL_DE_CALLIGRAPHE", "Matériel de calligraphe"),
        Map.entry("OUTILS_DE_CHARPENTIER", "Outils de charpentier"),
        Map.entry("OUTILS_DE_CARTOGRAPHE", "Outils de cartographe"),
        Map.entry("OUTILS_DE_CORDONNIER", "Outils de cordonnier"),
        Map.entry("USTENSILES_DE_CUISINIER", "Ustensiles de cuisinier"),
        Map.entry("OUTILS_DE_SOUFFLEUR_DE_VERRE", "Outils de souffleur de verre"),
        Map.entry("OUTILS_DE_JOAILLIER", "Outils de joaillier"),
        Map.entry("OUTILS_DE_TRAVAIL_DU_CUIR", "Outils de tanneur"),
        Map.entry("OUTILS_DE_MACON", "Outils de maçon"),
        Map.entry("MATERIEL_DE_PEINTRE", "Matériel de peintre"),
        Map.entry("OUTILS_DE_POTIER", "Outils de potier"),
        Map.entry("OUTILS_DE_FORGERON", "Outils de forgeron"),
        Map.entry("OUTILS_DE_BRICOLEUR", "Outils de bricoleur"),
        Map.entry("OUTILS_DE_TISSERAND", "Outils de tisserand"),
        Map.entry("OUTILS_DE_SCULPTEUR_SUR_BOIS", "Outils de sculpteur sur bois"),
        Map.entry("CORNEMUSE", "Cornemuse"),
        Map.entry("TAMBOUR", "Tambour"),
        Map.entry("TYMPANON", "Tympanon"),
        Map.entry("FLUTE", "Flûte"),
        Map.entry("COR", "Cor"),
        Map.entry("LUTH", "Luth"),
        Map.entry("LYRE", "Lyre"),
        Map.entry("FLUTE_DE_PAN", "Flûte de Pan"),
        Map.entry("CHALEMIE", "Chalemie"),
        Map.entry("VIOLE", "Viole"),
        Map.entry("JEU_DE_DES", "Jeu de dés"),
        Map.entry("JEU_D_ECHECS_DRACONIQUES", "Jeu d’échecs draconiques"),
        Map.entry("JEU_DE_CARTES", "Jeu de cartes"),
        Map.entry("JEU_DE_L_ANTE_DES_TROIS_DRAGONS", "Jeu de l’Ante des trois dragons"),
        Map.entry("KIT_DE_DEGUISEMENT", "Kit de déguisement"),
        Map.entry("KIT_DE_CONTREFACON", "Kit de contrefaçon"),
        Map.entry("KIT_D_HERBORISTE", "Kit d’herboriste"),
        Map.entry("OUTILS_DE_NAVIGATEUR", "Outils de navigateur"),
        Map.entry("KIT_D_EMPOISONNEUR", "Kit d’empoisonneur"),
        Map.entry("OUTILS_DE_VOLEUR", "Outils de voleur"));
    public static final Map<String,String> NOMS_CATEGORIES = Map.of(
        "OUTILS_D_ARTISAN", "Outils d’artisan",
        "INSTRUMENTS_DE_MUSIQUE", "Instruments de musique",
        "JEUX", "Jeux");

    private CatalogueOutilsDD52() { }
    public static Set<String> tous() {
        var ids = new TreeSet<>(Set.of("KIT_DE_DEGUISEMENT", "KIT_DE_CONTREFACON", "KIT_D_HERBORISTE", "OUTILS_DE_NAVIGATEUR", "KIT_D_EMPOISONNEUR", "OUTILS_DE_VOLEUR"));
        CATEGORIES.values().forEach(ids::addAll); return Set.copyOf(ids);
    }
    public static void verifier(Set<String> ids, ChoixOutilsDD52 choix) {
        var autorises = new HashSet<String>(); choix.categories().forEach(c -> autorises.addAll(CATEGORIES.getOrDefault(c, Set.of())));
        require(ids.size() == choix.nombre() && autorises.containsAll(ids), "Choisir les outils proposés par la configuration.");
    }
}
