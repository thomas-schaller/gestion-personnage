package fr.gestionpersonnage.domain.dnd52;

import java.util.Objects;

import fr.gestionpersonnage.domain.FichePersonnage;
import fr.gestionpersonnage.domain.Systeme;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Fiche D&D mutable ; chaque modification conserve les invariants de ses données. */
public final class FichePersonnageDD52 implements FichePersonnage {
    private final UUID id;
    private String nom;
    private int age;
    private ClassePersonnageDD52 classe;
    private int niveau;
    private int experience;
    private Set<String> formationsArmures;
    private HistoriqueDD52 historique;
    private EspeceDD52 espece;
    private Set<String> dons;
    private Set<String> maitrises;
    private List<String> equipement;
    private Set<String> langues;
    private String passe;
    private String present;
    private Map<CaracteristiqueDD52, Integer> caracteristiques;
    private String apparence;
    private String personnalite;
    private String alignement;
    private Set<String> aptitudesClasse;
    private Map<CaracteristiqueDD52, Integer> jetsSauvegarde;
    private Map<String, Integer> bonusCompetences;
    private int perceptionPassive;
    private int pointsVie;
    private int deVie;
    private int initiative;
    private int classeArmure;
    private List<String> armes;
    private List<String> sorts;
    private String genre;
    private MecaniqueFicheDD52 mecanique;
    private EtatRessourcesDD52 ressources;
    private boolean inspirationHeroique;
    private boolean rage;
    private String armePacte;
    private boolean armureMage;
    private boolean perceptionPierresActive;
    private int pointsVieTemporaires;
    private boolean remplacementTourElfiqueDisponible;
    private final Map<String,SourceMagieDD52> sourcesMagie = new java.util.TreeMap<>();
    private final Map<UUID,MecanismeGnomeDD52> mecanismes = new java.util.LinkedHashMap<>();
    private boolean sorcellerieInnee;
    private boolean reposCourtEffectue;
    private final Set<String> usagesDuTour = new java.util.HashSet<>();


    public FichePersonnageDD52(
            UUID id,
            String nom,
            int age,
            ClassePersonnageDD52 classe,
            int niveau,
            int experience,
            Set<String> formationsArmures,
            HistoriqueDD52 historique,
            EspeceDD52 espece,
            Set<String> dons,
            Set<String> maitrises,
            List<String> equipement,
            Set<String> langues,
            String passe,
            String present,
            Map<CaracteristiqueDD52, Integer> caracteristiques,
            String apparence,
            String personnalite,
            String alignement,
            Set<String> aptitudesClasse,
            Map<CaracteristiqueDD52, Integer> jetsSauvegarde,
            Map<String, Integer> bonusCompetences,
            int perceptionPassive,
            int pointsVie,
            int deVie,
            int initiative,
            int classeArmure,
            List<String> armes,
            List<String> sorts,
            String genre) {
        require(id != null, "L’identifiant de la fiche est obligatoire.");
        this.id = id;
        setNom(nom);
        setAge(age);
        setClasse(classe);
        setNiveau(niveau);
        setExperience(experience);
        setFormationsArmures(formationsArmures);
        setHistorique(historique);
        setEspece(espece);
        setDons(dons);
        setMaitrises(maitrises);
        setEquipement(equipement);
        setLangues(langues);
        setPasse(passe);
        setPresent(present);
        setCaracteristiques(caracteristiques);
        setApparence(apparence);
        setPersonnalite(personnalite);
        setAlignement(alignement);
        setAptitudesClasse(aptitudesClasse);
        setJetsSauvegarde(jetsSauvegarde);
        setBonusCompetences(bonusCompetences);
        setPerceptionPassive(perceptionPassive);
        setPointsVie(pointsVie);
        setDeVie(deVie);
        setInitiative(initiative);
        setClasseArmure(classeArmure);
        setArmes(armes);
        setSorts(sorts);
        setGenre(genre);
    }

