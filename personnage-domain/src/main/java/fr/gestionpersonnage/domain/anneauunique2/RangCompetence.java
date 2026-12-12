package fr.gestionpersonnage.domain.anneauunique2;

public enum RangCompetence {

    AUCUNE(0),
    NOVICE(1),
    APPRENTI(2),
    ADEPTE(3),
    EXPERT(4),
    MAITRE(5),
    LEGENDAIRE(6);

    private final int valeur;

    RangCompetence(int valeur) {
        this.valeur = valeur;
    }

    public int getValeur() {
        return valeur;
    }
}
