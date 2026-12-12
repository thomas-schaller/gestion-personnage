package fr.gestionpersonnage.domain.dnd52;

import java.util.Objects;

import java.util.Set;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

import fr.gestionpersonnage.domain.dnd52.creation.ConfigurationHistoriqueDD52;
import fr.gestionpersonnage.domain.dnd52.creation.ConfigurationsSRDDD52;

public record HistoriqueDD52(String identifiant, String nom, Set<CaracteristiqueDD52> abilities, ConfigurationHistoriqueDD52 configuration) implements ElementCatalogueDD52 {
    public HistoriqueDD52(String identifiant, String nom, Set<CaracteristiqueDD52> abilities) { this(identifiant, nom, abilities, ConfigurationHistoriqueDD52.vide()); }

    public HistoriqueDD52 {
        require(configuration != null, "La configuration est obligatoire.");
        ElementCatalogueDD52.verifierIdentite(identifiant, nom);
        require(abilities != null && abilities.size() == 3 && abilities.stream().allMatch(Objects::nonNull), "Un historique propose trois caractéristiques distinctes.");
        abilities = java.util.Collections.unmodifiableSet(new java.util.TreeSet<>(abilities));
    }
    public static final HistoriqueDD52 ACOLYTE = new HistoriqueDD52("ACOLYTE", "Acolyte", Set.of(CaracteristiqueDD52.INTELLIGENCE, CaracteristiqueDD52.SAGESSE, CaracteristiqueDD52.CHARISME), ConfigurationsSRDDD52.historique("ACOLYTE"));
    public static final HistoriqueDD52 ARTISTE = new HistoriqueDD52("ARTISTE", "Artiste", Set.of(CaracteristiqueDD52.FORCE, CaracteristiqueDD52.DEXTERITE, CaracteristiqueDD52.CHARISME), ConfigurationsSRDDD52.historique("ARTISTE"));
    public static final HistoriqueDD52 ARTISAN = new HistoriqueDD52("ARTISAN", "Artisan", Set.of(CaracteristiqueDD52.FORCE, CaracteristiqueDD52.DEXTERITE, CaracteristiqueDD52.INTELLIGENCE), ConfigurationsSRDDD52.historique("ARTISAN"));
    public static final HistoriqueDD52 CHARLATAN = new HistoriqueDD52("CHARLATAN", "Charlatan", Set.of(CaracteristiqueDD52.DEXTERITE, CaracteristiqueDD52.CONSTITUTION, CaracteristiqueDD52.CHARISME), ConfigurationsSRDDD52.historique("CHARLATAN"));
    public static final HistoriqueDD52 CRIMINEL = new HistoriqueDD52("CRIMINEL", "Criminel", Set.of(CaracteristiqueDD52.DEXTERITE, CaracteristiqueDD52.CONSTITUTION, CaracteristiqueDD52.INTELLIGENCE), ConfigurationsSRDDD52.historique("CRIMINEL"));
    public static final HistoriqueDD52 FERMIER = new HistoriqueDD52("FERMIER", "Fermier", Set.of(CaracteristiqueDD52.FORCE, CaracteristiqueDD52.CONSTITUTION, CaracteristiqueDD52.SAGESSE), ConfigurationsSRDDD52.historique("FERMIER"));
    public static final HistoriqueDD52 ERMITE = new HistoriqueDD52("ERMITE", "Ermite", Set.of(CaracteristiqueDD52.CONSTITUTION, CaracteristiqueDD52.SAGESSE, CaracteristiqueDD52.CHARISME), ConfigurationsSRDDD52.historique("ERMITE"));
    public static final HistoriqueDD52 GARDE = new HistoriqueDD52("GARDE", "Garde", Set.of(CaracteristiqueDD52.FORCE, CaracteristiqueDD52.INTELLIGENCE, CaracteristiqueDD52.SAGESSE), ConfigurationsSRDDD52.historique("GARDE"));
    public static final HistoriqueDD52 GUIDE = new HistoriqueDD52("GUIDE", "Guide", Set.of(CaracteristiqueDD52.CONSTITUTION, CaracteristiqueDD52.SAGESSE, CaracteristiqueDD52.DEXTERITE), ConfigurationsSRDDD52.historique("GUIDE"));
    public static final HistoriqueDD52 MARIN = new HistoriqueDD52("MARIN", "Marin", Set.of(CaracteristiqueDD52.FORCE, CaracteristiqueDD52.DEXTERITE, CaracteristiqueDD52.SAGESSE), ConfigurationsSRDDD52.historique("MARIN"));
    public static final HistoriqueDD52 MARCHAND = new HistoriqueDD52("MARCHAND", "Marchand", Set.of(CaracteristiqueDD52.CONSTITUTION, CaracteristiqueDD52.INTELLIGENCE, CaracteristiqueDD52.CHARISME), ConfigurationsSRDDD52.historique("MARCHAND"));
    public static final HistoriqueDD52 SCRIBE = new HistoriqueDD52("SCRIBE", "Scribe", Set.of(CaracteristiqueDD52.DEXTERITE, CaracteristiqueDD52.INTELLIGENCE, CaracteristiqueDD52.SAGESSE), ConfigurationsSRDDD52.historique("SCRIBE"));
    public static final HistoriqueDD52 VOYAGEUR = new HistoriqueDD52("VOYAGEUR", "Voyageur", Set.of(CaracteristiqueDD52.DEXTERITE, CaracteristiqueDD52.SAGESSE, CaracteristiqueDD52.CHARISME), ConfigurationsSRDDD52.historique("VOYAGEUR"));
    public static final HistoriqueDD52 SAGE = new HistoriqueDD52("SAGE", "Sage", Set.of(CaracteristiqueDD52.CONSTITUTION, CaracteristiqueDD52.INTELLIGENCE, CaracteristiqueDD52.SAGESSE), ConfigurationsSRDDD52.historique("SAGE"));
    public static final HistoriqueDD52 SOLDAT = new HistoriqueDD52("SOLDAT", "Soldat", Set.of(CaracteristiqueDD52.FORCE, CaracteristiqueDD52.DEXTERITE, CaracteristiqueDD52.CONSTITUTION), ConfigurationsSRDDD52.historique("SOLDAT"));
    public static final HistoriqueDD52 NOBLE = new HistoriqueDD52("NOBLE", "Noble", Set.of(CaracteristiqueDD52.FORCE, CaracteristiqueDD52.INTELLIGENCE, CaracteristiqueDD52.CHARISME), ConfigurationsSRDDD52.historique("NOBLE"));
}   
