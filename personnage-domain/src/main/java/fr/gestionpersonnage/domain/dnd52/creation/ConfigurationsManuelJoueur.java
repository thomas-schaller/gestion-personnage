package fr.gestionpersonnage.domain.dnd52.creation;

import java.util.List;
import java.util.Set;

/** Les douze historiques du Manuel du Joueur 2024 qui complètent les quatre du SRD. */
public final class ConfigurationsManuelJoueur {
    private ConfigurationsManuelJoueur() { }

    public static ConfigurationHistoriqueDD52 historique(String identifiant) {
        return switch (identifiant) {
            case "ARTISTE" -> new ConfigurationHistoriqueDD52("MUSICIEN", Set.of("ACROBATIES", "REPRESENTATION"), Set.of(), new ChoixOutilsDD52(1, Set.of("INSTRUMENTS_DE_MUSIQUE")),
                    lots(List.of("Instrument de musique (au choix)", "Costumes (2)", "Miroir", "Parfum", "Vêtements de voyage"), 11));
            case "ARTISAN" -> new ConfigurationHistoriqueDD52("FACONNEUR", Set.of("INVESTIGATION", "PERSUASION"), Set.of(), new ChoixOutilsDD52(1, Set.of("OUTILS_D_ARTISAN")),
                    lots(List.of("Outils d’artisan (au choix)", "Bourse (2)", "Vêtements de voyage"), 32));
            case "CHARLATAN" -> new ConfigurationHistoriqueDD52("DOUE", Set.of("ESCAMOTAGE", "TROMPERIE"), Set.of("KIT_DE_CONTREFACON"), ChoixOutilsDD52.aucun(),
                    lots(List.of("Kit de contrefaçon", "Beaux habits", "Costume"), 15));
            case "FERMIER" -> new ConfigurationHistoriqueDD52("ROBUSTE", Set.of("DRESSAGE", "NATURE"), Set.of("OUTILS_DE_CHARPENTIER"), ChoixOutilsDD52.aucun(),
                    lots(List.of("Serpe", "Outils de charpentier", "Trousse de soins", "Pelle", "Pot en fer", "Vêtements de voyage"), 30));
            case "ERMITE" -> new ConfigurationHistoriqueDD52("GUERISSEUR", Set.of("MEDECINE", "RELIGION"), Set.of("KIT_D_HERBORISTE"), ChoixOutilsDD52.aucun(),
                    lots(List.of("Bâton", "Kit d’herboriste", "Huile (3 flasques)", "Lampe", "Livre (philosophie)", "Sac de couchage", "Vêtements de voyage"), 16));
            case "GARDE" -> new ConfigurationHistoriqueDD52("VIGILANT", Set.of("ATHLETISME", "PERCEPTION"), Set.of(), new ChoixOutilsDD52(1, Set.of("JEUX")),
                    lots(List.of("Arbalète légère", "Carreaux (20)", "Carquois", "Lance", "Jeu (au choix)", "Lanterne à capote", "Menottes", "Vêtements de voyage"), 12));
            case "GUIDE" -> new ConfigurationHistoriqueDD52("INITIE_A_LA_MAGIE_DRUIDE", Set.of("DISCRETION", "SURVIE"), Set.of("OUTILS_DE_CARTOGRAPHE"), ChoixOutilsDD52.aucun(),
                    lots(List.of("Arc court", "Flèche (20)", "Carquois", "Outils de cartographe", "Sac de couchage", "Tente", "Vêtements de voyage"), 3));
            case "MARIN" -> new ConfigurationHistoriqueDD52("BAGARREUR_DE_TAVERNE", Set.of("ACROBATIES", "PERCEPTION"), Set.of("OUTILS_DE_NAVIGATEUR"), ChoixOutilsDD52.aucun(),
                    lots(List.of("Dague", "Outils de navigateur", "Corde", "Vêtements de voyage"), 20));
            case "MARCHAND" -> new ConfigurationHistoriqueDD52("CHANCEUX", Set.of("DRESSAGE", "PERSUASION"), Set.of("OUTILS_DE_NAVIGATEUR"), ChoixOutilsDD52.aucun(),
                    lots(List.of("Outils de navigateur", "Bourse (2)", "Vêtements de voyage"), 22));
            case "NOBLE" -> new ConfigurationHistoriqueDD52("DOUE", Set.of("HISTOIRE", "PERSUASION"), Set.of(), new ChoixOutilsDD52(1, Set.of("JEUX")),
                    lots(List.of("Jeu (au choix)", "Beaux habits", "Parfum"), 29));
            case "SCRIBE" -> new ConfigurationHistoriqueDD52("DOUE", Set.of("INVESTIGATION", "PERCEPTION"), Set.of("MATERIEL_DE_CALLIGRAPHE"), ChoixOutilsDD52.aucun(),
                    lots(List.of("Matériel de calligraphe", "Beaux habits", "Lampe", "Huile (3 flasques)", "Parchemin (12 feuilles)"), 23));
            case "VOYAGEUR" -> new ConfigurationHistoriqueDD52("CHANCEUX", Set.of("DISCRETION", "INTUITION"), Set.of("OUTILS_DE_VOLEUR"), ChoixOutilsDD52.aucun(),
                    lots(List.of("Dague (2)", "Outils de voleur", "Jeu (au choix)", "Sac de couchage", "Bourse (2)", "Vêtements de voyage"), 16));
            default -> throw new IllegalArgumentException("Historique absent du Manuel du Joueur : " + identifiant);
        };
    }

    private static List<OptionEquipementDD52> lots(List<String> objets, int piecesOr) {
        return List.of(new OptionEquipementDD52("A", objets, piecesOr), new OptionEquipementDD52("B", List.of(), 50));
    }
}