    public UUID id() { return id; }
    @Override public String nom() { return nom; }
    public ClassePersonnageDD52 classe() { return classe; }
    public int niveau() { return niveau; }
    public int experience() { return experience; }
    public Set<String> formationsArmures() { return formationsArmures; }
    public HistoriqueDD52 historique() { return historique; }
    public EspeceDD52 espece() { return espece; }
    public Set<String> dons() { return dons; }
    public Set<String> maitrises() { return maitrises; }
    public List<String> equipement() { return equipement; }
    public Set<String> langues() { return langues; }
    public String passe() { return passe; }
    public String present() { return present; }
    public Map<CaracteristiqueDD52, Integer> caracteristiques() { return caracteristiques; }
    public String apparence() { return apparence; }
    public String personnalite() { return personnalite; }
    public String alignement() { return alignement; }
    public Set<String> aptitudesClasse() { return aptitudesClasse; }
    public Map<CaracteristiqueDD52, Integer> jetsSauvegarde() { return jetsSauvegarde; }
    public Map<String, Integer> bonusCompetences() { return bonusCompetences; }
    public int perceptionPassive() { return perceptionPassive; }
    public int pointsVie() { return pointsVie; }
    public int deVie() { return deVie; }
    public int initiative() { return initiative; }
    public int classeArmure() {
        return armureMage ? Math.max(classeArmure,13 + modificateurs().get(CaracteristiqueDD52.DEXTERITE) + (mecanique.bouclierEquipe() ? 2 : 0)) : classeArmure;
    }
    public List<String> armes() { return armes; }
    public List<String> sorts() { return sorts; }
    public String genre() { return genre; }

    @Override public void setNom(String nom) {
        String nomValide = texteObligatoire(nom);
        require(nomValide.length() <= 120, "Le nom ne doit pas dépasser 120 caractères.");
        this.nom = nomValide;
    }

    @Override public int getAge() { return age; }

    @Override public void setAge(int age) {
        require(age >= 1, "L'âge doit être positif.");
        this.age = age;
    }

    public void setClasse(ClassePersonnageDD52 classe) {
        require(classe != null, "La donnée classe est obligatoire.");
        this.classe = classe;
    }

    public void setNiveau(int niveau) {
        require(niveau >= 1, "Valeur invalide pour niveau : minimum 1.");
        this.niveau = niveau;
    }

    public void setExperience(int experience) {
        require(experience >= 0, "Valeur invalide pour experience : minimum 0.");
        this.experience = experience;
    }

    public void setFormationsArmures(Set<String> formationsArmures) {
        this.formationsArmures = copierEnsemble(formationsArmures, true);
    }

    public void setHistorique(HistoriqueDD52 historique) {
        require(historique != null, "La donnée historique est obligatoire.");
        this.historique = historique;
    }

    public void setEspece(EspeceDD52 espece) {
        require(espece != null, "La donnée espece est obligatoire.");
        this.espece = espece;
    }

    public void setDons(Set<String> dons) {
        this.dons = copierEnsemble(dons, false);
    }

    public void setMaitrises(Set<String> maitrises) {
        this.maitrises = copierEnsemble(maitrises, false);
    }

    public void setEquipement(List<String> equipement) {
        this.equipement = copierListe(equipement);
    }

    public void setLangues(Set<String> langues) {
        this.langues = copierEnsemble(langues, false);
    }

    public void setPasse(String passe) {
        require(passe != null, "Le texte doit être fourni, éventuellement vide.");
        this.passe = passe.strip();
    }

    public void setPresent(String present) {
        require(present != null, "Le texte doit être fourni, éventuellement vide.");
        this.present = present.strip();
    }

    public void setCaracteristiques(Map<CaracteristiqueDD52, Integer> caracteristiques) {
        this.caracteristiques = copierValeursCaracteristiques(caracteristiques, true);
    }

    public void setApparence(String apparence) {
        require(apparence != null, "Le texte doit être fourni, éventuellement vide.");
        this.apparence = apparence.strip();
    }

    public void setPersonnalite(String personnalite) {
        require(personnalite != null, "Le texte doit être fourni, éventuellement vide.");
        this.personnalite = personnalite.strip();
    }

    public void setAlignement(String alignement) {
        this.alignement = texteObligatoire(alignement);
    }

    public void setAptitudesClasse(Set<String> aptitudesClasse) {
        this.aptitudesClasse = copierEnsemble(aptitudesClasse, false);
    }

    public void setJetsSauvegarde(Map<CaracteristiqueDD52, Integer> jetsSauvegarde) {
        this.jetsSauvegarde = copierValeursCaracteristiques(jetsSauvegarde, false);
    }

    public void setBonusCompetences(Map<String, Integer> bonusCompetences) {
        this.bonusCompetences = copierCompetences(bonusCompetences);
    }

