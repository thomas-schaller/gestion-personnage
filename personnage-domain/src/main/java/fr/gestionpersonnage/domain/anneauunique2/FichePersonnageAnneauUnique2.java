package fr.gestionpersonnage.domain.anneauunique2;

import java.util.Objects;

import fr.gestionpersonnage.domain.FichePersonnage;
import fr.gestionpersonnage.domain.Systeme;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Fiche mutable de jeu ; les configurations et les étapes de création restent séparées. */
public final class FichePersonnageAnneauUnique2 implements FichePersonnage {
    private Caracteristique seuilAmeliore;
    private String nom;
    private int age;
    private Culture culture;
    private String avantageCulturel;
    private Attributs attributs;
    private CaracteristiquesDerivees caracteristiquesDerivees;
    private int endurance;
    private int espoir;
    private int chargeSupplementaire;
    private int fatigue;
    private int valeurOmbre;
    private int cicatricesOmbre;
    private Blessure blessure;
    private Map<Competence, RangCompetence> competences;
    private Set<Competence> competencesFavorites;
    private Set<String> particularites;
    private Vocation vocation;
    private Set<String> defautsOmbre = Set.of();
    private int experienceAcquise;
    private Map<String, Integer> depensesExperience;
    private int pointsCompetence;
    private int pointsAventure;
    private List<String> equipement;
    private EquipementCombat equipementCombat = EquipementCombat.sansEquipement();
    private int bonusParadeAutres;
    private int bonusProtectionAutres;
    private int vaillance;
    private int sagesse;
    private List<String> recompenses;
    private List<String> vertus;
    private NiveauDeVie niveauDeVie;
    private int tresor;
    private Set<String> langues;
    private Monture monture;
    public Monture getMonture() { return monture; }
    public void setMonture(Monture monture) { this.monture=monture; }
    private String histoire;
    private Compagnie compagnie;
    private FichePersonnageAnneauUnique2 compagnonDeCommunaute;

    public FichePersonnageAnneauUnique2(
            String nom, int age, Culture culture, String avantageCulturel, Attributs attributs,
            CaracteristiquesDerivees caracteristiquesDerivees, int endurance, int espoir, int parade,
            Map<Competence, RangCompetence> competences, Set<String> particularites, Vocation vocation,
            int experienceAcquise, Map<String, Integer> depensesExperience, List<String> equipement,
            int vaillance, int sagesse, List<String> recompenses, List<String> vertus,
            Set<Competence> competencesFavorites, EquipementCombat equipementCombat,
            NiveauDeVie niveauDeVie, Set<String> langues, String histoire) {
        setNom(nom);
        setAge(age);
        setCulture(culture);
        setAvantageCulturel(avantageCulturel);
        setAttributs(attributs);
        setCaracteristiquesDerivees(caracteristiquesDerivees);
        setEndurance(endurance);
        setEspoir(espoir);
        setEquipementCombat(equipementCombat);
        setParade(parade);
        setCompetences(competences);
        setCompetencesFavorites(competencesFavorites);
        setParticularites(particularites);
        setVocation(vocation);
        modifierExperience(experienceAcquise, depensesExperience);
        setEquipement(equipement);
        setVaillance(vaillance);
        setSagesse(sagesse);
        setRecompenses(recompenses);
        setVertus(vertus);
        setNiveauDeVie(niveauDeVie);
        setLangues(langues);
        setHistoire(histoire);
    }

