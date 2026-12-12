package fr.gestionpersonnage.domain.anneauunique2.creation;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Origine, provenance des attributs et données cumulées sauvegardables. */
public record Choix(Origine origin, Integer attributeSet, DonneesCreation donnees) {
    /** Conversion des anciennes sauvegardes ne contenant que l'origine et le numéro de profil. */
    public Choix(Origine origin, Integer attributeSet) {
        this(origin, attributeSet, donneesInitiales(origin, attributeSet));
    }

    public Choix {
        require(donnees != null, "Les données de création sont obligatoires.");
        // La provenance d'une sauvegarde récente peut désigner un profil retiré du catalogue.
        // Ses valeurs acquises sont déjà conservées dans donnees.
        require(attributeSet == null || (origin != null && attributeSet >= 1), "Provenance du profil culturel invalide.");
        require((attributeSet != null) == (donnees.attributs() != null), "Les attributs acquis doivent correspondre à un profil choisi.");
        require(origin != null || donnees.equals(DonneesCreation.vide()), "Choisir la culture avant de renseigner les données du personnage.");
    }

    private static DonneesCreation donneesInitiales(Origine origine, Integer profil) {
        verifierProfil(origine, profil);
        if (origine == null) return DonneesCreation.vide();
        var donnees = DonneesCreation.depuis(origine.culture());
        if (profil == null) return donnees;
        var attributs = origine.culture().presets().get(profil - 1);
        return donnees.avecAttributs(attributs, origine.culture().calculerCaracteristiques(attributs));
    }

    private static void verifierProfil(Origine origine, Integer profil) {
        require(profil == null || origine != null, "Choisir la culture avant les attributs.");
        require(profil == null || (profil >= 1 && profil <= origine.culture().presets().size()), "Choisir un profil proposé par la culture.");
    }

    /** Complétude du noyau historique, qui ne constitue pas encore une fiche complète. */
    public boolean complete() { return origin != null && origin.calling() != null && donnees.attributs() != null; }
}
