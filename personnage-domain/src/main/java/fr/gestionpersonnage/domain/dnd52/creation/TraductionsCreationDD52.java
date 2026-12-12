package fr.gestionpersonnage.domain.dnd52.creation;

import java.util.Map;

/** Référentiels français et correspondances des anciennes sauvegardes. */
public final class TraductionsCreationDD52 {
    private TraductionsCreationDD52() { }
    public static final Map<String,String> ANCIENNES_LANGUES = Map.ofEntries(
        Map.entry("COMMON", "COMMUN"),
        Map.entry("COMMON_SIGN_LANGUAGE", "LANGUE_MULTIVERSELLE_DES_SIGNES"),
        Map.entry("DRACONIC", "DRACONIQUE"),
        Map.entry("DWARVISH", "NAIN"),
        Map.entry("ELVISH", "ELFIQUE"),
        Map.entry("GIANT", "GIGANT"),
        Map.entry("GNOMISH", "GNOME"),
        Map.entry("GOBLIN", "GOBELIN"),
        Map.entry("HALFLING", "HALFELIN"),
        Map.entry("ORC", "ORC"),
        Map.entry("ABYSSAL", "ABYSSAL"),
        Map.entry("CELESTIAL", "CELESTE"),
        Map.entry("DEEP_SPEECH", "PROFOND"),
        Map.entry("INFERNAL", "INFERNAL"),
        Map.entry("PRIMORDIAL", "PRIMORDIAL"),
        Map.entry("SYLVAN", "SYLVESTRE"),
        Map.entry("UNDERCOMMON", "COMMUN_DES_PROFONDEURS"),
        Map.entry("DRUIDIC", "DRUIDIQUE"),
        Map.entry("THIEVES_CANT", "ARGOT_DES_VOLEURS"));
    public static final Map<String,String> ANCIENS_ALIGNEMENTS = Map.ofEntries(
        Map.entry("LAWFUL_GOOD", "LOYAL_BON"),
        Map.entry("NEUTRAL_GOOD", "NEUTRE_BON"),
        Map.entry("CHAOTIC_GOOD", "CHAOTIQUE_BON"),
        Map.entry("LAWFUL_NEUTRAL", "LOYAL_NEUTRE"),
        Map.entry("NEUTRAL", "NEUTRE"),
        Map.entry("CHAOTIC_NEUTRAL", "CHAOTIQUE_NEUTRE"),
        Map.entry("LAWFUL_EVIL", "LOYAL_MAUVAIS"),
        Map.entry("NEUTRAL_EVIL", "NEUTRE_MAUVAIS"),
        Map.entry("CHAOTIC_EVIL", "CHAOTIQUE_MAUVAIS"));
    public static final Map<String,String> ANCIENS_CHOIX = Map.ofEntries(
        Map.entry("PROTECTOR", "PROTECTEUR"),
        Map.entry("THAUMATURGE", "THAUMATURGE"),
        Map.entry("WARDEN", "GARDIEN"),
        Map.entry("MAGICIAN", "MAGICIEN"),
        Map.entry("ARCHERY", "TIR_A_L_ARC"),
        Map.entry("DEFENSE", "DEFENSE"),
        Map.entry("GREAT_WEAPON_FIGHTING", "COMBAT_A_DEUX_MAINS"),
        Map.entry("TWO_WEAPON_FIGHTING", "COMBAT_A_DEUX_ARMES"));
    public static final Map<String,String> NOMS_LANGUES = Map.ofEntries(
        Map.entry("COMMUN", "Commun"),
        Map.entry("LANGUE_MULTIVERSELLE_DES_SIGNES", "Langue multiverselle des signes"),
        Map.entry("DRACONIQUE", "Draconique"),
        Map.entry("NAIN", "Nain"),
        Map.entry("ELFIQUE", "Elfique"),
        Map.entry("GIGANT", "Gigant"),
        Map.entry("GNOME", "Gnome"),
        Map.entry("GOBELIN", "Gobelin"),
        Map.entry("HALFELIN", "Halfelin"),
        Map.entry("ORC", "Orc"),
        Map.entry("ABYSSAL", "Abyssal"),
        Map.entry("CELESTE", "Céleste"),
        Map.entry("PROFOND", "Profond"),
        Map.entry("INFERNAL", "Infernal"),
        Map.entry("PRIMORDIAL", "Primordial"),
        Map.entry("SYLVESTRE", "Sylvestre"),
        Map.entry("COMMUN_DES_PROFONDEURS", "Commun des profondeurs"),
        Map.entry("DRUIDIQUE", "Druidique"),
        Map.entry("ARGOT_DES_VOLEURS", "Argot des voleurs"));
    public static final Map<String,String> NOMS_ALIGNEMENTS = Map.ofEntries(
        Map.entry("LOYAL_BON", "Loyal bon"),
        Map.entry("NEUTRE_BON", "Neutre bon"),
        Map.entry("CHAOTIQUE_BON", "Chaotique bon"),
        Map.entry("LOYAL_NEUTRE", "Loyal neutre"),
        Map.entry("NEUTRE", "Neutre"),
        Map.entry("CHAOTIQUE_NEUTRE", "Chaotique neutre"),
        Map.entry("LOYAL_MAUVAIS", "Loyal mauvais"),
        Map.entry("NEUTRE_MAUVAIS", "Neutre mauvais"),
        Map.entry("CHAOTIQUE_MAUVAIS", "Chaotique mauvais"));
    public static final Map<String,String> NOMS_ORDRES = Map.ofEntries(
        Map.entry("PROTECTEUR", "Protecteur"),
        Map.entry("THAUMATURGE", "Thaumaturge"),
        Map.entry("GARDIEN", "Gardien"),
        Map.entry("MAGICIEN", "Magicien"));
    public static final Map<String,String> NOMS_STYLES = Map.ofEntries(
        Map.entry("TIR_A_L_ARC", "Tir à l’arc"),
        Map.entry("DEFENSE", "Défense"),
        Map.entry("COMBAT_A_DEUX_MAINS", "Combat à deux mains"),
        Map.entry("COMBAT_A_DEUX_ARMES", "Combat à deux armes"));
}