    @Override public String nom() { return nom; }
    @Override public int getAge() { return age; }
    @Override public Systeme systeme() { return FabriqueSysteme.INSTANCE.getSysteme(); }
    public Culture culture() { return culture; }
    public String avantageCulturel() { return avantageCulturel; }
    public Attributs attributs() { return attributs; }
    public CaracteristiquesDerivees caracteristiquesDerivees() { return caracteristiquesDerivees; }
    public int getEndurance() { return endurance; }
    public int getEspoir() { return espoir; }
    public int enduranceMax() { return caracteristiquesDerivees.enduranceMax(); }
    public int espoirMax() { return caracteristiquesDerivees.espoirMax(); }
    public int paradeDeBase() { return caracteristiquesDerivees.paradeDeBase(); }
    public SeuilsReussite getSeuilsReussite() {
        var seuils = SeuilsReussite.depuis(attributs);
        return new SeuilsReussite(seuils.corps() - (seuilAmeliore == Caracteristique.CORPS ? 1 : 0),
                seuils.coeur() - (seuilAmeliore == Caracteristique.COEUR ? 1 : 0),
                seuils.esprit() - (seuilAmeliore == Caracteristique.ESPRIT ? 1 : 0));
    }
    public Caracteristique getSeuilAmeliore() { return seuilAmeliore; }
    public void setSeuilAmeliore(Caracteristique seuil) { this.seuilAmeliore = seuil; }
    public AvantageCulturel getEffetCulturel() { return AvantageCulturel.depuis(avantageCulturel); }
    public boolean estJetVaillanceFavori() { return getEffetCulturel().vaillanceFavorite(); }
    public boolean estJetSagesseFavori() { return getEffetCulturel().sagesseFavorite(); }
    public int getBonusDesContreAvarice() { return getEffetCulturel().bonusDesContreAvarice(); }
    public int getBonusCommunaute() { return getEffetCulturel().bonusCommunaute(); }
    public int getBonusDegatsCoupPuissant() { return vertus.contains(Vertu.DOUR_HANDED.name()) ? 1 : 0; }
    public int getBonusDeDestinPerforer() { return vertus.contains(Vertu.DOUR_HANDED.name()) ? 1 : 0; }
    public boolean peutObtenirReussiteMagique(Competence competence) {
        return getEffetCulturel() == AvantageCulturel.TALENT_ELFIQUE && competence != null && !competence.isEstCompetenceCombat()
                && getCompetence(competence).getValeur() > 0 && espoir > 0 && !estMelancolique();
    }
    public void obtenirReussiteMagique(Competence competence) {
        require(peutObtenirReussiteMagique(competence), "La réussite magique exige le talent elfique, une compétence entraînée et de l'Espoir hors mélancolie.");
        espoir--;
    }
    public void retirerOmbreEnCommunaute(int points) {
        require(points >= 0 && points <= valeurOmbre && (getEffetCulturel() != AvantageCulturel.TALENT_ELFIQUE || points <= 1), "Retrait d'Ombre non autorisé.");
        valeurOmbre -= points;
    }
    public int limiteRecuperationEspoir(boolean yule) {
        if (yule) return espoirMax();
        return getEffetCulturel() == AvantageCulturel.ROIS_DES_HOMMES ? attributs.coeur() / 2 + attributs.coeur() % 2 : attributs.coeur();
    }
    /** Bonus au résultat de protection, sans modifier le nombre de dés. */
    public int getBonusJetProtection() {
        return (equipementCombat.armure() != null && equipementCombat.armure().qualites().contains(Recompense.CLOSE_FITTING.name()) ? 2 : 0)
                + (equipementCombat.casque() != null && equipementCombat.casque().qualites().contains(Recompense.CLOSE_FITTING.name()) ? 2 : 0);
    }
    public Set<String> particularites() { return particularites; }
    public Vocation vocation() { return vocation; }
    public String getVoieOmbre() { return vocation.getVoieOmbre(); }
    public Set<String> getDefautsOmbre() { return defautsOmbre; }
    public int experienceAcquise() { return experienceAcquise; }
    public Map<String, Integer> depensesExperience() { return depensesExperience; }
    public int getPointsCompetence() { return pointsCompetence; }
    public int getPointsAventure() { return pointsAventure; }
    public List<String> equipement() { return equipement; }
    public EquipementCombat getEquipementCombat() { return equipementCombat; }
    public int vaillance() { return vaillance; }
    public int sagesse() { return sagesse; }
    public List<String> recompenses() { return recompenses; }
    public List<String> vertus() { return vertus; }
    public NiveauDeVie getNiveauDeVie() { return niveauDeVie; }
    public int getTresor() { return tresor; }
    public Set<String> getLangues() { return langues; }
    public String getHistoire() { return histoire; }
    public Compagnie getCompagnie() { return compagnie; }
    public FichePersonnageAnneauUnique2 getCompagnonDeCommunaute() { return compagnonDeCommunaute; }
    public int getFatigue() { return fatigue; }
    /** Ombre temporaire ; les cicatrices sont suivies séparément. */
    public int getValeurOmbre() { return valeurOmbre; }
    // API publique conservée pour les clients et les extensions du domaine.
    @SuppressWarnings("unused")
    public int getCicatricesOmbre() { return cicatricesOmbre; }
    public int getOmbreTotale() { return Math.addExact(valeurOmbre, cicatricesOmbre); }
    public Blessure getBlessure() { return blessure; }
    public boolean estBlesse() { return blessure != null; }
    public boolean estInconscient() { return endurance == 0; }
    // API publique conservée pour les clients et les extensions du domaine.
    @SuppressWarnings("unused")
    public int getChargeSupplementaire() { return chargeSupplementaire; }
    /** Charge des pièces de combat portées et des autres charges saisies, hors fatigue. */
    public int getCharge() { return Math.addExact(chargeSupplementaire, chargeEquipementCulturelle()); }
    private int chargeEquipementCulturelle() {
        long charge = equipementCombat.armes().stream().mapToLong(Arme::charge).sum();
        if (equipementCombat.armure() != null) charge += getEffetCulturel().chargeArmure(equipementCombat.armure().charge());
        if (equipementCombat.casque() != null) charge += getEffetCulturel().chargeArmure(equipementCombat.casque().charge());
        if (equipementCombat.bouclier() != null) charge += equipementCombat.bouclier().charge();
        return Math.toIntExact(charge);
    }
    public int getChargeTotale() { return Math.addExact(getCharge(), fatigue); }
    public int getParade() { return Math.addExact(Math.addExact(paradeDeBase(), equipementCombat.bonusParade()), bonusParadeAutres); }
    /** Protection exprimée en nombre de dés de maîtrise. */
    public int getProtection() { return Math.addExact(equipementCombat.protection(), bonusProtectionAutres); }
    // API publique conservée pour les clients et les extensions du domaine.
    @SuppressWarnings("unused")
    public int getBonusParadeAutres() { return bonusParadeAutres; }
    // API publique conservée pour les clients et les extensions du domaine.
    @SuppressWarnings("unused")
    public int getBonusProtectionAutres() { return bonusProtectionAutres; }