    public void setPerceptionPassive(int perceptionPassive) {
        this.perceptionPassive = perceptionPassive;
    }

    public void setPointsVie(int pointsVie) {
        require(pointsVie >= 0 && (mecanique == null || pointsVie <= mecanique.pointsVieMaximum()), "Valeur invalide pour pointsVie : minimum 0.");
        this.pointsVie = pointsVie;
    }

    public void setDeVie(int deVie) {
        require(deVie >= 1, "Valeur invalide pour deVie : minimum 1.");
        this.deVie = deVie;
    }

    public void setInitiative(int initiative) {
        this.initiative = initiative;
    }

    public void setClasseArmure(int classeArmure) {
        require(classeArmure >= 1, "Valeur invalide pour classeArmure : minimum 1.");
        this.classeArmure = classeArmure;
    }

    public void setArmes(List<String> armes) {
        this.armes = copierListe(armes);
    }

    public void setSorts(List<String> sorts) {
        this.sorts = copierListe(sorts);
    }

    public void setGenre(String genre) {
        this.genre = texteObligatoire(genre);
    }

    @Override public Systeme systeme() { return FabriqueSystemeDD52e.INSTANCE.getSysteme(); }

    public Map<CaracteristiqueDD52, Integer> modificateurs() {
        var valeurs = new EnumMap<CaracteristiqueDD52, Integer>(CaracteristiqueDD52.class);
        caracteristiques.forEach((caracteristique, valeur) -> valeurs.put(caracteristique, Math.floorDiv(valeur - 10, 2)));
        return Map.copyOf(valeurs);
    }


    public MecaniqueFicheDD52 mecanique() { return mecanique; }
    public EtatRessourcesDD52 ressources() { verifierMecanique(); return ressources; }
    public boolean inspirationHeroique() { return inspirationHeroique; }
    public boolean enRage() { return rage; }
    // API publique conservée pour les clients et les extensions du domaine.
    @SuppressWarnings("unused")
    public boolean sorcellerieInneeActive() { return sorcellerieInnee; }

