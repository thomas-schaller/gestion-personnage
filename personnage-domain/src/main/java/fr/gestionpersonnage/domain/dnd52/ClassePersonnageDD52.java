package fr.gestionpersonnage.domain.dnd52;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

import fr.gestionpersonnage.domain.dnd52.creation.ConfigurationClasseDD52;
import fr.gestionpersonnage.domain.dnd52.creation.ConfigurationsSRDDD52;

/** Définition ouverte d'une classe ; les constantes désignent uniquement les entrées du SRD. */
public record ClassePersonnageDD52(String identifiant, String nom, int hitDie, ConfigurationClasseDD52 configuration) implements ElementCatalogueDD52 {
    public ClassePersonnageDD52(String identifiant, String nom, int hitDie) { this(identifiant, nom, hitDie, ConfigurationClasseDD52.vide()); }

    public ClassePersonnageDD52 {
        require(configuration != null, "La configuration est obligatoire.");
        ElementCatalogueDD52.verifierIdentite(identifiant, nom);
        require(hitDie > 0, "Le dé de vie doit être positif.");
    }
    public static final ClassePersonnageDD52 BARBARIAN = new ClassePersonnageDD52("BARBARIAN", "Barbare", 12, ConfigurationsSRDDD52.classe("BARBARIAN"));
    public static final ClassePersonnageDD52 BARD = new ClassePersonnageDD52("BARD", "Barde", 8, ConfigurationsSRDDD52.classe("BARD"));
    public static final ClassePersonnageDD52 CLERIC = new ClassePersonnageDD52("CLERIC", "Clerc", 8, ConfigurationsSRDDD52.classe("CLERIC"));
    public static final ClassePersonnageDD52 DRUID = new ClassePersonnageDD52("DRUID", "Druide", 8, ConfigurationsSRDDD52.classe("DRUID"));
    public static final ClassePersonnageDD52 FIGHTER = new ClassePersonnageDD52("FIGHTER", "Guerrier", 10, ConfigurationsSRDDD52.classe("FIGHTER"));
    public static final ClassePersonnageDD52 MONK = new ClassePersonnageDD52("MONK", "Moine", 8, ConfigurationsSRDDD52.classe("MONK"));
    public static final ClassePersonnageDD52 PALADIN = new ClassePersonnageDD52("PALADIN", "Paladin", 10, ConfigurationsSRDDD52.classe("PALADIN"));
    public static final ClassePersonnageDD52 RANGER = new ClassePersonnageDD52("RANGER", "Rôdeur", 10, ConfigurationsSRDDD52.classe("RANGER"));
    public static final ClassePersonnageDD52 ROGUE = new ClassePersonnageDD52("ROGUE", "Roublard", 8, ConfigurationsSRDDD52.classe("ROGUE"));
    public static final ClassePersonnageDD52 SORCERER = new ClassePersonnageDD52("SORCERER", "Ensorceleur", 6, ConfigurationsSRDDD52.classe("SORCERER"));
    public static final ClassePersonnageDD52 WARLOCK = new ClassePersonnageDD52("WARLOCK", "Occultiste", 8, ConfigurationsSRDDD52.classe("WARLOCK"));
    public static final ClassePersonnageDD52 WIZARD = new ClassePersonnageDD52("WIZARD", "Magicien", 6, ConfigurationsSRDDD52.classe("WIZARD"));
}