    @Override public void setNom(String nom) {
        String valide = texteObligatoire(nom);
        require(valide.length() <= 120, "Le nom ne doit pas dépasser 120 caractères.");
        this.nom = valide;
    }

    @Override public void setAge(int age) {
        require(age > 0, "L'âge doit être positif.");
        this.age = age;
    }

    public void setCulture(Culture culture) {
        require(culture != null, "La culture est obligatoire.");
        this.culture = culture;
    }

    public void setAvantageCulturel(String avantageCulturel) { this.avantageCulturel = texteObligatoire(avantageCulturel); }

    public void setAttributs(Attributs attributs) {
        require(attributs != null, "Les attributs sont obligatoires.");
        this.attributs = attributs;
    }

    public void setCaracteristiquesDerivees(CaracteristiquesDerivees valeurs) {
        modifierCaracteristiquesEtRessources(valeurs, endurance, espoir);
    }

    /** Permet aussi une diminution des maxima et des ressources, sans état intermédiaire invalide. */
    public void modifierCaracteristiquesEtRessources(CaracteristiquesDerivees valeurs, int endurance, int espoir) {
        require(valeurs != null, "Les caractéristiques dérivées sont obligatoires.");
        require(endurance >= 0 && endurance <= valeurs.enduranceMax()
                && espoir >= 0 && espoir <= valeurs.espoirMax(), "Les ressources doivent être comprises entre zéro et leur maximum.");
        require((long) valeurs.paradeDeBase() + equipementCombat.bonusParade() + bonusParadeAutres >= 0,
                "La Parade effective ne peut pas être négative.");
        this.caracteristiquesDerivees = valeurs;
        this.endurance = endurance;
        this.espoir = espoir;
    }

    public void setEndurance(int endurance) {
        require(endurance >= 0 && endurance <= enduranceMax(), "L'Endurance doit être comprise entre zéro et son maximum.");
        this.endurance = endurance;
    }

    public void setEspoir(int espoir) {
        require(espoir >= 0 && espoir <= espoirMax(), "L'Espoir doit être compris entre zéro et son maximum.");
        this.espoir = espoir;
    }

