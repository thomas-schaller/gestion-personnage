package fr.gestionpersonnage.domain.dnd52.creation;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

public record IdentiteDD52(Integer age, String taille, String alignement, String genre,
        String passe, String present, String apparence, String personnalite) {
    public IdentiteDD52 {
        require(age == null || age > 0, "L'âge doit être positif.");
        require(taille == null || !taille.isBlank(), "La taille ne peut pas être vide.");
        require(alignement == null || !alignement.isBlank(), "L'alignement ne peut pas être vide.");
        require(genre == null || !genre.isBlank(), "Le genre ne peut pas être vide.");
    }
    public static IdentiteDD52 vide() { return new IdentiteDD52(null, null, null, null, null, null, null, null); }
    public boolean complete() {
        return age != null && taille != null && alignement != null && genre != null
                && passe != null && present != null && apparence != null && personnalite != null;
    }
}
