package fr.gestionpersonnage.domain.anneauunique2;

import java.util.Set;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

public record Arme(String nom, Competence competence, int degats, int blessure, int charge, Set<String> qualites, Integer blessureDeuxMains) {
    public Arme(String nom,Competence competence,int degats,int blessure,int charge,Set<String> qualites) {
        this(nom,competence,degats,blessure,charge,qualites,null);
    }
    public boolean bagarre() { return qualites.contains("BAGARRE"); }
    public int blessureAvecDeuxMains() { return blessureDeuxMains == null ? blessure : blessureDeuxMains; }
    public Arme {
        require(nom != null && !nom.isBlank(), "Le nom de l'arme est obligatoire.");
        require((competence != null && competence.isEstCompetenceCombat()) || competence == null && qualites != null && qualites.contains("BAGARRE"), "Une arme utilise une compétence de combat.");
        require(degats > 0 && blessure > 0 && charge >= 0, "Les valeurs de l'arme doivent être valides.");
        require(qualites != null && qualites.stream().allMatch(v -> v != null && !v.isBlank()), "Les qualités de l'arme doivent être renseignées.");
        require(blessureDeuxMains == null || blessureDeuxMains >= blessure, "Blessure à deux mains invalide.");
        nom = nom.strip();
        qualites = Set.copyOf(qualites);
    }
    /** Seuil numérique du dé du Destin ; les runes sont traitées par le moteur de jets. */
    public int seuilCoupPerforant() { return qualites.contains(Recompense.KEEN.name()) ? 9 : 10; }
}