    /** Saisie d'une Parade effective ; la différence avec base et bouclier devient le bonus autre. */
    public void setParade(int parade) {
        require(parade >= 0, "La Parade ne peut pas être négative.");
        this.bonusParadeAutres = Math.subtractExact(Math.subtractExact(parade, paradeDeBase()), equipementCombat.bonusParade());
    }

    public void setBonusParadeAutres(int bonus) {
        require((long) paradeDeBase() + equipementCombat.bonusParade() + bonus >= 0, "La Parade effective ne peut pas être négative.");
        this.bonusParadeAutres = bonus;
    }

    public void setBonusProtectionAutres(int bonus) {
        require(bonus >= 0, "Le bonus de protection ne peut pas être négatif.");
        this.bonusProtectionAutres = bonus;
    }

    public void setEquipementCombat(EquipementCombat equipementCombat) {
        require(equipementCombat != null, "L'équipement de combat doit être renseigné, même s'il est vide.");
        require((long) paradeDeBase() + equipementCombat.bonusParade() + bonusParadeAutres >= 0,
                "La Parade effective ne peut pas être négative.");
        this.equipementCombat = equipementCombat;
    }

    /** Charge non déjà portée par les armes, armure, casque et bouclier structurés. */
    public void setCharge(int charge) {
        require(charge >= 0, "La charge ne peut pas être négative.");
        this.chargeSupplementaire = charge;
    }

    public void setFatigue(int fatigue) {
        require(fatigue >= 0, "La fatigue ne peut pas être négative.");
        this.fatigue = fatigue;
    }

    public void setValeurOmbre(int valeurOmbre) {
        require(valeurOmbre >= 0, "L'Ombre ne peut pas être négative.");
        this.valeurOmbre = valeurOmbre;
    }

    public void setCicatricesOmbre(int cicatricesOmbre) {
        require(cicatricesOmbre >= 0, "Les cicatrices d'Ombre ne peuvent pas être négatives.");
        this.cicatricesOmbre = cicatricesOmbre;
    }

    public void setDefautsOmbre(Set<String> defauts) { this.defautsOmbre = copierEnsemble(defauts, true); }

    public void setBlessure(Blessure blessure) {
        require(blessure != null, "La blessure doit être renseignée ; utiliser guerirBlessure pour la retirer.");
        this.blessure = blessure;
    }

    public void guerirBlessure() { blessure = null; }

    public Map<Competence, RangCompetence> getCompetences() { return Map.copyOf(competences); }

    public RangCompetence getCompetence(Competence competence) {
        require(competence != null, "La compétence est obligatoire.");
        return competences.get(competence);
    }

    /** Les compétences non fournies sont explicitement non entraînées, au rang zéro. */
    public void setCompetences(Map<Competence, RangCompetence> valeurs) {
        require(valeurs != null && valeurs.keySet().stream().allMatch(Objects::nonNull)
                && valeurs.values().stream().allMatch(Objects::nonNull), "Les compétences et leurs rangs doivent être renseignés.");
        var copie = new EnumMap<Competence, RangCompetence>(Competence.class);
        for (var competence : Competence.values()) copie.put(competence, RangCompetence.AUCUNE);
        copie.putAll(valeurs);
        this.competences = copie;
    }

    public void setCompetences(Competence competence, RangCompetence rang) {
        require(competence != null && rang != null, "La compétence et son rang sont obligatoires.");
        competences.put(competence, rang);
    }

    public Set<Competence> getCompetencesFavorites() { return competencesFavorites; }
    public boolean estCompetenceFavorite(Competence competence) { return competencesFavorites.contains(competence); }

    public void setCompetencesFavorites(Set<Competence> favorites) {
        require(favorites != null && favorites.stream().allMatch(c -> c != null && !c.isEstCompetenceCombat()),
                "Seules les compétences communes peuvent être favorites.");
        this.competencesFavorites = Set.copyOf(favorites);
    }

    public void setParticularites(Set<String> particularites) { this.particularites = copierEnsemble(particularites, false); }

    public void setVocation(Vocation vocation) {
        require(vocation != null, "La vocation est obligatoire.");
        this.vocation = vocation;
    }

    public void setExperienceAcquise(int experienceAcquise) { modifierExperience(experienceAcquise, depensesExperience); }
    public void setDepensesExperience(Map<String, Integer> depenses) { modifierExperience(experienceAcquise, depenses); }

