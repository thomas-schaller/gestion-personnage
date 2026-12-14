package fr.gestionpersonnage.domain.anneauunique2.creation;

import java.time.Instant;
import java.util.EnumMap;
import java.util.Set;

import fr.gestionpersonnage.domain.Systeme;
import static fr.gestionpersonnage.domain.ViolationRegles.require;
import fr.gestionpersonnage.domain.creation.ChoixPersonnage;
import fr.gestionpersonnage.domain.creation.MetadonneesCreationPersonnage;
import fr.gestionpersonnage.domain.creation.StatutCreationPersonnage;
import fr.gestionpersonnage.domain.anneauunique2.*;
import java.util.List;
import java.util.Map;

/** Création en cours de l'Anneau Unique v2 ; les choix peuvent être incomplets. */
public final class CreationPersonnageAnneauUnique2 implements fr.gestionpersonnage.domain.creation.CreationPersonnage {
    private MetadonneesCreationPersonnage metadonnees;
    private Choix details;

    public CreationPersonnageAnneauUnique2(MetadonneesCreationPersonnage metadonnees, Choix details) {
        require(metadonnees != null && details != null, "Les métadonnées et les choix Anneau Unique sont obligatoires.");
        require(metadonnees.status() != StatutCreationPersonnage.CORE_VALIDATED || details.complete(), "Le noyau de la création est incomplet.");
        this.metadonnees = metadonnees;
        this.details = details;
        require(metadonnees.status() != StatutCreationPersonnage.FINALIZED || estTerminee(), "Un parcours finalisé doit contenir tous les choix valides.");
    }

    @Override public MetadonneesCreationPersonnage metadonnees() { return metadonnees; }
    public Choix details() { return details; }
    public DonneesCreation donnees() { return details.donnees(); }

    @Override public boolean estTerminee() {
        if (!ReglesFinalisation.manques(this).isEmpty()) return false;
        try {
            ReglesFinalisation.verifier(donnees(), details.origin().calling());
            return true;
        } catch (fr.gestionpersonnage.domain.ViolationRegles e) {
            return false;
        }
    }

    @Override public FichePersonnageAnneauUnique2 finaliser() {
        return ReglesFinalisation.finaliser(this);
    }

    @Override public Systeme system() { return FabriqueSysteme.INSTANCE.getSysteme(); }
    @Override public boolean noyauComplet() { return details.complete(); }

    @Override public EtapeCreation nextStep() {
        return EtapeCreation.prochaine(this);
    }

    @Override public void modifierMetadonnees(MetadonneesCreationPersonnage metadonnees) {
        require(status() != StatutCreationPersonnage.FINALIZED, "La création est déjà finalisée.");
        require(metadonnees != null && metadonnees.id().equals(id())
                && metadonnees.createdAt().equals(createdAt()), "Les métadonnées doivent concerner la même création.");
        require(metadonnees.status() != StatutCreationPersonnage.CORE_VALIDATED || details.complete(),
                "Le noyau de la création est incomplet.");
        this.metadonnees = metadonnees;
    }

    public CreationPersonnageAnneauUnique2 choisirCulture(CultureCreation culture, Instant instant) {
        require(culture != null, "La culture est obligatoire.");
        var donnees = DonneesCreation.depuis(culture).avecAge(donnees().age());
        return enregistrer(new Choix(new Origine(culture, null), null, donnees), instant);
    }

    public CreationPersonnageAnneauUnique2 choisirVocation(Vocation vocation, Instant instant) {
        require(vocation != null, "La vocation est obligatoire.");
        require(details.origin() != null, "Choisir la culture avant la vocation.");
        return enregistrer(new Choix(new Origine(details.origin().culture(), vocation), details.attributeSet(), donnees().avecPreparation(donnees().preparation().avecVocation(Set.of(), null))), instant);
    }

    public CreationPersonnageAnneauUnique2 choisirOrigine(Origine origine, Instant instant) {
        require(origine != null && origine.calling() != null, "La culture et la vocation sont obligatoires.");
        var donnees = DonneesCreation.depuis(origine.culture()).avecAge(donnees().age());
        return enregistrer(new Choix(origine, null, donnees), instant);
    }

    public CreationPersonnageAnneauUnique2 choisirAttributs(Integer profilCulturel, Instant instant) {
        require(profilCulturel != null, "Le profil culturel est obligatoire.");
        require(details.origin() != null, "Choisir la culture avant les attributs.");
        var culture = details.origin().culture();
        require(profilCulturel >= 1 && profilCulturel <= culture.presets().size(), "Choisir un profil proposé par la culture.");
        var attributs = culture.presets().get(profilCulturel - 1);
        attributs = ajusterAttributs(attributs, null, donnees().preparation().bonusCulturel());
        var donnees = donnees().avecAttributs(attributs, culture.calculerCaracteristiques(attributs));
        return enregistrer(new Choix(details.origin(), profilCulturel, donnees), instant);
    }