    /** Une seule initialisation ; le résultat finalisé ne partage aucun état mutable avec la création. */
    public void initialiserMecanique(MecaniqueFicheDD52 mecanique) {
        require(this.mecanique == null && mecanique != null, "La mécanique ne peut être initialisée qu'une fois.");
        this.mecanique = mecanique;
        this.ressources = new EtatRessourcesDD52(mecanique.reserves());
        mecanique.magie().forEach(source -> sourcesMagie.put(source.identifiant(),source));
    }
    private void verifierMecanique() { require(mecanique != null, "La fiche doit avoir été finalisée avec ses effets."); }
    private boolean possedeEffet(String id) { verifierMecanique(); return mecanique.effets().stream().anyMatch(e -> e.identifiant().equals(id)); }
    private void exigerEffet(String id) { require(possedeEffet(id), "Capacité absente : " + id); }
    public void reposCourt() { verifierMecanique(); perceptionPierresActive = false; ressources.reposCourt(); reposCourtEffectue = true; terminerRage(); terminerSorcellerieInnee(); }
    public void reposLong() {
        verifierMecanique(); ressources.reposLong(); pointsVie = mecanique.pointsVieMaximum();
        reposCourtEffectue = false; terminerRage(); terminerSorcellerieInnee(); armureMage = false; perceptionPierresActive = false; usagesDuTour.clear();
        pointsVieTemporaires = 0; mecanismes.clear();
        remplacementTourElfiqueDisponible = possedeEffet("SORT_MINEUR_DE_HAUT_ELFE");
        if (possedeEffet("INGENIEUX")) inspirationHeroique = true;
    }
    // API publique conservée pour les clients et les extensions du domaine.
    @SuppressWarnings("unused")
    public void recevoirInspirationHeroique() { inspirationHeroique = true; }
    public void depenserInspirationHeroique() { require(inspirationHeroique, "Aucune inspiration héroïque disponible."); inspirationHeroique = false; }
    public void nouveauTourCombat() { usagesDuTour.clear(); }
    public void commencerRage() { exigerEffet("RAGE"); require((mecanique.armurePortee().equals("AUCUNE") || !CatalogueArmuresDD52.armure(mecanique.armurePortee()).formation().equals("ARMURES_LOURDES")), "La rage interdit l'armure lourde."); ressources.depenser("RAGE",1); rage = true; }
    public void terminerRage() { rage = false; }
    public void commencerSorcellerieInnee() { exigerEffet("SORCELLERIE_INNEE"); ressources.depenser("SORCELLERIE_INNEE",1); sorcellerieInnee = true; }
    public void terminerSorcellerieInnee() { sorcellerieInnee = false; }
    public int difficulteSort(String source) { var magie = sourceMagie(source); return magie.difficulteSauvegarde() + (sorcellerieInnee && source.equals(classe.identifiant()) ? 1 : 0); }
    public boolean avantageAttaqueSort(String source) { sourceMagie(source); return sorcellerieInnee && source.equals(classe.identifiant()); }
    public boolean avantageForce() { return rage; }
    public boolean avantageConcentration() { return possedeEffet("ESPRIT_OCCULTE"); }
    public Set<String> resistancesActives() {
        verifierMecanique(); var valeurs = new java.util.TreeSet<>(mecanique.resistances());
        if (rage) valeurs.addAll(Set.of("CONTONDANTS", "PERFORANTS", "TRANCHANTS")); return Set.copyOf(valeurs);
    }
    public int subirDegats(int montant, String type) {
        require(montant >= 0 && type != null, "Dégâts invalides.");
        int effectifs = resistancesActives().contains(type) ? montant / 2 : montant;
        int absorbes = Math.min(pointsVieTemporaires,effectifs); pointsVieTemporaires -= absorbes;
        pointsVie = Math.max(0,pointsVie - (effectifs - absorbes)); return effectifs;
    }
    public int soigner(int montant) {
        verifierMecanique(); require(montant >= 0, "Soin invalide.");
        int avant = pointsVie; pointsVie = Math.min(mecanique.pointsVieMaximum(), pointsVie + montant); return pointsVie - avant;
    }
    public int secondSouffle(int d10) { exigerEffet("SECOND_SOUFFLE"); require(d10 >= 1 && d10 <= 10, "Fournir le résultat d'un d10."); ressources.depenser("SECOND_SOUFFLE",1); return soigner(d10 + 1); }
    public void imposerMains(FichePersonnageDD52 cible, int points) {
        exigerEffet("IMPOSITION_DES_MAINS"); require(cible != null && cible.mecanique != null && points > 0, "Cible ou soin invalide.");
        ressources.depenser("IMPOSITION_DES_MAINS",points); cible.soigner(points);
    }
    /** Consomme le coût ; l'appelant retire l'état Empoisonné à la cible touchée. */
    public void purifierPoison() { exigerEffet("IMPOSITION_DES_MAINS"); ressources.depenser("IMPOSITION_DES_MAINS",5); }
    // Valeur imposée par les règles de niveau 1 ; conserver l’accesseur public.
    @SuppressWarnings("SameReturnValue")
    public int inspirationBardique() { exigerEffet("INSPIRATION_BARDIQUE"); ressources.depenser("INSPIRATION_BARDIQUE",1); return 6; }
    public void perceptionPierres() { exigerEffet("CONNAISSANCE_DE_LA_PIERRE"); ressources.depenser("CONNAISSANCE_DE_LA_PIERRE",1); perceptionPierresActive = true; }
    // API publique conservée pour les clients et les extensions du domaine.
    @SuppressWarnings("unused")
    public int perceptionVibrationsPieds(boolean contactPierre) { return perceptionPierresActive && contactPierre ? 60 : 0; }
    // API publique conservée pour les clients et les extensions du domaine.
    @SuppressWarnings("unused")
    public void terminerPerceptionPierres() { perceptionPierresActive = false; }
    public boolean desavantageDiscretionArmure() { return possedeEffet("DESAVANTAGE_DISCRETION_ARMURE"); }
    public void recuperationArcanique() {
        exigerEffet("RECUPERATION_ARCANIQUE"); require(reposCourtEffectue && ressources.disponibles().get("EMPLACEMENTS_DE_SORTS") < mecanique.reserves().get("EMPLACEMENTS_DE_SORTS").maximum(), "Terminer un repos court et avoir dépensé un emplacement.");
        ressources.depenser("RECUPERATION_ARCANIQUE",1); ressources.recuperer("EMPLACEMENTS_DE_SORTS",1); reposCourtEffectue = false;
    }
    // API publique conservée pour les clients et les extensions du domaine.
    @SuppressWarnings("unused")
    public int depenserDeVie(int resultat) {
        verifierMecanique(); require(resultat >= 1 && resultat <= deVie, "Résultat du dé de vie invalide.");
        require(reposCourtEffectue, "Les dés de vie se dépensent pendant un repos court.");
        ressources.depenser("DES_DE_VIE",1); return soigner(Math.max(0,resultat + modificateurs().get(CaracteristiqueDD52.CONSTITUTION)));
    }
    private SourceMagieDD52 sourceMagie(String id) {
        verifierMecanique(); require(id != null && sourcesMagie.containsKey(id),"Source de magie absente."); return sourcesMagie.get(id);
    }
    /** Décompte les coûts. Composantes, cibles et effets des sorts sont résolus par l'appelant. */
    public void lancerSort(String source, String sort, ModeLancementDD52 mode) {
        require(!rage && mode != null, "Impossible de lancer un sort en rage.");
        var magie = sourceMagie(source); var definition = CatalogueSortsDD52.sort(sort);
        boolean rituelLivre = possedeEffet("ADEPTE_DES_RITUELS") && source.equals(classe.identifiant()) && magie.grimoire().contains(sort) && definition.rituel();
        require(magie.prepares().contains(sort) || magie.toursDeMagie().contains(sort) || (mode == ModeLancementDD52.RITUEL && rituelLivre), "Sort non préparé par cette source.");
        require(!(sort.equals("ARMURE_DU_MAGE") && mode == ModeLancementDD52.A_VOLONTE) || mecanique.armurePortee().equals("AUCUNE"), "Armure de mage ne peut pas cibler un personnage portant une armure.");
        switch (mode) {
            case EMPLACEMENT -> { require(definition.niveau() == 1, "Un tour de magie ne coûte pas d'emplacement.");
                String reserve = mecanique.reserves().containsKey("EMPLACEMENTS_DE_SORTS") ? "EMPLACEMENTS_DE_SORTS" : "EMPLACEMENTS_DE_PACTE"; ressources.depenser(reserve,1); }
            case GRATUIT -> {
                require(definition.niveau() == 1, "Un tour de magie se lance à volonté.");
                String reserve = magie.reserveGratuite();
                if (source.equals(classe.identifiant()) && possedeEffet("ENNEMI_JURE") && sort.equals("MARQUE_DU_CHASSEUR")) reserve = "MARQUE_DU_CHASSEUR";
                require(reserve != null, "Aucun lancement gratuit pour ce sort et cette source."); ressources.depenser(reserve,1);
            }
            case RITUEL -> require(definition.rituel(), "Ce sort n'est pas un rituel.");
            case A_VOLONTE -> require(definition.niveau() == 0 || source.equals(classe.identifiant()) &&
                    (sort.equals("ARMURE_DU_MAGE") && possedeEffet("ARMURE_D_OMBRES") || sort.equals("APPEL_DE_FAMILIER") && possedeEffet("PACTE_DE_LA_CHAINE")), "Ce sort ne peut pas être lancé à volonté.");
        }
        if (sort.equals("ARMURE_DU_MAGE") && mode == ModeLancementDD52.A_VOLONTE) armureMage = true;
    }
    public void terminerArmureMage() { armureMage = false; }
    public void lierArmePacte(String id) { exigerEffet("PACTE_DE_LA_LAME"); require(!CatalogueArmesDD52.arme(id).distance(), "Le pacte exige une arme de mêlée."); armePacte = id; }
    public void terminerPacteArme() { armePacte = null; }
    // API publique conservée pour les clients et les extensions du domaine.
    @SuppressWarnings("unused")
    public String armePacte() { return armePacte; }
    // Valeur imposée par les règles de niveau 1 ; conserver l’accesseur public.
    @SuppressWarnings("SameReturnValue")
    public int deArtsMartiaux(String id, boolean mainsNues) {
        exigerEffet("ARTS_MARTIAUX"); require(mecanique.armurePortee().equals("AUCUNE") && !mecanique.bouclierEquipe(), "Les arts martiaux interdisent armure et bouclier.");
        if (!mainsNues) { var arme = CatalogueArmesDD52.arme(id); require(!arme.distance() && (arme.categorie().equals("ARMES_COURANTES") || arme.legere()), "Ce n'est pas une arme de moine."); }
        return 6;
    }
    public int bonusAttaqueArme(String id, CaracteristiqueDD52 caracteristique) {
        var arme = CatalogueArmesDD52.arme(id);
        verifierCaracteristiqueArme(arme,caracteristique);
        int bonus = modificateurs().get(caracteristique);
        if (CatalogueArmesDD52.maitrisee(arme,mecanique.maitrisesArmes()) || id.equals(armePacte)) bonus += mecanique.bonusMaitrise();
        if (arme.distance() && possedeEffet("TIR_A_L_ARC")) bonus += 2; return bonus;
    }
    private void verifierCaracteristiqueArme(ArmeDD52 arme, CaracteristiqueDD52 car) {
        verifierMecanique();
        boolean moine = possedeEffet("ARTS_MARTIAUX") && mecanique.armurePortee().equals("AUCUNE") && !mecanique.bouclierEquipe()
                && !arme.distance() && (arme.categorie().equals("ARMES_COURANTES") || arme.legere());
        require(car != null && (car == CaracteristiqueDD52.FORCE && (!arme.distance() || arme.finesse())
                || car == CaracteristiqueDD52.DEXTERITE && (arme.distance() || arme.finesse() || moine)
                || car == CaracteristiqueDD52.CHARISME && arme.identifiant().equals(armePacte)), "Caractéristique incompatible avec l'arme.");
    }
    public int bonusDegatsRage(boolean melee, CaracteristiqueDD52 car) { return rage && melee && car == CaracteristiqueDD52.FORCE ? 2 : 0; }
    /** L'appelant précise le contexte et fournit les dés ; une utilisation par tour de combat. */
    public int attaqueSournoise(String id, boolean avantage, boolean desavantage, boolean allieAdjacentNonNeutralise, int d6) {
        exigerEffet("ATTAQUE_SOURNOISE"); var arme = CatalogueArmesDD52.arme(id);
        require((arme.distance() || arme.finesse()) && !desavantage && (avantage || allieAdjacentNonNeutralise), "Conditions de l'attaque sournoise non satisfaites.");
        require(d6 >= 1 && d6 <= 6 && !usagesDuTour.contains("ATTAQUE_SOURNOISE"), "Attaque sournoise indisponible ou dé invalide.");
        usagesDuTour.add("ATTAQUE_SOURNOISE"); return d6;
    }
    public int attaquantSauvage(List<Integer> premier, List<Integer> second, int faces) {
        exigerEffet("ATTAQUANT_SAUVAGE");
        require(premier != null && second != null && !premier.isEmpty() && premier.size() == second.size() && Set.of(4,6,8,10,12).contains(faces)
                && premier.stream().allMatch(v -> v != null && v >= 1 && v <= faces) && second.stream().allMatch(v -> v != null && v >= 1 && v <= faces)
                && !usagesDuTour.contains("ATTAQUANT_SAUVAGE"), "Dés de dégâts d'arme invalides ou don déjà utilisé ce tour.");
        usagesDuTour.add("ATTAQUANT_SAUVAGE"); return Math.max(premier.stream().mapToInt(Integer::intValue).sum(),second.stream().mapToInt(Integer::intValue).sum());
    }
    public int deArmeLourde(int resultat, boolean melee, boolean deuxMains, boolean deuxMainsOuPolyvalente) {
        require(resultat >= 1 && resultat <= 12, "Dé de dégâts invalide.");
        return possedeEffet("COMBAT_A_DEUX_MAINS") && melee && deuxMains && deuxMainsOuPolyvalente ? Math.max(3,resultat) : resultat;
    }
    public int bonusDeuxArmes(int modificateur, boolean attaqueSupplementaireLegere) {
        return !attaqueSupplementaireLegere || possedeEffet("COMBAT_A_DEUX_ARMES") ? modificateur : Math.min(0,modificateur);
    }

