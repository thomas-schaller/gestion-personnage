package fr.gestionpersonnage.domain.dnd52.creation;

import fr.gestionpersonnage.domain.dnd52.*;
import java.util.*;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Données acquises et définitions figées au moment des choix ; le nom reste dans les métadonnées. */
public record DonneesCreationDD52(ClassePersonnageDD52 classe, HistoriqueDD52 historique, EspeceDD52 espece,
        Set<String> competencesClasse, Set<String> languesChoisies, OptionEquipementDD52 equipementHistorique,
        Map<CaracteristiqueDD52, Integer> scoresInitiaux, ValeursCalculeesDD52 valeursCalculees, PreparationFicheDD52 preparation, List<List<Integer>> tiragesCaracteristiques) {
    public DonneesCreationDD52(ClassePersonnageDD52 classe, HistoriqueDD52 historique, EspeceDD52 espece,
            Set<String> competencesClasse, Set<String> languesChoisies, OptionEquipementDD52 equipementHistorique,
            Map<CaracteristiqueDD52,Integer> scoresInitiaux, ValeursCalculeesDD52 valeursCalculees, PreparationFicheDD52 preparation) {
        this(classe, historique, espece, competencesClasse, languesChoisies, equipementHistorique, scoresInitiaux, valeursCalculees, preparation, List.of());
    }
    public DonneesCreationDD52(ClassePersonnageDD52 classe, HistoriqueDD52 historique, EspeceDD52 espece,
            Set<String> competencesClasse, Set<String> languesChoisies, OptionEquipementDD52 equipementHistorique,
            Map<CaracteristiqueDD52,Integer> scoresInitiaux, ValeursCalculeesDD52 valeursCalculees) {
        this(classe, historique, espece, competencesClasse, languesChoisies, equipementHistorique, scoresInitiaux, valeursCalculees, null);
    }
    public DonneesCreationDD52 avecPreparation(PreparationFicheDD52 valeur) {
        return new DonneesCreationDD52(classe, historique, espece, competencesClasse, languesChoisies, equipementHistorique, scoresInitiaux, valeursCalculees, valeur, tiragesCaracteristiques);
    }
    public DonneesCreationDD52 {
        tiragesCaracteristiques = tiragesCaracteristiques == null ? List.of() : tiragesCaracteristiques;
        tiragesCaracteristiques = tiragesCaracteristiques.isEmpty() ? List.of() : TiragesCaracteristiquesDD52.copier(tiragesCaracteristiques);
        competencesClasse = CollectionsConfigurationDD52.textes(competencesClasse);
        languesChoisies = CollectionsConfigurationDD52.textes(languesChoisies);
        require(scoresInitiaux != null && scoresInitiaux.keySet().stream().allMatch(Objects::nonNull)
                && scoresInitiaux.values().stream().allMatch(Objects::nonNull), "Les scores initiaux doivent être renseignés.");
        scoresInitiaux = Map.copyOf(scoresInitiaux);
        require(classe != null || (historique == null && espece == null && competencesClasse.isEmpty()
                && preparation == null && tiragesCaracteristiques.isEmpty() && languesChoisies.isEmpty() && equipementHistorique == null && scoresInitiaux.isEmpty() && valeursCalculees == null), "Choisir la classe avant d'acquérir les données du personnage.");
        if (!competencesClasse.isEmpty()) {
            require(competencesClasse.size() == classe.configuration().nombreCompetences()
                    && classe.configuration().competencesProposees().containsAll(competencesClasse), "Choisir les compétences proposées par la classe.");
            require(historique == null || Collections.disjoint(competencesClasse, historique.configuration().competencesMaitrisees()), "Les compétences de classe doivent compléter celles de l'historique.");
        }
        require(languesChoisies.isEmpty() || (languesChoisies.size() == 2 && ConfigurationsSRDDD52.LANGUES_STANDARD.containsAll(languesChoisies)), "Choisir deux langues standard distinctes.");
        require(equipementHistorique == null || (historique != null && historique.configuration().equipementsProposes().contains(equipementHistorique)), "L'équipement choisi doit être proposé par l'historique.");
    }

    public static DonneesCreationDD52 vide() { return new DonneesCreationDD52(null, null, null, Set.of(), Set.of(), null, Map.of(), null); }
    public static DonneesCreationDD52 depuis(OrigineDD52 origine, CaracteristiquesDD52 caracteristiques) {
        require(caracteristiques == null || (origine != null && origine.complete()), "Compléter l'origine avant les caractéristiques.");
        return origine == null ? vide() : new DonneesCreationDD52(origine.characterClass(), origine.background(), origine.species(), Set.of(), Set.of(), null,
                caracteristiques == null ? Map.of() : caracteristiques.scores(),
                caracteristiques == null ? null : DonjonsEtDragons.calculerValeurs(origine.characterClass(), origine.species(), caracteristiques), null,
                caracteristiques == null ? List.of() : caracteristiques.tirages());
    }
    private DonneesCreationDD52 construire(ClassePersonnageDD52 classe, HistoriqueDD52 historique, EspeceDD52 espece,
            Set<String> competences, Set<String> langues, OptionEquipementDD52 equipement,
            Map<CaracteristiqueDD52,Integer> scores, CaracteristiquesDD52 caracteristiques) {
        return new DonneesCreationDD52(classe, historique, espece, competences, langues, equipement, scores,
                caracteristiques == null ? null : DonjonsEtDragons.calculerValeurs(classe, espece, caracteristiques), null, tiragesCaracteristiques);
    }
    public DonneesCreationDD52 avecTirages(List<List<Integer>> valeurs) {
        return new DonneesCreationDD52(classe, historique, espece, competencesClasse, languesChoisies, equipementHistorique,
                Map.of(), null, preparation, TiragesCaracteristiquesDD52.copier(valeurs));
    }

    public DonneesCreationDD52 avecClasse(ClassePersonnageDD52 valeur, CaracteristiquesDD52 caracteristiques) {
        var competences = Objects.equals(classe, valeur) ? competencesClasse : Set.<String>of();
        return construire(valeur, historique, espece, competences, languesChoisies, equipementHistorique, scoresInitiaux, caracteristiques).avecPreparation(preparation == null || Objects.equals(classe, valeur) ? preparation : preparation.apresClasse());
    }
    public DonneesCreationDD52 avecHistorique(HistoriqueDD52 valeur, CaracteristiquesDD52 caracteristiques) {
        var competences = Collections.disjoint(competencesClasse, valeur.configuration().competencesMaitrisees()) ? competencesClasse : Set.<String>of();
        var equipement = Objects.equals(historique, valeur) ? equipementHistorique : null;
        var choix = preparation == null ? PreparationFicheDD52.vide()
                : Objects.equals(historique, valeur) ? preparation : preparation.apresHistorique();
        choix = choix.avecDonHistoriqueAutomatique(valeur.configuration().donOrigine());
        return construire(classe, valeur, espece, competences, languesChoisies, equipement, scoresInitiaux, caracteristiques).avecPreparation(choix);
    }
    public DonneesCreationDD52 avecEspece(EspeceDD52 valeur, CaracteristiquesDD52 caracteristiques) {
        return construire(classe, historique, valeur, competencesClasse, languesChoisies, equipementHistorique, scoresInitiaux, caracteristiques).avecPreparation(preparation == null || Objects.equals(espece, valeur) ? preparation : preparation.apresEspece(valeur.configuration()));
    }
    public DonneesCreationDD52 avecCaracteristiques(CaracteristiquesDD52 valeurs) {
        return construire(classe, historique, espece, competencesClasse, languesChoisies, equipementHistorique, valeurs.scores(), valeurs).avecPreparation(preparation);
    }
    public DonneesCreationDD52 avecCompetencesClasse(Set<String> valeurs) {
        return new DonneesCreationDD52(classe, historique, espece, valeurs, languesChoisies, equipementHistorique, scoresInitiaux, valeursCalculees, null, tiragesCaracteristiques).avecPreparation(preparation == null || competencesClasse.equals(valeurs) ? preparation : preparation.apresCompetences());
    }
    public DonneesCreationDD52 avecLangues(Set<String> valeurs) {
        return new DonneesCreationDD52(classe, historique, espece, competencesClasse, valeurs, equipementHistorique, scoresInitiaux, valeursCalculees, null, tiragesCaracteristiques).avecPreparation(preparation == null || languesChoisies.equals(valeurs) ? preparation : preparation.apresLangues(valeurs));
    }
    public DonneesCreationDD52 avecEquipementHistorique(OptionEquipementDD52 valeur) {
        return new DonneesCreationDD52(classe, historique, espece, competencesClasse, languesChoisies, valeur, scoresInitiaux, valeursCalculees, null, tiragesCaracteristiques).avecPreparation(preparation == null || Objects.equals(equipementHistorique,valeur) ? preparation : preparation.apresEquipementHistorique());
    }
    public Set<String> formationsArmures() { return classe == null ? Set.of() : classe.configuration().formationsArmures(); }
    public Set<String> maitrisesArmes() { return classe == null ? Set.of() : classe.configuration().maitrisesArmes(); }
    public Set<String> competences() {
        var valeurs = new TreeSet<>(competencesClasse);
        if (historique != null) valeurs.addAll(historique.configuration().competencesMaitrisees());
        return Collections.unmodifiableSet(valeurs);
    }
    public Set<String> outilsMaitrises() {
        var valeurs = new TreeSet<String>();
        if (classe != null) valeurs.addAll(classe.configuration().outilsMaitrises());
        if (historique != null) valeurs.addAll(historique.configuration().outilsMaitrises());
        return Collections.unmodifiableSet(valeurs);
    }
    public Set<String> donsOrigine() {
        return historique == null || historique.configuration().donOrigine() == null ? Set.of() : Set.of(historique.configuration().donOrigine());
    }
    public Set<String> langues() {
        if (classe == null) return Set.of();
        var langues = new TreeSet<>(languesChoisies); langues.add("COMMUN"); langues.addAll(classe.configuration().languesFixes());
        return Collections.unmodifiableSet(langues);
    }
    public Set<String> aptitudesClasse() { return classe == null ? Set.of() : classe.configuration().aptitudesNiveau1(); }
    public Set<String> traitsEspece() { return espece == null ? Set.of() : espece.configuration().traits(); }
    public Map<CaracteristiqueDD52,Integer> jetsSauvegarde() {
        if (valeursCalculees == null) return Map.of();
        var resultats = new EnumMap<CaracteristiqueDD52,Integer>(CaracteristiqueDD52.class);
        for (var c : CaracteristiqueDD52.values()) resultats.put(c, valeursCalculees.modifiers().get(c)
                + (classe.configuration().sauvegardesMaitrisees().contains(c) ? valeursCalculees.proficiencyBonus() : 0));
        return Map.copyOf(resultats);
    }
}
