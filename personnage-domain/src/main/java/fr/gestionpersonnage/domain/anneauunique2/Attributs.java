package fr.gestionpersonnage.domain.anneauunique2;

/** Valeurs de Corps, Cœur et Esprit ; les SR sont calculés par {@link SeuilsReussite#depuis(Attributs)}. */
public record Attributs(int corps, int coeur, int esprit) {
    public Attributs {
        if (corps < 0 || corps > 10) throw new IllegalArgumentException("Corps doit être compris entre 0 et 10.");
        if (coeur < 0 || coeur > 10) throw new IllegalArgumentException("Coeur doit être compris entre 0 et 10.");
        if (esprit < 0 || esprit > 10) throw new IllegalArgumentException("Esprit doit être compris entre 0 et 10.");
    }

}