    // API publique conservée pour les clients et les extensions du domaine.
    @SuppressWarnings("unused")
    public java.util.List<SourceMagieDD52> magieActuelle() { verifierMecanique(); return java.util.List.copyOf(sourcesMagie.values()); }
    public int pointsVieTemporaires() { return pointsVieTemporaires; }
    public void gagnerPointsVieTemporaires(int nombre) { require(nombre >= 0,"PV temporaires invalides."); pointsVieTemporaires = Math.max(pointsVieTemporaires,nombre); }
    public void adrenaline() { exigerEffet("POUSSEE_D_ADRENALINE"); ressources.depenser("POUSSEE_D_ADRENALINE",1); gagnerPointsVieTemporaires(mecanique.bonusMaitrise()); }
    public void enduranceImplacable(boolean mortSurLeCoup) {
        exigerEffet("ACHARNEMENT"); require(pointsVie == 0 && !mortSurLeCoup,"L'endurance implacable exige 0 PV sans mort immédiate.");
        ressources.depenser("ACHARNEMENT",1); pointsVie = 1;
    }
    public SouffleDraconiqueDD52 souffleDraconique(String forme, int d10) {
        exigerEffet("SOUFFLE"); require(forme != null && Set.of("CONE_15","LIGNE_30_5").contains(forme) && d10 >= 1 && d10 <= 10,"Forme de souffle ou résultat du d10 invalide.");
        ressources.depenser("SOUFFLE",1);
        return new SouffleDraconiqueDD52(forme,8 + mecanique.bonusMaitrise() + modificateurs().get(CaracteristiqueDD52.CONSTITUTION),mecanique.heritage().typeDegats(),d10);
    }
    public int brulureGeantFeu(int d10) { exigerEffet("BRULURE_IGNEE"); verifierDe(d10,10); ressources.depenser("ASCENDANCE_GIGANTE",1); return d10; }
    /** En complément des dégâts, l'appelant réduit la vitesse de la cible de 10 pieds jusqu'au prochain tour. */
    public int froidGeantGivre(int d6) { exigerEffet("FROID_MORDANT"); verifierDe(d6,6); ressources.depenser("ASCENDANCE_GIGANTE",1); return d6; }
    public void culbuteGeantCollines(boolean cibleGrandeOuInferieure) { exigerEffet("RENVERSEMENT_DES_COTEAUX"); require(cibleGrandeOuInferieure,"Cible trop grande."); ressources.depenser("ASCENDANCE_GIGANTE",1); }
    public int enduranceGeantPierre(int d12) { exigerEffet("ENDURANCE_DE_LA_PIERRE"); verifierDe(d12,12); ressources.depenser("ASCENDANCE_GIGANTE",1); return Math.max(0,d12 + modificateurs().get(CaracteristiqueDD52.CONSTITUTION)); }
    public int tonnerreGeantTempete(int d8, int distancePieds) { exigerEffet("TONNERRE_DES_CIEUX"); verifierDe(d8,8); require(distancePieds >= 0 && distancePieds <= 60,"Créature hors de portée."); ressources.depenser("ASCENDANCE_GIGANTE",1); return d8; }
    public void enjambeeGeantNuages(int distancePieds, boolean espaceVisibleLibre) {
        exigerEffet("SAUT_DES_NUEES"); require(distancePieds >= 0 && distancePieds <= 30 && espaceVisibleLibre,"Destination de téléportation invalide."); ressources.depenser("ASCENDANCE_GIGANTE",1);
    }
    private static void verifierDe(int resultat, int faces) { require(resultat >= 1 && resultat <= faces,"Résultat du dé invalide."); }
    public int relancerChance(int premierD20, int nouveauD20) { exigerEffet("CHANCE"); require(premierD20 == 1,"La Chance s'applique à un 1 sur le d20."); verifierDe(nouveauD20,20); return nouveauD20; }
    public boolean avantageFinAgrippe() { return possedeEffet("FORTE_CARRURE"); }
    public boolean immuniteSommeilMagique() { return possedeEffet("TRANSE"); }
    public int dureeReposLongHeures() { return possedeEffet("TRANSE") ? 4 : 8; }
    public int capaciteChargeLivres() { return caracteristiques.get(CaracteristiqueDD52.FORCE) * 15 * (possedeEffet("FORTE_CARRURE") ? 2 : 1); }
    public boolean avantageSauvegarde(CaracteristiqueDD52 caracteristique, String etat) {
        verifierMecanique(); require(caracteristique != null,"Caractéristique obligatoire.");
        return mecanique.avantagesSauvegarde().contains(caracteristique.name()) || (etat != null && mecanique.avantagesSauvegarde().contains(etat))
                || rage && caracteristique == CaracteristiqueDD52.FORCE;
    }
    public void remplacerTourHautElfe(String sort) {
        exigerEffet("SORT_MINEUR_DE_HAUT_ELFE"); require(remplacementTourElfiqueDisponible,"Terminer un repos long avant de remplacer le tour elfique.");
        var definition = CatalogueSortsDD52.sort(sort); require(definition.niveau() == 0 && definition.classes().contains("WIZARD"),"Choisir un tour de magie de magicien.");
        String id = "MAGIE_ESPECE_" + espece.identifiant(); var source = sourceMagie(id);
        sourcesMagie.put(id,new SourceMagieDD52(id,source.caracteristique(),source.difficulteSauvegarde(),source.bonusAttaque(),Set.of(sort),source.prepares(),source.grimoire(),source.reserveGratuite()));
        var connus = new java.util.TreeSet<String>(); sourcesMagie.values().forEach(m -> { connus.addAll(m.toursDeMagie()); connus.addAll(m.prepares()); });
        sorts = java.util.List.copyOf(connus);
        remplacementTourElfiqueDisponible = false;
    }
    /** L'instant fourni correspond à la fin de la création du mécanisme, qui dure dix minutes. */
    public MecanismeGnomeDD52 creerMecanisme(String nom, String effet, java.time.Instant instant) {
        exigerEffet("APPAREIL_MECANIQUE"); require(!rage,"La rage interdit de lancer Prestidigitation pour créer un mécanisme."); require(nom != null && !nom.isBlank() && effet != null && !effet.isBlank() && instant != null,"Mécanisme invalide.");
        var actifs = mecanismes.values().stream().filter(m -> m.expiration().isAfter(instant)).toList();
        require(actifs.size() < 3,"Trois mécanismes actifs au maximum.");
        var mecanisme = new MecanismeGnomeDD52(UUID.randomUUID(),nom,effet,instant.plus(java.time.Duration.ofHours(8)));
        mecanismes.values().removeIf(m -> !m.expiration().isAfter(instant)); mecanismes.put(mecanisme.id(),mecanisme); return mecanisme;
    }
    public java.util.List<MecanismeGnomeDD52> mecanismes(java.time.Instant instant) {
        require(instant != null,"Instant obligatoire."); return mecanismes.values().stream().filter(m -> m.expiration().isAfter(instant)).toList();
    }
    public void demonterMecanisme(UUID id) { exigerEffet("APPAREIL_MECANIQUE"); require(id != null && mecanismes.containsKey(id),"Mécanisme inconnu."); mecanismes.remove(id); }

