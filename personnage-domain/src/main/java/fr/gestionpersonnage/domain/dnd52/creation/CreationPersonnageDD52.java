package fr.gestionpersonnage.domain.dnd52.creation;

import fr.gestionpersonnage.domain.Systeme;
import fr.gestionpersonnage.domain.creation.ChoixPersonnage;
import fr.gestionpersonnage.domain.creation.CreationPersonnage;
import fr.gestionpersonnage.domain.creation.MetadonneesCreationPersonnage;
import fr.gestionpersonnage.domain.creation.StatutCreationPersonnage;
import fr.gestionpersonnage.domain.dnd52.ClassePersonnageDD52;
import fr.gestionpersonnage.domain.dnd52.EspeceDD52;
import fr.gestionpersonnage.domain.dnd52.FabriqueSystemeDD52e;
import fr.gestionpersonnage.domain.dnd52.HistoriqueDD52;

import java.time.Instant;
import java.util.Set;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Création en cours D&D 2024 / SRD 5.2 ; les choix peuvent être incomplets. */
public final class CreationPersonnageDD52 implements CreationPersonnage {
    private MetadonneesCreationPersonnage metadonnees;
    private ChoixDD52 details;

    public CreationPersonnageDD52(MetadonneesCreationPersonnage metadonnees, ChoixDD52 details) {
        require(metadonnees != null && details != null, "Les métadonnées et les choix D&D sont obligatoires.");
        require(metadonnees.status() != StatutCreationPersonnage.CORE_VALIDATED || details.complete(), "Le noyau de la création est incomplet.");
        this.metadonnees = metadonnees;
        this.details = details;
        require(metadonnees.status() != StatutCreationPersonnage.FINALIZED || estTerminee(), "La fiche finalisée est incomplète.");
    }

    @Override public MetadonneesCreationPersonnage metadonnees() { return metadonnees; }
    public ChoixDD52 details() { return details; }
    public DonneesCreationDD52 donnees() { return details.donnees(); }

    @Override public boolean estTerminee() {
        return !name().isBlank() && FinalisationDD52.manquants(donnees()).isEmpty();
    }

    @Override public fr.gestionpersonnage.domain.dnd52.FichePersonnageDD52 finaliser() {
        return FinalisationDD52.creer(id(), name(), donnees());
    }

    public void choisirPreparation(PreparationFicheDD52 preparation, Instant instant) {
        var nouvelles = donnees().avecPreparation(preparation);
        var erreurs = FinalisationDD52.manquants(nouvelles);
        require(erreurs.isEmpty(), String.join(" ", erreurs)); // vérifier avant toute mutation
        enregistrer(nouvelles, details.abilities(), instant);
    }

    public void sauvegarderPreparation(PreparationFicheDD52 preparation, Instant instant) {
        require(preparation != null, "La préparation est obligatoire.");
        var nouvelles = donnees().avecPreparation(preparation);
        ReglesPreparationProgressiveDD52.verifier(nouvelles);
        enregistrer(nouvelles, details.abilities(), instant);
    }

    @Override public Systeme system() { return FabriqueSystemeDD52e.INSTANCE.getSysteme(); }
    @Override public boolean noyauComplet() { return details.complete(); }

    @Override public EtapeCreationDD52 nextStep() {
        return EtapeCreationDD52.prochaine(this);
    }

    @Override public void modifierMetadonnees(MetadonneesCreationPersonnage metadonnees) {
        require(status() != StatutCreationPersonnage.FINALIZED, "Une création finalisée est clôturée.");
        require(metadonnees != null && metadonnees.id().equals(id())
                && metadonnees.createdAt().equals(createdAt()), "Les métadonnées doivent concerner la même création.");
        require(metadonnees.status() != StatutCreationPersonnage.CORE_VALIDATED || details.complete(),
                "Le noyau de la création est incomplet.");
        this.metadonnees = metadonnees;
    }

    // Valeur imposée par les règles de niveau 1 ; conserver l’accesseur public.
    @SuppressWarnings("SameReturnValue")
    public int niveau() { return 1; }
    // Valeur imposée par les règles de niveau 1 ; conserver l’accesseur public.
    @SuppressWarnings("SameReturnValue")
    public int experience() { return 0; }

    public CreationPersonnageDD52 choisirClasse(ClassePersonnageDD52 classe, Instant instant) {
        require(classe != null, "La classe est obligatoire.");
        return enregistrer(donnees().avecClasse(classe, details.abilities()), details.abilities(), instant);
    }

