package fr.gestionpersonnage.domain.anneauunique2;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Données partagées du groupe : garant, refuge et réserve de Communauté. */
public final class Compagnie {
    private java.util.List<Monture> montures = java.util.List.of();
    // API publique conservée pour les clients et les extensions du domaine.
    @SuppressWarnings("unused")
    public java.util.List<Monture> getMontures() { return montures; }
    // API publique conservée pour les clients et les extensions du domaine.
    @SuppressWarnings("unused")
    public void setMontures(java.util.List<Monture> montures) { this.montures=java.util.List.copyOf(montures); }
    private String nom;
    private String garant;
    private String refuge;
    private int scoreCommunaute;
    private int pointsCommunaute;

    public Compagnie(String nom, String garant, String refuge, int scoreCommunaute) {
        setNom(nom);
        setGarant(garant);
        setRefuge(refuge);
        modifierCommunaute(scoreCommunaute, scoreCommunaute);
    }

    // API publique conservée pour les clients et les extensions du domaine.
    @SuppressWarnings("unused")
    public String getNom() { return nom; }
    public String getGarant() { return garant; }
    public String getRefuge() { return refuge; }
    public int getScoreCommunaute() { return scoreCommunaute; }
    public int getPointsCommunaute() { return pointsCommunaute; }
    public void setNom(String nom) { this.nom = texte(nom); }
    public void setGarant(String garant) { this.garant = texte(garant); }
    public void setRefuge(String refuge) { this.refuge = texte(refuge); }
    public void setScoreCommunaute(int score) { modifierCommunaute(score, pointsCommunaute); }
    // API publique conservée pour les clients et les extensions du domaine.
    @SuppressWarnings("unused")
    public void setPointsCommunaute(int points) { modifierCommunaute(scoreCommunaute, points); }

    public void modifierCommunaute(int score, int points) {
        require(points >= 0 && points <= score, "La réserve de Communauté doit être comprise entre zéro et son score.");
        this.scoreCommunaute = score;
        this.pointsCommunaute = points;
    }

    public void depenserPointsCommunaute(int points) {
        require(points >= 0 && points <= pointsCommunaute, "Réserve de Communauté insuffisante.");
        pointsCommunaute -= points;
    }

    private static String texte(String valeur) {
        require(valeur != null && !valeur.isBlank(), "Le nom, le garant et le refuge doivent être renseignés.");
        return valeur.strip();
    }
}
