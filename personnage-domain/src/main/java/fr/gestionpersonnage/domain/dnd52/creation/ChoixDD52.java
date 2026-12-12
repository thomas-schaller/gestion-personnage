package fr.gestionpersonnage.domain.dnd52.creation;

import fr.gestionpersonnage.domain.dnd52.ElementCatalogueDD52;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Regroupe les origines techniques, les caractéristiques choisies et les données acquises. */
public record ChoixDD52(OrigineDD52 origin, CaracteristiquesDD52 abilities, DonneesCreationDD52 donnees) {
    public ChoixDD52(OrigineDD52 origin, CaracteristiquesDD52 abilities) { this(origin, abilities, DonneesCreationDD52.depuis(origin, abilities)); }
    public ChoixDD52 {
        require(donnees != null, "Les données de création sont obligatoires.");
        require(memeIdentifiant(origin == null ? null : origin.characterClass(), donnees.classe())
                && memeIdentifiant(origin == null ? null : origin.background(), donnees.historique())
                && memeIdentifiant(origin == null ? null : origin.species(), donnees.espece()), "L'origine et les données acquises doivent concerner les mêmes définitions.");
        require(abilities == null || (origin != null && origin.complete()), "Choisir l'historique et l'espèce avant les caractéristiques.");
        require((abilities == null) == (donnees.valeursCalculees() == null), "Les valeurs calculées doivent correspondre aux caractéristiques choisies.");
        if (abilities != null) {
            require(abilities.methode() != MethodeCaracteristiquesDD52.TIRAGE_AUX_DES || abilities.tirages().equals(donnees.tiragesCaracteristiques()), "Les dés doivent correspondre au tirage sauvegardé.");
            require(donnees.historique().abilities().containsAll(abilities.bonuses().keySet()), "Les bonus doivent concerner les caractéristiques proposées par l'historique.");
            require(donnees.scoresInitiaux().equals(abilities.scores()), "Les scores initiaux doivent correspondre à la répartition choisie.");
            require(donnees.valeursCalculees().equals(DonjonsEtDragons.calculerValeurs(donnees.classe(), donnees.espece(), abilities)), "Les valeurs acquises sont incohérentes avec les définitions sauvegardées.");
        }
    }
    private static boolean memeIdentifiant(ElementCatalogueDD52 a, ElementCatalogueDD52 b) {
        return a == null ? b == null : b != null && a.identifiant().equals(b.identifiant());
    }
    public boolean complete() { return origin != null && origin.complete() && abilities != null; }
}
