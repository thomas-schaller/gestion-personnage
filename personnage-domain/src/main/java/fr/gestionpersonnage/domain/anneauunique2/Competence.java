package fr.gestionpersonnage.domain.anneauunique2;


public enum Competence {
    PRESENCE("Présence", false),
    INSPIRATION("Inspiration", false),
    PERSUASION("Persuasion", false),
    ATHLETISME("Athlétisme", false),
    VOYAGE("Voyage", false),
    DISCRETION("Discrétion", false),
    VIGILANCE("Vigilance", false),
    INTUITION("Intuition", false),
    INSPECTION("Inspection", false),
    CHASSE("Chasse", false),
    SOINS("Soins", false),
    EXPLORATION("Exploration", false),
    CHANT("Chant", false),
    COURTOISIE("Courtoisie", false),
    ENIGMES("Énigmes", false),
    ARTISANAT("Artisanat", false),
    ART_GUERRE("Art de la guerre", false),
    CONNAISSANCES("Connaissances", false),
    ARCS("Arcs", true),
    EPEES("Épées", true),
    HACHES("Haches", true),
    LANCES("Lances", true);

    private final boolean estCompetenceCombat;
    private final String nom;

    Competence(String nom, boolean estCompetenceCombat) {
        this.nom = nom;
        this.estCompetenceCombat = estCompetenceCombat;
    }

    public boolean isEstCompetenceCombat() {
        return estCompetenceCombat;
    }
    public String getNom() {
        return nom;
    }
}