    public CreationPersonnageDD52 choisirHistorique(HistoriqueDD52 historique, Instant instant) {
        require(historique != null, "L'historique est obligatoire.");
        require(details.origin() != null, "Choisir la classe avant l'historique.");
        var caracteristiques = details.abilities();
        if (caracteristiques != null && !historique.abilities().containsAll(caracteristiques.bonuses().keySet())) caracteristiques = null;
        return enregistrer(donnees().avecHistorique(historique, caracteristiques), caracteristiques, instant);
    }

    public CreationPersonnageDD52 choisirEspece(EspeceDD52 espece, Instant instant) {
        require(espece != null, "L'espèce est obligatoire.");
        require(details.origin() != null, "Choisir la classe avant l'espèce.");
        return enregistrer(donnees().avecEspece(espece, details.abilities()), details.abilities(), instant);
    }

    public CreationPersonnageDD52 choisirOrigine(OrigineDD52 origine, Instant instant) {
        require(origine != null && origine.complete(), "L'historique et l'espèce sont obligatoires.");
        var caracteristiques = details.abilities();
        if (caracteristiques != null && !origine.background().abilities().containsAll(caracteristiques.bonuses().keySet())) caracteristiques = null;
        var donnees = donnees().avecClasse(origine.characterClass(), details.abilities())
                .avecHistorique(origine.background(), caracteristiques).avecEspece(origine.species(), caracteristiques);
        return enregistrer(donnees, caracteristiques, instant);
    }

    public void tirerCaracteristiques(java.util.List<java.util.List<Integer>> tirages, Instant instant) {
        require(donnees().classe() != null, "Choisir la classe avant de tirer les caractéristiques.");
        enregistrer(donnees().avecTirages(tirages), null, instant);
    }

    public CreationPersonnageDD52 choisirCaracteristiques(CaracteristiquesDD52 caracteristiques, Instant instant) {
        require(caracteristiques != null, "Les caractéristiques sont obligatoires.");
        require(details.origin() != null && details.origin().complete(), "Compléter l'origine avant les caractéristiques.");
        // Les dés sont produits par le carnet, puis validés par CaracteristiquesDD52.
        var donnees = caracteristiques.methode() == MethodeCaracteristiquesDD52.TIRAGE_AUX_DES
                ? donnees().avecTirages(caracteristiques.tirages()) : donnees();
        return enregistrer(donnees.avecCaracteristiques(caracteristiques), caracteristiques, instant);
    }

    public void choisirCompetencesClasse(Set<String> competences, Instant instant) {
        require(details.origin() != null && competences != null && !competences.isEmpty(), "Choisir la classe puis ses compétences.");
        require(donnees().preparation() == null || java.util.Collections.disjoint(
                competences, donnees().preparation().capacites().competencesEspece()),
                "Choisir des compétences de classe qui ne sont pas déjà maîtrisées par l’espèce.");
        enregistrer(donnees().avecCompetencesClasse(competences), details.abilities(), instant);
    }
    public void choisirLangues(Set<String> langues, Instant instant) {
        require(details.origin() != null && langues != null && langues.size() == 2, "Choisir deux langues après la classe.");
        enregistrer(donnees().avecLangues(langues), details.abilities(), instant);
    }
    public void choisirEquipementHistorique(String option, Instant instant) {
        require(donnees().historique() != null && option != null, "Choisir l'historique avant son équipement.");
        var equipement = donnees().historique().configuration().equipementsProposes().stream().filter(e -> e.identifiant().equals(option)).findFirst()
                .orElseThrow(() -> new fr.gestionpersonnage.domain.ViolationRegles("Choisir une option d'équipement proposée par l'historique."));
        enregistrer(donnees().avecEquipementHistorique(equipement), details.abilities(), instant);
    }

    public void choisirMaitrisesOrigines(Set<String> competences, PreparationFicheDD52 preparation, Instant instant) {
        require(competences != null && preparation != null, "Renseigner les compétences et les choix de maîtrises.");
        var nouvelles = donnees().avecCompetencesClasse(competences).avecPreparation(preparation);
        ReglesPreparationProgressiveDD52.verifier(nouvelles);
        ProgressionDD52.verifierMaitrises(nouvelles);
        enregistrer(nouvelles, details.abilities(), instant);
    }
    public void choisirEquipementOrigines(String option, PreparationFicheDD52 preparation, Instant instant) {
        require(donnees().historique() != null && preparation != null, "Choisir l'historique et les équipements.");
        var lot = donnees().historique().configuration().equipementsProposes().stream().filter(e -> e.identifiant().equals(option)).findFirst()
                .orElseThrow(() -> new fr.gestionpersonnage.domain.ViolationRegles("Choisir une option d'équipement proposée par l'historique."));
        var nouvelles = donnees().avecEquipementHistorique(lot).avecPreparation(preparation);
        ReglesPreparationProgressiveDD52.verifier(nouvelles);
        ProgressionDD52.verifierMaitrises(nouvelles);
        ProgressionDD52.verifierEquipement(nouvelles);
        enregistrer(nouvelles, details.abilities(), instant);
    }
    public ValeursCalculeesDD52 calculerValeurs() {
        return DonjonsEtDragons.calculate(details);
    }