    // Le retour permet aux clients du domaine d’enchaîner les décisions.
    @SuppressWarnings("UnusedReturnValue")
    public CreationPersonnageAnneauUnique2 choisirCompetencesCulturelles(ChoixCompetencesCulturelles choix, Instant instant) {
        require(details.origin() != null, "Choisir la culture avant les compétences.");
        require(choix != null && choix.favorite() != null && choix.combatPrincipal() != null && choix.combatSecondaire() != null,
                "Renseigner la compétence favorite et les deux compétences de combat.");
        var regles = details.origin().culture().reglesCulturelles();
        require(regles.favoritesProposees().contains(choix.favorite()), "Choisir une compétence favorite proposée par la culture.");
        require(regles.combatsPrincipauxProposes().contains(choix.combatPrincipal()), "Choisir une compétence de combat principale proposée par la culture.");
        require(choix.combatSecondaire().isEstCompetenceCombat() && choix.combatSecondaire() != choix.combatPrincipal(),
                "Choisir une autre compétence de combat au rang un.");
        var rangs = new EnumMap<Competence, RangCompetence>(Competence.class);
        rangs.putAll(regles.competencesInitiales());
        rangs.put(choix.combatPrincipal(), RangCompetence.APPRENTI);
        rangs.put(choix.combatSecondaire(), RangCompetence.NOVICE);
        return enregistrer(new Choix(details.origin(), details.attributeSet(),
                donnees().avecCompetences(rangs, Set.of(choix.favorite())).avecPreparation(donnees().preparation()
                        .avecExperience(Map.of()).avecEquipement(null, List.of()).avecRecompense(null))), instant);
    }

    // Le retour permet aux clients du domaine d’enchaîner les décisions.
    @SuppressWarnings("UnusedReturnValue")
    public CreationPersonnageAnneauUnique2 choisirParticularites(Set<String> particularites, Instant instant) {
        require(details.origin() != null, "Choisir la culture avant les particularités.");
        require(particularites==null || particularites.stream().allMatch(java.util.Objects::nonNull),"Particularité nulle interdite.");
        if(particularites!=null) particularites=particularites.stream().map(TraductionsAnneauUnique::libelle).collect(java.util.stream.Collectors.toUnmodifiableSet());
        require(particularites != null && particularites.size() == 2
                && particularites.stream().allMatch(p -> p != null && !p.isBlank())
                && details.origin().culture().reglesCulturelles().particularitesProposees().containsAll(particularites),
                "Choisir deux particularités distinctes proposées par la culture.");
        return enregistrer(new Choix(details.origin(), details.attributeSet(), donnees().avecParticularites(particularites)), instant);
    }

    // Le retour permet aux clients du domaine d’enchaîner les décisions.
    @SuppressWarnings("UnusedReturnValue")
    public CreationPersonnageAnneauUnique2 choisirAge(Integer age, Instant instant) {
        require(details.origin() != null, "Choisir la culture avant l'âge.");
        require(age != null && age > 0, "L'âge doit être positif.");
        return enregistrer(new Choix(details.origin(), details.attributeSet(), donnees().avecAge(age)), instant);
    }

    private Attributs ajusterAttributs(Attributs base, Caracteristique ancien, Caracteristique nouveau) {
        return new Attributs(base.corps() - (ancien == Caracteristique.CORPS ? 1 : 0) + (nouveau == Caracteristique.CORPS ? 1 : 0),
                base.coeur() - (ancien == Caracteristique.COEUR ? 1 : 0) + (nouveau == Caracteristique.COEUR ? 1 : 0),
                base.esprit() - (ancien == Caracteristique.ESPRIT ? 1 : 0) + (nouveau == Caracteristique.ESPRIT ? 1 : 0));
    }

    public void choisirAvantageCulturel(Caracteristique attribut, Instant instant) {
        require(details.origin() != null && AvantageCulturel.depuis(donnees().avantageCulturel()) == AvantageCulturel.ROIS_DES_HOMMES && attribut != null,
                "Choisir un attribut à augmenter pour les Rôdeurs du Nord.");
        var d = donnees();
        if (d.attributs() != null) {
            var valeurs = ajusterAttributs(d.attributs(), d.preparation().bonusCulturel(), attribut);
            var anciennes = d.caracteristiquesDerivees();
            d = d.avecAttributs(valeurs, new CaracteristiquesDerivees(anciennes.enduranceMax() + valeurs.corps() - d.attributs().corps(),
                    anciennes.espoirMax() + valeurs.coeur() - d.attributs().coeur(), anciennes.paradeDeBase() + valeurs.esprit() - d.attributs().esprit()));
        }
        enregistrer(new Choix(details.origin(), details.attributeSet(), d.avecPreparation(d.preparation().avecBonus(attribut))), instant);
    }

