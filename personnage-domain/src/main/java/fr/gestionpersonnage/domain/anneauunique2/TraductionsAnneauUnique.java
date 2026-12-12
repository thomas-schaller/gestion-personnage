package fr.gestionpersonnage.domain.anneauunique2;
import java.util.Map;
/** Libellés français, avec identifiants d'énumération stables pour les clients existants. */
public final class TraductionsAnneauUnique {
    private TraductionsAnneauUnique() { }
    public static final Map<String,String> ANCIENS_LIBELLES = Map.ofEntries(
        Map.entry("Stout-hearted", "Cœur vaillant"),
        Map.entry("Redoubtable", "Redoutable"),
        Map.entry("Elven-skill", "Talent elfique"),
        Map.entry("Hobbit-sense", "Sens hobbit"),
        Map.entry("Bree-blood", "Sang de Bree"),
        Map.entry("Kings of Men", "Rois des Hommes"),
        Map.entry("Bold", "Audacieux"),
        Map.entry("Eager", "Ardent"),
        Map.entry("Fair", "Beau"),
        Map.entry("Fierce", "Farouche"),
        Map.entry("Generous", "Généreux"),
        Map.entry("Proud", "Fier"),
        Map.entry("Tall", "Grand"),
        Map.entry("Wilful", "Volontaire"),
        Map.entry("Cunning", "Rusé"),
        Map.entry("Lordly", "Altier"),
        Map.entry("Secretive", "Secret"),
        Map.entry("Stern", "Sévère"),
        Map.entry("Wary", "Prudent"),
        Map.entry("Keen-eyed", "Vue perçante"),
        Map.entry("Merry", "Joyeux"),
        Map.entry("Subtle", "Subtil"),
        Map.entry("Swift", "Rapide"),
        Map.entry("Fair-spoken", "Éloquent"),
        Map.entry("Faithful", "Fidèle"),
        Map.entry("Honourable", "Honorable"),
        Map.entry("Inquisitive", "Curieux"),
        Map.entry("Rustic", "Rustique"),
        Map.entry("True-hearted", "Sincère"),
        Map.entry("Lure of Power", "Attrait du pouvoir"),
        Map.entry("Curse of Vengeance", "Malédiction de la vengeance"),
        Map.entry("Wandering-madness", "Folie vagabonde"),
        Map.entry("Lure of Secrets", "Attrait des secrets"),
        Map.entry("Dragon-sickness", "Mal du dragon"),
        Map.entry("Path of Despair", "Voie du désespoir"),
        Map.entry("Leadership", "Commandement"),
        Map.entry("Enemy-lore", "Connaissance de l’Ennemi"),
        Map.entry("Folk-lore", "Traditions populaires"),
        Map.entry("Rhymes of Lore", "Rimes de savoir"),
        Map.entry("Burglary", "Cambriolage"),
        Map.entry("Shadow-lore", "Connaissance de l’Ombre"),
        Map.entry("Evil Men", "Hommes mauvais"),
        Map.entry("Orcs", "Orques"),
        Map.entry("Spiders", "Araignées"),
        Map.entry("Undead", "Morts-vivants"));
    public static String libelle(String valeur) { return valeur==null ? null : ANCIENS_LIBELLES.getOrDefault(valeur,valeur); }
    public static String particularite(String valeur) {
        if(valeur!=null && valeur.startsWith("Enemy-lore: ")) return "Connaissance de l’Ennemi: " + libelle(valeur.substring("Enemy-lore: ".length()));
        return libelle(valeur);
    }
    public static final Map<Vocation,String> VOCATIONS=Map.of(Vocation.CAPTAIN,"Capitaine",Vocation.CHAMPION,"Champion",Vocation.MESSENGER,"Messager",Vocation.SCHOLAR,"Érudit",Vocation.TREASURE_HUNTER,"Chasseur de trésors",Vocation.WARDEN,"Protecteur");
    public static final Map<Vertu,String> VERTUS=Map.of(Vertu.CONFIDENCE,"Assurance",Vertu.DOUR_HANDED,"Main ferme",Vertu.HARDINESS,"Vigueur",Vertu.MASTERY,"Maîtrise",Vertu.NIMBLENESS,"Vivacité",Vertu.PROWESS,"Prouesse");
    public static final Map<Recompense,String> RECOMPENSES=Map.of(Recompense.CLOSE_FITTING,"Ajusté",Recompense.CUNNING_MAKE,"Fabrication astucieuse",Recompense.FELL,"Cruel",Recompense.GRIEVOUS,"Dévastateur",Recompense.KEEN,"Acéré",Recompense.REINFORCED,"Renforcé");
    public static final Map<String,String> QUALITES=Map.ofEntries(Map.entry("BAGARRE","Bagarre"),Map.entry("PERFORATION_COMME_EPEE","Perforation comme une épée"),Map.entry("DEUX_MAINS","Deux mains"),Map.entry("UNE_OU_DEUX_MAINS","Une ou deux mains"),Map.entry("LANCER","Peut être lancé"),Map.entry("DISTANCE","À distance"),
        Map.entry("CLOSE_FITTING","Ajusté"),Map.entry("CUNNING_MAKE","Fabrication astucieuse"),Map.entry("FELL","Cruel"),Map.entry("GRIEVOUS","Dévastateur"),Map.entry("KEEN","Acéré"),Map.entry("REINFORCED","Renforcé"));
}