    private static boolean texteRenseigne(String valeur) { return valeur != null && !valeur.isBlank(); }

    private static String texteObligatoire(String valeur) {
        require(texteRenseigne(valeur), "Le texte doit être renseigné.");
        return valeur.strip();
    }

    private static Set<String> copierEnsemble(Set<String> valeurs, boolean videAutorise) {
        require(valeurs != null
                && valeurs.stream().allMatch(FichePersonnageDD52::texteRenseigne), "L’ensemble doit être renseigné et ses éléments non vides.");
        return Set.copyOf(valeurs);
    }

    private static List<String> copierListe(List<String> valeurs) {
        require(valeurs != null
                && valeurs.stream().allMatch(FichePersonnageDD52::texteRenseigne), "La liste doit être renseignée et ses éléments non vides.");
        return List.copyOf(valeurs);
    }

    private static Map<String, Integer> copierCompetences(Map<String, Integer> valeurs) {
        require(valeurs != null && !valeurs.isEmpty()
                && valeurs.keySet().stream().allMatch(FichePersonnageDD52::texteRenseigne)
                && valeurs.values().stream().allMatch(Objects::nonNull), "Les compétences doivent être renseignées avec des valeurs valides.");
        return Map.copyOf(valeurs);
    }

    private static Map<CaracteristiqueDD52, Integer> copierValeursCaracteristiques(
            Map<CaracteristiqueDD52, Integer> valeurs, boolean strictementPositives) {
        require(valeurs != null && valeurs.keySet().equals(Set.of(CaracteristiqueDD52.values()))
                && valeurs.values().stream().allMatch(v -> v != null && (!strictementPositives || v > 0)),
                "Les six valeurs de caractéristiques ou de sauvegarde sont obligatoires.");
        return Map.copyOf(valeurs);
    }
}