    private void preparer(PreparationFiche preparation, Instant instant) {
        require(details.origin() != null, "Choisir la culture avant de préparer la fiche.");
        enregistrer(new Choix(details.origin(), details.attributeSet(), donnees().avecPreparation(preparation)), instant);
    }

    public ValeursCalculees calculerValeurs() {
        return ReglesCreation.calculate(details);
    }


    @Override public void appliquerChoix(ChoixPersonnage choix, Instant instant) {
        require(choix != null, "Le choix est obligatoire.");
        switch (choix) {
            case ChoixCulture decision -> choisirCulture(decision.culture(), instant);
            case ChoixProfilAttributs decision -> choisirAttributs(decision.numeroProfil(), instant);
            case ChoixVocation decision -> choisirVocation(decision.vocation(), instant);
            case ChoixCompetencesCulturelles decision -> choisirCompetencesCulturelles(decision, instant);
            case ChoixParticularites decision -> choisirParticularites(decision.particularites(), instant);
            case ChoixAge decision -> choisirAge(decision.age(), instant);
            case ChoixAvantageCulturel decision -> choisirAvantageCulturel(decision.attribut(), instant);
            case ChoixAptitudesVocation decision -> preparer(donnees().preparation().avecVocation(decision.favorites(), decision.ennemi()), instant);
            case ChoixExperience decision -> preparer(donnees().preparation().avecExperience(decision.rangs()).avecEquipement(null, List.of()).avecRecompense(null), instant);
            case ChoixEquipement decision -> {
                var equipement = decision.resoudre();
                require(donnees().niveauDeVie()!=null,"Choisir la culture avant l'équipement.");
                CatalogueEquipement.verifierAcces(equipement,donnees().niveauDeVie(),ReglesFinalisation.rangsFinaux(donnees()));
                preparer(donnees().preparation().avecEquipement(equipement, decision.objetsUtiles()).avecRecompense(null), instant);
            }
            case ChoixLangues decision -> preparer(donnees().preparation().avecLangues(decision.langues()),instant);
            case ChoixMonture decision -> preparer(donnees().preparation().avecMonture(decision),instant);
            case ChoixVertu decision -> preparer(donnees().preparation().avecVertu(decision), instant);
            case ChoixRecompense decision -> preparer(donnees().preparation().avecRecompense(decision), instant);
            default -> throw new fr.gestionpersonnage.domain.ViolationRegles("Ce choix ne correspond pas au système de la création.");
        }
    }

    /** Compatibilité avec un appel indiquant explicitement l'étape à renseigner. */
    @Override public void complete(fr.gestionpersonnage.domain.creation.EtapeCreation etape, ChoixPersonnage choix) {
        require(choix != null, "Le choix est obligatoire.");
        var attendue = switch (choix) {
            case ChoixCulture ignored -> EtapeCreation.CULTURE;
            case ChoixProfilAttributs ignored -> EtapeCreation.ATTRIBUTS;
            case ChoixVocation ignored -> EtapeCreation.VOCATION;
            case ChoixCompetencesCulturelles ignored -> EtapeCreation.RANGS_COMPETENCES;
            case ChoixParticularites ignored -> EtapeCreation.PARTICULARITES;
            case ChoixAge ignored -> EtapeCreation.NOM_AGE;
            case ChoixAvantageCulturel ignored -> EtapeCreation.AVANTAGE_CULTUREL;
            case ChoixAptitudesVocation ignored -> EtapeCreation.APTITUDES_VOCATION;
            case ChoixExperience ignored -> EtapeCreation.EXPERIENCE_ACQUISE;
            case ChoixEquipement ignored -> EtapeCreation.EQUIPEMENT_DEPART;
            case ChoixLangues ignored -> EtapeCreation.LANGUES_OPTIONNELLES;
            case ChoixMonture ignored -> EtapeCreation.MONTURE;
            case ChoixVertu ignored -> EtapeCreation.VERTU;
            case ChoixRecompense ignored -> EtapeCreation.RECOMPENSE;
            default -> throw new fr.gestionpersonnage.domain.ViolationRegles("Ce choix ne correspond pas au système de la création.");
        };
        require(etape == attendue, "Le choix ne correspond pas à l'étape indiquée.");
        appliquerChoix(choix, Instant.now().truncatedTo(java.time.temporal.ChronoUnit.MICROS));
    }

    private CreationPersonnageAnneauUnique2 enregistrer(Choix nouveauxChoix, Instant instant) {
        require(status() != StatutCreationPersonnage.FINALIZED, "La création est déjà finalisée.");
        ReglesFinalisation.verifier(nouveauxChoix.donnees(), nouveauxChoix.origin() == null ? null : nouveauxChoix.origin().calling());
        var nouvellesMetadonnees = metadonnees.modifierChoix(instant);
        this.details = nouveauxChoix;
        this.metadonnees = nouvellesMetadonnees;
        return this;
    }
}
