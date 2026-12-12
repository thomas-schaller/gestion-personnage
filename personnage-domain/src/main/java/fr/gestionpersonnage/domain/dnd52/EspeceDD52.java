package fr.gestionpersonnage.domain.dnd52;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

import fr.gestionpersonnage.domain.dnd52.creation.ConfigurationEspeceDD52;
import fr.gestionpersonnage.domain.dnd52.creation.ConfigurationsSRDDD52;

/** Les effets déjà calculés sont portés par les données, sans test sur une espèce particulière. */
public record EspeceDD52(String identifiant, String nom, int bonusPointsVieParNiveau, ConfigurationEspeceDD52 configuration) implements ElementCatalogueDD52 {
    public EspeceDD52(String identifiant, String nom, int bonusPointsVieParNiveau) { this(identifiant, nom, bonusPointsVieParNiveau, ConfigurationEspeceDD52.vide()); }

    public EspeceDD52 {
        require(configuration != null, "La configuration est obligatoire.");
        ElementCatalogueDD52.verifierIdentite(identifiant, nom);
        require(bonusPointsVieParNiveau >= 0, "Le bonus de points de vie doit être positif ou nul.");
    }
    public static final EspeceDD52 HUMAN = new EspeceDD52("HUMAN", "Humain", 0, ConfigurationsSRDDD52.espece("HUMAN"));
    public static final EspeceDD52 DWARF = new EspeceDD52("DWARF", "Nain", 1, ConfigurationsSRDDD52.espece("DWARF"));
    public static final EspeceDD52 DRAGONBORN = new EspeceDD52("DRAGONBORN", "Drakéide", 0, ConfigurationsSRDDD52.espece("DRAGONBORN"));
    public static final EspeceDD52 ELF = new EspeceDD52("ELF", "Elfe", 0, ConfigurationsSRDDD52.espece("ELF"));
    public static final EspeceDD52 GNOME = new EspeceDD52("GNOME", "Gnome", 0, ConfigurationsSRDDD52.espece("GNOME"));
    public static final EspeceDD52 GOLIATH = new EspeceDD52("GOLIATH", "Goliath", 0, ConfigurationsSRDDD52.espece("GOLIATH"));
    public static final EspeceDD52 HALFELIN = new EspeceDD52("HALFELIN", "Halfelin", 0, ConfigurationsSRDDD52.espece("HALFELIN"));
    public static final EspeceDD52 ORC = new EspeceDD52("ORC", "Orc", 0, ConfigurationsSRDDD52.espece("ORC"));
    public static final EspeceDD52 TIEFLING = new EspeceDD52("TIEFLING", "Tieffelin", 0, ConfigurationsSRDDD52.espece("TIEFLING"));
}