    public void modifierExperience(int totalAcquis, Map<String, Integer> depenses) {
        require(totalAcquis >= 0 && depenses != null
                && depenses.keySet().stream().allMatch(FichePersonnageAnneauUnique2::texteRenseigne)
                && depenses.values().stream().allMatch(v -> v != null && v >= 0)
                && depenses.values().stream().mapToLong(Integer::longValue).sum() <= totalAcquis,
                "Les dépenses ne peuvent pas dépasser les points d'expérience acquise.");
        var copie = Map.copyOf(depenses);
        this.experienceAcquise = totalAcquis;
        this.depensesExperience = copie;
    }

    public void setPointsCompetence(int points) {
        require(points >= 0, "Les points de Compétence ne peuvent pas être négatifs.");
        this.pointsCompetence = points;
    }

    public void setPointsAventure(int points) {
        require(points >= 0, "Les points d'Aventure ne peuvent pas être négatifs.");
        this.pointsAventure = points;
    }

    public void depenserPointsCompetence(int points) {
        require(points >= 0 && points <= pointsCompetence, "Solde de points de Compétence insuffisant.");
        pointsCompetence -= points;
    }

    public void depenserPointsAventure(int points) {
        require(points >= 0 && points <= pointsAventure, "Solde de points d'Aventure insuffisant.");
        pointsAventure -= points;
    }

    public void setEquipement(List<String> equipement) { this.equipement = copierListe(equipement, true); }

    public void setVaillance(int vaillance) {
        require(vaillance >= 1 && vaillance <= 6, "La Vaillance doit être comprise entre 1 et 6.");
        this.vaillance = vaillance;
    }

    public void setSagesse(int sagesse) {
        require(sagesse >= 1 && sagesse <= 6, "La Sagesse doit être comprise entre 1 et 6.");
        this.sagesse = sagesse;
    }

    public void setRecompenses(List<String> recompenses) { this.recompenses = copierListe(recompenses, false); }
    public void setVertus(List<String> vertus) { this.vertus = copierListe(vertus, false); }

    public void setNiveauDeVie(NiveauDeVie niveauDeVie) {
        require(niveauDeVie != null, "Le niveau de vie est obligatoire.");
        this.niveauDeVie = niveauDeVie;
    }

    public void setTresor(int tresor) {
        require(tresor >= 0, "Le trésor ne peut pas être négatif.");
        this.tresor = tresor;
    }

    public void setLangues(Set<String> langues) { this.langues = copierEnsemble(langues, false); }

    public void setHistoire(String histoire) {
        require(histoire != null, "Le champ histoire doit être renseigné, éventuellement vide.");
        this.histoire = histoire.strip();
    }

    public void setCompagnie(Compagnie compagnie) { this.compagnie = compagnie; }

    public void setCompagnonDeCommunaute(FichePersonnageAnneauUnique2 compagnon) {
        require(compagnon != this, "Un personnage ne peut pas être son propre compagnon de Communauté.");
        this.compagnonDeCommunaute = compagnon;
    }

    public boolean estEpuise() { return (long) endurance <= (long) getCharge() + fatigue; }
    public boolean estMelancolique() { return (long) espoir <= (long) valeurOmbre + cicatricesOmbre; }

    private static boolean texteRenseigne(String valeur) { return valeur != null && !valeur.isBlank(); }

    private static String texteObligatoire(String valeur) {
        require(texteRenseigne(valeur), "Le texte doit être renseigné.");
        return valeur.strip();
    }

    private static Set<String> copierEnsemble(Set<String> valeurs, boolean videAutorise) {
        require(valeurs != null && (videAutorise || !valeurs.isEmpty())
                && valeurs.stream().allMatch(FichePersonnageAnneauUnique2::texteRenseigne), "L'ensemble doit être renseigné et ses éléments non vides.");
        return Set.copyOf(valeurs);
    }

    private static List<String> copierListe(List<String> valeurs, boolean videAutorise) {
        require(valeurs != null && (videAutorise || !valeurs.isEmpty())
                && valeurs.stream().allMatch(FichePersonnageAnneauUnique2::texteRenseigne), "La liste doit être renseignée et ses éléments non vides.");
        return List.copyOf(valeurs);
    }
}
