package fr.gestionpersonnage.domain.dnd52;

/** Une utilisation couvre toutes les cibles de la zone ; le coût n'est pas payé par cible. */
public record SouffleDraconiqueDD52(String forme, int difficulteDexterite, String typeDegats, int degats) {
    public int degatsSiSauvegardeReussie() { return degats / 2; }
}
