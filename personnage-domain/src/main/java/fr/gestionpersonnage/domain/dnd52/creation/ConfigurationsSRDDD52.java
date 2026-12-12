package fr.gestionpersonnage.domain.dnd52.creation;

import java.util.*;
import static fr.gestionpersonnage.domain.dnd52.CaracteristiqueDD52.*;

/** Données du SRD 5.2.1 ; les historiques sont complétés par le Manuel du Joueur 2024. */
public final class ConfigurationsSRDDD52 {
    private ConfigurationsSRDDD52() { }
    public static final Set<String> COMPETENCES = Set.of("ACROBATIES", "DRESSAGE", "ARCANES", "ATHLETISME", "TROMPERIE", "HISTOIRE", "INTUITION", "INTIMIDATION", "INVESTIGATION", "MEDECINE", "NATURE", "PERCEPTION", "REPRESENTATION", "PERSUASION", "RELIGION", "ESCAMOTAGE", "DISCRETION", "SURVIE");
    public static final Set<String> LANGUES_STANDARD = Set.of("LANGUE_MULTIVERSELLE_DES_SIGNES", "DRACONIQUE", "NAIN", "ELFIQUE", "GIGANT", "GNOME", "GOBELIN", "HALFELIN", "ORC");

    public static ConfigurationClasseDD52 classe(String identifiant) {
        return switch (identifiant) {
            case "BARBARIAN" -> new ConfigurationClasseDD52(Set.of(FORCE), Set.of(FORCE, CONSTITUTION),
                    Set.of("ARMURES_LEGERES", "ARMURES_INTERMEDIAIRES", "BOUCLIERS"), Set.of("ARMES_COURANTES", "ARMES_DE_GUERRE"), Set.of(), new ChoixOutilsDD52(0, Set.of()),
                    2, Set.of("DRESSAGE", "ATHLETISME", "INTIMIDATION", "NATURE", "PERCEPTION", "SURVIE"), Set.of("RAGE", "DEFENSE_SANS_ARMURE", "BOTTES_D_ARME"), Set.of(),
                    List.of(new OptionEquipementDD52("A", List.of("Hache à deux mains", "Hachette (4)", "Sac d’explorateur"), 15), new OptionEquipementDD52("B", List.of(), 75)));
            case "BARD" -> new ConfigurationClasseDD52(Set.of(CHARISME), Set.of(DEXTERITE, CHARISME),
                    Set.of("ARMURES_LEGERES"), Set.of("ARMES_COURANTES"), Set.of(), new ChoixOutilsDD52(3, Set.of("INSTRUMENTS_DE_MUSIQUE")),
                    3, COMPETENCES, Set.of("INCANTATION", "INSPIRATION_BARDIQUE"), Set.of(),
                    List.of(new OptionEquipementDD52("A", List.of("Armure de cuir", "Dague (2)", "Instrument de musique (au choix)", "Sac d’artiste"), 19), new OptionEquipementDD52("B", List.of(), 90)));
            case "CLERIC" -> new ConfigurationClasseDD52(Set.of(SAGESSE), Set.of(SAGESSE, CHARISME),
                    Set.of("ARMURES_LEGERES", "ARMURES_INTERMEDIAIRES", "BOUCLIERS"), Set.of("ARMES_COURANTES"), Set.of(), new ChoixOutilsDD52(0, Set.of()),
                    2, Set.of("HISTOIRE", "INTUITION", "MEDECINE", "PERSUASION", "RELIGION"), Set.of("INCANTATION", "ORDRE_DIVIN"), Set.of(),
                    List.of(new OptionEquipementDD52("A", List.of("Chemise de mailles", "Bouclier", "Masse d’armes", "Symbole sacré", "Sac d’ecclésiastique"), 7), new OptionEquipementDD52("B", List.of(), 110)));
            case "DRUID" -> new ConfigurationClasseDD52(Set.of(SAGESSE), Set.of(INTELLIGENCE, SAGESSE),
                    Set.of("ARMURES_LEGERES", "BOUCLIERS"), Set.of("ARMES_COURANTES"), Set.of("KIT_D_HERBORISTE"), new ChoixOutilsDD52(0, Set.of()),
                    2, Set.of("DRESSAGE", "ARCANES", "INTUITION", "MEDECINE", "NATURE", "PERCEPTION", "RELIGION", "SURVIE"), Set.of("INCANTATION", "DRUIDIQUE", "ORDRE_PRIMORDIAL"), Set.of("DRUIDIQUE"),
                    List.of(new OptionEquipementDD52("A", List.of("Armure de cuir", "Bouclier", "Serpe", "Focaliseur druidique (Bâton)", "Sac d’explorateur", "Kit d’herboriste"), 9), new OptionEquipementDD52("B", List.of(), 50)));
            case "FIGHTER" -> new ConfigurationClasseDD52(Set.of(FORCE, DEXTERITE), Set.of(FORCE, CONSTITUTION),
                    Set.of("ARMURES_LEGERES", "ARMURES_INTERMEDIAIRES", "ARMURES_LOURDES", "BOUCLIERS"), Set.of("ARMES_COURANTES", "ARMES_DE_GUERRE"), Set.of(), new ChoixOutilsDD52(0, Set.of()),
                    2, Set.of("ACROBATIES", "DRESSAGE", "ATHLETISME", "HISTOIRE", "INTUITION", "INTIMIDATION", "PERSUASION", "PERCEPTION", "SURVIE"), Set.of("STYLE_DE_COMBAT", "SECOND_SOUFFLE", "BOTTES_D_ARME"), Set.of(),
                    List.of(new OptionEquipementDD52("A", List.of("Cotte de mailles", "Épée à deux mains", "Fléau d’armes", "Javeline (8)", "Sac d’exploration souterraine"), 4), new OptionEquipementDD52("B", List.of("Armure de cuir clouté", "Cimeterre", "Épée courte", "Arc long", "Flèche (20)", "Carquois", "Sac d’exploration souterraine"), 11), new OptionEquipementDD52("C", List.of(), 155)));
            case "MONK" -> new ConfigurationClasseDD52(Set.of(DEXTERITE, SAGESSE), Set.of(FORCE, DEXTERITE),
                    Set.of(), Set.of("ARMES_COURANTES", "ARMES_DE_GUERRE_LEGERES"), Set.of(), new ChoixOutilsDD52(1, Set.of("OUTILS_D_ARTISAN", "INSTRUMENTS_DE_MUSIQUE")),
                    2, Set.of("ACROBATIES", "ATHLETISME", "HISTOIRE", "INTUITION", "RELIGION", "DISCRETION"), Set.of("ARTS_MARTIAUX", "DEFENSE_SANS_ARMURE"), Set.of(),
                    List.of(new OptionEquipementDD52("A", List.of("Lance", "Dague (5)", "Outils d’artisan ou instrument de musique (au choix)", "Sac d’explorateur"), 11), new OptionEquipementDD52("B", List.of(), 50)));
            case "PALADIN" -> new ConfigurationClasseDD52(Set.of(FORCE, CHARISME), Set.of(SAGESSE, CHARISME),
                    Set.of("ARMURES_LEGERES", "ARMURES_INTERMEDIAIRES", "ARMURES_LOURDES", "BOUCLIERS"), Set.of("ARMES_COURANTES", "ARMES_DE_GUERRE"), Set.of(), new ChoixOutilsDD52(0, Set.of()),
                    2, Set.of("ATHLETISME", "INTUITION", "INTIMIDATION", "MEDECINE", "PERSUASION", "RELIGION"), Set.of("IMPOSITION_DES_MAINS", "INCANTATION", "BOTTES_D_ARME"), Set.of(),
                    List.of(new OptionEquipementDD52("A", List.of("Cotte de mailles", "Bouclier", "Épée longue", "Javeline (6)", "Symbole sacré", "Sac d’ecclésiastique"), 9), new OptionEquipementDD52("B", List.of(), 150)));
            case "RANGER" -> new ConfigurationClasseDD52(Set.of(DEXTERITE, SAGESSE), Set.of(FORCE, DEXTERITE),
                    Set.of("ARMURES_LEGERES", "ARMURES_INTERMEDIAIRES", "BOUCLIERS"), Set.of("ARMES_COURANTES", "ARMES_DE_GUERRE"), Set.of(), new ChoixOutilsDD52(0, Set.of()),
                    3, Set.of("DRESSAGE", "ATHLETISME", "INTUITION", "INVESTIGATION", "NATURE", "PERCEPTION", "DISCRETION", "SURVIE"), Set.of("INCANTATION", "ENNEMI_JURE", "BOTTES_D_ARME"), Set.of(),
                    List.of(new OptionEquipementDD52("A", List.of("Armure de cuir clouté", "Cimeterre", "Épée courte", "Arc long", "Flèche (20)", "Carquois", "Focaliseur druidique (branche de gui)", "Sac d’explorateur"), 7), new OptionEquipementDD52("B", List.of(), 150)));
            case "ROGUE" -> new ConfigurationClasseDD52(Set.of(DEXTERITE), Set.of(DEXTERITE, INTELLIGENCE),
                    Set.of("ARMURES_LEGERES"), Set.of("ARMES_COURANTES", "ARMES_DE_GUERRE_FINESSE_OU_LEGERES"), Set.of("OUTILS_DE_VOLEUR"), new ChoixOutilsDD52(0, Set.of()),
                    4, Set.of("ACROBATIES", "ATHLETISME", "TROMPERIE", "INTUITION", "INTIMIDATION", "INVESTIGATION", "PERCEPTION", "PERSUASION", "ESCAMOTAGE", "DISCRETION"), Set.of("EXPERTISE", "ATTAQUE_SOURNOISE", "ARGOT_DES_VOLEURS", "BOTTES_D_ARME"), Set.of("ARGOT_DES_VOLEURS"),
                    List.of(new OptionEquipementDD52("A", List.of("Armure de cuir", "Dague (2)", "Épée courte", "Arc court", "Flèche (20)", "Carquois", "Outils de voleur", "Sac de cambrioleur"), 8), new OptionEquipementDD52("B", List.of(), 100)));
            case "SORCERER" -> new ConfigurationClasseDD52(Set.of(CHARISME), Set.of(CONSTITUTION, CHARISME),
                    Set.of(), Set.of("ARMES_COURANTES"), Set.of(), new ChoixOutilsDD52(0, Set.of()),
                    2, Set.of("ARCANES", "TROMPERIE", "INTUITION", "INTIMIDATION", "PERSUASION", "RELIGION"), Set.of("INCANTATION", "SORCELLERIE_INNEE"), Set.of(),
                    List.of(new OptionEquipementDD52("A", List.of("Lance", "Dague (2)", "Focaliseur arcanique (cristal)", "Sac d’exploration souterraine"), 28), new OptionEquipementDD52("B", List.of(), 50)));
            case "WARLOCK" -> new ConfigurationClasseDD52(Set.of(CHARISME), Set.of(SAGESSE, CHARISME),
                    Set.of("ARMURES_LEGERES"), Set.of("ARMES_COURANTES"), Set.of(), new ChoixOutilsDD52(0, Set.of()),
                    2, Set.of("ARCANES", "TROMPERIE", "HISTOIRE", "INTIMIDATION", "INVESTIGATION", "NATURE", "RELIGION"), Set.of("MANIFESTATIONS_OCCULTES", "MAGIE_DE_PACTE"), Set.of(),
                    List.of(new OptionEquipementDD52("A", List.of("Armure de cuir", "Serpe", "Dague (2)", "Focaliseur arcanique (orbe)", "Livre (occultisme)", "Sac d’érudit"), 15), new OptionEquipementDD52("B", List.of(), 100)));
            case "WIZARD" -> new ConfigurationClasseDD52(Set.of(INTELLIGENCE), Set.of(INTELLIGENCE, SAGESSE),
                    Set.of(), Set.of("ARMES_COURANTES"), Set.of(), new ChoixOutilsDD52(0, Set.of()),
                    2, Set.of("ARCANES", "HISTOIRE", "INTUITION", "INVESTIGATION", "MEDECINE", "NATURE", "RELIGION"), Set.of("INCANTATION", "ADEPTE_DES_RITUELS", "RECUPERATION_ARCANIQUE"), Set.of(),
                    List.of(new OptionEquipementDD52("A", List.of("Dague (2)", "Focaliseur arcanique (Bâton)", "Robe", "Grimoire", "Sac d’érudit"), 5), new OptionEquipementDD52("B", List.of(), 55)));
            default -> throw new IllegalArgumentException("Classe absente du jeu de données SRD : " + identifiant);
        };
    }
    public static ConfigurationHistoriqueDD52 historique(String identifiant) {
        return switch (identifiant) {
            case "ACOLYTE" -> new ConfigurationHistoriqueDD52("INITIE_A_LA_MAGIE_CLERC", Set.of("INTUITION", "RELIGION"), Set.of("MATERIEL_DE_CALLIGRAPHE"), new ChoixOutilsDD52(0, Set.of()),
                    List.of(new OptionEquipementDD52("A", List.of("Matériel de calligraphe", "Livre (prières)", "Symbole sacré", "Parchemin (10 feuilles)", "Robe"), 8), new OptionEquipementDD52("B", List.of(), 50)));
            case "CRIMINEL" -> new ConfigurationHistoriqueDD52("VIGILANT", Set.of("ESCAMOTAGE", "DISCRETION"), Set.of("OUTILS_DE_VOLEUR"), new ChoixOutilsDD52(0, Set.of()),
                    List.of(new OptionEquipementDD52("A", List.of("Dague (2)", "Outils de voleur", "Pied-de-biche", "Bourse (2)", "Vêtements de voyage"), 16), new OptionEquipementDD52("B", List.of(), 50)));
            case "SAGE" -> new ConfigurationHistoriqueDD52("INITIE_A_LA_MAGIE_MAGICIEN", Set.of("ARCANES", "HISTOIRE"), Set.of("MATERIEL_DE_CALLIGRAPHE"), new ChoixOutilsDD52(0, Set.of()),
                    List.of(new OptionEquipementDD52("A", List.of("Bâton", "Matériel de calligraphe", "Livre (histoire)", "Parchemin (8 feuilles)", "Robe"), 8), new OptionEquipementDD52("B", List.of(), 50)));
            case "SOLDAT" -> new ConfigurationHistoriqueDD52("ATTAQUANT_SAUVAGE", Set.of("ATHLETISME", "INTIMIDATION"), Set.of(), new ChoixOutilsDD52(1, Set.of("JEUX")),
                    List.of(new OptionEquipementDD52("A", List.of("Lance", "Arc court", "Flèche (20)", "Jeu (au choix)", "Trousse de soins", "Carquois", "Vêtements de voyage"), 14), new OptionEquipementDD52("B", List.of(), 50)));
            default -> ConfigurationsManuelJoueur.historique(identifiant);
        };
    }
    public static ConfigurationEspeceDD52 espece(String identifiant) {
        return switch (identifiant) {
            case "HUMAN" -> new ConfigurationEspeceDD52("HUMANOIDE", Set.of("PETITE", "MOYENNE"), 30, 0,
                    Set.of("INGENIEUX", "COMPETENT", "POLYVALENT"), Set.of(), Set.of(), 1, true);
            case "DWARF" -> new ConfigurationEspeceDD52("HUMANOIDE", Set.of("MOYENNE"), 30, 120,
                    Set.of("VISION_DANS_LE_NOIR", "RESISTANCE_NAINE", "TENACITE_NAINE", "CONNAISSANCE_DE_LA_PIERRE"), Set.of("POISON"), Set.of("EMPOISONNE"), 0, false);
            case "DRAGONBORN" -> new ConfigurationEspeceDD52("HUMANOIDE",Set.of("MOYENNE"),30,60,Set.of("ASCENDANCE_DRACONIQUE","SOUFFLE","RESISTANCE_AUX_DEGATS","VISION_DANS_LE_NOIR"),Set.of(),Set.of(),0,false,Set.of(),HeritagesSRDDD52.pour(identifiant));
            case "ELF" -> new ConfigurationEspeceDD52("HUMANOIDE",Set.of("MOYENNE"),30,60,Set.of("VISION_DANS_LE_NOIR","LIGNAGE_ELFIQUE","ASCENDANCE_FEERIQUE","SENS_AIGUISES","TRANSE"),Set.of(),Set.of("CHARME"),1,false,Set.of("INTUITION","PERCEPTION","SURVIE"),HeritagesSRDDD52.pour(identifiant));
            case "GNOME" -> new ConfigurationEspeceDD52("HUMANOIDE",Set.of("PETITE"),30,60,Set.of("VISION_DANS_LE_NOIR","RUSE_GNOME","LIGNAGE_GNOME"),Set.of(),Set.of("INTELLIGENCE","SAGESSE","CHARISME"),0,false,Set.of(),HeritagesSRDDD52.pour(identifiant));
            case "GOLIATH" -> new ConfigurationEspeceDD52("HUMANOIDE",Set.of("MOYENNE"),35,0,Set.of("ASCENDANCE_GIGANTE","FORTE_CARRURE"),Set.of(),Set.of(),0,false,Set.of(),HeritagesSRDDD52.pour(identifiant));
            case "HALFELIN" -> new ConfigurationEspeceDD52("HUMANOIDE",Set.of("PETITE"),30,0,Set.of("BRAVOURE","AGILITE_HALFELINE","CHANCE","DISCRETION_NATURELLE"),Set.of(),Set.of("EFFRAYE"),0,false);
            case "ORC" -> new ConfigurationEspeceDD52("HUMANOIDE",Set.of("MOYENNE"),30,120,Set.of("POUSSEE_D_ADRENALINE","VISION_DANS_LE_NOIR","ACHARNEMENT"),Set.of(),Set.of(),0,false);
            case "TIEFLING" -> new ConfigurationEspeceDD52("HUMANOIDE",Set.of("PETITE","MOYENNE"),30,60,Set.of("VISION_DANS_LE_NOIR","HERITAGE_FIELON","PRESENCE_D_OUTRE_MONDE"),Set.of(),Set.of(),0,false,Set.of(),HeritagesSRDDD52.pour(identifiant));
            default -> throw new IllegalArgumentException("Espèce absente du jeu de données SRD : " + identifiant);
        };
    }
}