    @Override public void appliquerChoix(ChoixPersonnage choix, Instant instant) {
        require(choix != null, "Le choix est obligatoire.");
        switch (choix) {
            case ChoixMaitrisesOriginesDD52 decision -> choisirMaitrisesOrigines(decision.competences(), decision.preparation(), instant);
            case ChoixEquipementOriginesDD52 decision -> choisirEquipementOrigines(decision.optionHistorique(), decision.preparation(), instant);
            case ChoixCompetencesClasseDD52 decision -> choisirCompetencesClasse(decision.competences(), instant);
            case ChoixLanguesDD52 decision -> choisirLangues(decision.langues(), instant);
            case ChoixEquipementHistoriqueDD52 decision -> choisirEquipementHistorique(decision.option(), instant);
            case ChoixPreparationDD52 decision -> choisirPreparation(decision.preparation(), instant);
            case ChoixPreparationPartielleDD52 decision -> sauvegarderPreparation(decision.preparation(), instant);
            case ChoixClasse decision -> choisirClasse(decision.classe(), instant);
            case ChoixHistorique decision -> choisirHistorique(decision.historique(), instant);
            case ChoixEspece decision -> choisirEspece(decision.espece(), instant);
            case ChoixCaracteristiques decision -> choisirCaracteristiques(decision.caracteristiques(), instant);
            default -> throw new fr.gestionpersonnage.domain.ViolationRegles("Ce choix ne correspond pas au système de la création.");
        }
    }

    /** Compatibilité avec un appel indiquant explicitement l'étape à renseigner. */
    @Override public void complete(fr.gestionpersonnage.domain.creation.EtapeCreation etape, ChoixPersonnage choix) {
        require(choix != null, "Le choix est obligatoire.");
        var attendue = switch (choix) {
            case ChoixMaitrisesOriginesDD52 ignored -> EtapeCreationDD52.MAITRISES_ORIGINES;
            case ChoixEquipementOriginesDD52 ignored -> EtapeCreationDD52.EQUIPEMENT_ORIGINES;
            case ChoixPreparationDD52 ignored -> EtapeCreationDD52.FINALISATION;
            case ChoixPreparationPartielleDD52 ignored -> EtapeCreationDD52.FINALISATION;
            case ChoixClasse ignored -> EtapeCreationDD52.CLASSE;
            case ChoixCompetencesClasseDD52 ignored -> EtapeCreationDD52.BONUS_COMPETENCES;
            case ChoixLanguesDD52 ignored -> EtapeCreationDD52.LANGUES;
            case ChoixEquipementHistoriqueDD52 ignored -> EtapeCreationDD52.EQUIPEMENT_HISTORIQUE;
            case ChoixHistorique ignored -> EtapeCreationDD52.HISTORIQUE;
            case ChoixEspece ignored -> EtapeCreationDD52.ESPECE;
            case ChoixCaracteristiques ignored -> EtapeCreationDD52.CARACTERISTIQUES;
            default -> throw new fr.gestionpersonnage.domain.ViolationRegles("Ce choix ne correspond pas au système de la création.");
        };
        require(etape == attendue, "Le choix ne correspond pas à l'étape indiquée.");
        appliquerChoix(choix, Instant.now().truncatedTo(java.time.temporal.ChronoUnit.MICROS));
    }

    private CreationPersonnageDD52 enregistrer(DonneesCreationDD52 donnees, CaracteristiquesDD52 caracteristiques, Instant instant) {
        return enregistrer(new ChoixDD52(new OrigineDD52(donnees.classe(), donnees.espece(), donnees.historique()), caracteristiques, donnees), instant);
    }

    private CreationPersonnageDD52 enregistrer(ChoixDD52 nouveauxChoix, Instant instant) {
        require(status() != StatutCreationPersonnage.FINALIZED, "Une création finalisée est clôturée.");
        var nouvellesMetadonnees = metadonnees.modifierChoix(instant);
        this.details = nouveauxChoix;
        this.metadonnees = nouvellesMetadonnees;
        return this;
    }
}

