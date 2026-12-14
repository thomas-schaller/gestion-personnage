package fr.gestionpersonnage.domain.anneauunique2.creation;

import fr.gestionpersonnage.domain.anneauunique2.*;
import java.util.*;
import java.text.Normalizer;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Validation des choix restants et construction de la fiche du livre de base. */
public final class ReglesFinalisation {
    private ReglesFinalisation() { }
    public static final Map<NiveauDeVie,Integer> NOMBRE_OBJETS_UTILES = Map.of(NiveauDeVie.PAUVRE,0,NiveauDeVie.FRUGAL,1,NiveauDeVie.COURANT,2,NiveauDeVie.PROSPERE,3,NiveauDeVie.RICHE,4,NiveauDeVie.TRES_RICHE,4);
    public static final Set<String> ENNEMIS_CHAMPION=Set.of("Hommes mauvais","Orques","Araignées","Trolls","Wargs","Morts-vivants");

    public static Set<Competence> favoritesVocation(Vocation vocation) {
        return switch (vocation) {
            case CAPTAIN -> Set.of(Competence.ART_GUERRE, Competence.INSPIRATION, Competence.PERSUASION);
            case CHAMPION -> Set.of(Competence.ATHLETISME, Competence.PRESENCE, Competence.CHASSE);
            case MESSENGER -> Set.of(Competence.COURTOISIE, Competence.CHANT, Competence.VOYAGE);
            case SCHOLAR -> Set.of(Competence.ARTISANAT, Competence.CONNAISSANCES, Competence.ENIGMES);
            case TREASURE_HUNTER -> Set.of(Competence.EXPLORATION, Competence.INSPECTION, Competence.DISCRETION);
            case WARDEN -> Set.of(Competence.VIGILANCE, Competence.SOINS, Competence.INTUITION);
        };
    }

    public static String particulariteVocation(Vocation vocation, String ennemi) {
        return switch (vocation) {
            case CAPTAIN -> "Commandement";
            case CHAMPION -> "Connaissance de l’Ennemi: " + ennemi;
            case MESSENGER -> "Traditions populaires";
            case SCHOLAR -> "Rimes de savoir";
            case TREASURE_HUNTER -> "Cambriolage";
            case WARDEN -> "Connaissance de l’Ombre";
        };
    }

    public static int cout(Competence competence, int depart, int cible) {
        require(cible >= depart && cible <= (competence.isEstCompetenceCombat() ? 3 : 4), "Rang d'expérience initiale invalide.");
        int cout = 0;
        for (int rang = depart + 1; rang <= cible; rang++) cout += competence.isEstCompetenceCombat() ? 2 * rang : (rang == 4 ? 5 : rang);
        return cout;
    }

    public static Map<String, Integer> depenses(DonneesCreation donnees) {
        var depenses = new TreeMap<String, Integer>();
        for (var choix : donnees.preparation().rangsExperience().entrySet()) {
            require(choix.getKey() != null && choix.getValue() != null, "Les rangs d'expérience sont obligatoires.");
            int cout = cout(choix.getKey(), donnees.competences().getOrDefault(choix.getKey(), RangCompetence.AUCUNE).getValeur(), choix.getValue());
            if (cout > 0) depenses.put(choix.getKey().name(), cout);
        }
        return depenses;
    }

    public static Map<Competence, RangCompetence> rangsFinaux(DonneesCreation donnees) {
        var rangs = new EnumMap<Competence, RangCompetence>(Competence.class);
        rangs.putAll(donnees.competences());
        donnees.preparation().rangsExperience().forEach((c, r) -> rangs.put(c, Arrays.stream(RangCompetence.values())
                .filter(v -> v.getValeur() == r).findFirst().orElseThrow()));
        return rangs;
    }

    public static void verifier(DonneesCreation donnees, Vocation vocation) {
        var p = donnees.preparation();
        var avantage = AvantageCulturel.depuis(donnees.avantageCulturel());
        var langues = CatalogueLangues.noms(p.languesSupplementaires());
        require(Collections.disjoint(langues,donnees.langues()),"Les langues supplémentaires ne doivent pas répéter les langues culturelles.");
        CatalogueMontures.resoudre(p.monture(),donnees.niveauDeVie());
        require(p.bonusCulturel() == null || avantage == AvantageCulturel.ROIS_DES_HOMMES, "Seuls les Rôdeurs choisissent un bonus d'attribut culturel.");
        if (!p.favoritesVocation().isEmpty()) {
            require(vocation != null && p.favoritesVocation().size() == 2 && favoritesVocation(vocation).containsAll(p.favoritesVocation()), "Choisir deux compétences favorites de la vocation.");
            require(vocation != Vocation.CHAMPION || ENNEMIS_CHAMPION.contains(p.ennemiVocation() == null ? "" : p.ennemiVocation()), "Choisir le type d'ennemi du Champion.");
            require(vocation == Vocation.CHAMPION || p.ennemiVocation() == null, "Le choix d'ennemi concerne uniquement le Champion.");
        }
        if (!p.rangsExperience().isEmpty()) {
            require(!donnees.competencesFavorites().isEmpty(), "Choisir les compétences culturelles avant l'expérience.");
            require(depenses(donnees).values().stream().mapToLong(Integer::longValue).sum() == 10, "Dépenser exactement les dix points d'expérience initiale.");
        }
        if (p.equipement() != null) {
            require(!p.rangsExperience().isEmpty(), "Dépenser l'expérience avant de choisir l'équipement.");
            require(p.objetsUtiles().stream().allMatch(s -> s != null && !s.isBlank()), "Les objets utiles doivent être renseignés.");
            int nombre = NOMBRE_OBJETS_UTILES.get(donnees.niveauDeVie());
            require(p.objetsUtiles().size() == nombre && new HashSet<>(p.objetsUtiles()).size() == nombre, "Choisir les objets utiles distincts prévus par le niveau de vie.");
            var rangs = rangsFinaux(donnees);
            for (var arme : p.equipement().armes()) {
                require(arme.bagarre() || rangs.getOrDefault(arme.competence(), RangCompetence.AUCUNE).getValeur() > 0, "Choisir une arme correspondant à une compétence entraînée.");
                verifierArmeCulturelle(avantage, arme);
            }
            for (var rang : rangs.entrySet()) if (rang.getKey().isEstCompetenceCombat() && rang.getValue().getValeur() > 0)
                require(p.equipement().armes().stream().anyMatch(a -> a.competence() == rang.getKey()), "Choisir une arme pour chaque compétence de combat entraînée.");
            if (p.equipement().bouclier() != null && (avantage == AvantageCulturel.REDOUTABLE || avantage == AvantageCulturel.SENS_HOBBIT))
                require(!Set.of("greatshield", "grandbouclier").contains(normaliser(p.equipement().bouclier().nom())), "Cette culture ne peut pas utiliser de grand bouclier.");
        }
        if (p.vertu() != null) {
            var choix = p.vertu();
            require(choix.vertu() != null, "Choisir une vertu.");
            require(choix.vertu() == Vertu.MASTERY ? choix.favorites().size() == 2 && choix.favorites().stream().noneMatch(Competence::isEstCompetenceCombat) : choix.favorites().isEmpty(), "Maîtrise demande deux compétences communes ; les autres vertus n'en demandent pas.");
            require((choix.vertu() == Vertu.PROWESS) == (choix.seuil() != null), "Prouesse demande le choix d'un seuil de réussite.");
        }
        if (p.recompense() != null) verifierRecompense(p.recompense(), p.equipement());
    }

    private static void verifierArmeCulturelle(AvantageCulturel avantage, Arme arme) {
        var nom = normaliser(arme.nom());
        if (avantage == AvantageCulturel.REDOUTABLE) require(!Set.of("greatbow", "grandarc", "greatspear", "grandelance").contains(nom), "Les Nains ne peuvent pas utiliser cette grande arme.");
        if (avantage == AvantageCulturel.SENS_HOBBIT) require(Set.of("axe", "hache", "bow", "arc", "club", "gourdin", "cudgel", "matraque", "dagger", "dague", "shortsword", "epeecourte", "shortspear", "lancecourte", "spear", "lance").contains(nom), "L'arme choisie ne convient pas à un Hobbit.");
    }

    public static boolean objetAutoriseParCulture(AvantageCulturel avantage, ArticleEquipement article) {
        try {
            if (article.arme() != null) verifierArmeCulturelle(avantage, article.arme());
            if (article.bouclier() != null && (avantage == AvantageCulturel.REDOUTABLE || avantage == AvantageCulturel.SENS_HOBBIT))
                require(!Set.of("greatshield", "grandbouclier").contains(normaliser(article.bouclier().nom())), "Grand bouclier interdit par la culture.");
            return true;
        } catch (fr.gestionpersonnage.domain.ViolationRegles interdit) { return false; }
    }

    private static String normaliser(String nom) {
        return Normalizer.normalize(nom, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).replaceAll("[^a-z]", "");
    }

    private static void verifierRecompense(ChoixRecompense choix, EquipementCombat equipement) {
        require(choix.recompense() != null && choix.cible() != null && equipement != null, "Choisir une récompense et sa pièce d'équipement.");
        require(choix.cible() == CibleRecompense.ARME ? choix.arme() != null && choix.arme() >= 0 && choix.arme() < equipement.armes().size() : choix.arme() == null,
                "L'indice d'arme est obligatoire uniquement pour une récompense d'arme.");
        require(switch (choix.cible()) { case ARME -> true; case ARMURE -> equipement.armure() != null; case CASQUE -> equipement.casque() != null; case BOUCLIER -> equipement.bouclier() != null; }, "La pièce récompensée doit être portée.");
        require(choix.recompense().cibles().contains(choix.cible()), "Cette récompense ne s'applique pas à la pièce choisie.");
    }

    public static List<String> manques(CreationPersonnageAnneauUnique2 creation) {
        var d = creation.donnees(); var p = d.preparation();
        var manques = new ArrayList<String>();
        if (creation.details().origin() == null) manques.add("culture");
        else if (AvantageCulturel.depuis(d.avantageCulturel()) == AvantageCulturel.AUCUN) manques.add("avantage culturel pris en charge");
        if (AvantageCulturel.depuis(d.avantageCulturel()) == AvantageCulturel.ROIS_DES_HOMMES && p.bonusCulturel() == null) manques.add("bonus culturel d'attribut");
        if (d.attributs() == null) manques.add("attributs");
        if (d.competencesFavorites().isEmpty()) manques.add("compétences culturelles");
        if (d.particularites().size() != 2) manques.add("particularités culturelles");
        if (creation.name().isBlank() || d.age() == null) manques.add("nom et âge");
        if (creation.details().origin() == null || creation.details().origin().calling() == null || p.favoritesVocation().size() != 2) manques.add("vocation et aptitudes");
        if (p.rangsExperience().isEmpty()) manques.add("expérience initiale");
        if (p.equipement() == null) manques.add("équipement");
        if (p.vertu() == null) manques.add("vertu");
        if (p.recompense() == null) manques.add("récompense");
        return List.copyOf(manques);
    }

    public static FichePersonnageAnneauUnique2 finaliser(CreationPersonnageAnneauUnique2 creation) {
        var manques = manques(creation);
        require(manques.isEmpty(), "Création incomplète : " + String.join(", ", manques));
        var d = creation.donnees(); var p = d.preparation(); var vocation = creation.details().origin().calling();
        verifier(d, vocation);
        require(AvantageCulturel.depuis(d.avantageCulturel()) != AvantageCulturel.AUCUN, "L'effet de cet avantage culturel n'est pas implémenté.");
        var favorites = new HashSet<>(d.competencesFavorites()); favorites.addAll(p.favoritesVocation()); favorites.addAll(p.vertu().favorites());
        var particularites = new HashSet<>(d.particularites()); particularites.add(particulariteVocation(vocation, p.ennemiVocation()));
        var base = d.caracteristiquesDerivees(); var vertu = p.vertu().vertu();
        var derivees = new CaracteristiquesDerivees(base.enduranceMax() + (vertu == Vertu.HARDINESS ? Math.max(2, d.sagesse()) : 0), base.espoirMax() + (vertu == Vertu.CONFIDENCE ? 2 : 0), base.paradeDeBase() + (vertu == Vertu.NIMBLENESS ? 1 : 0));
        var equipement = RecompensesCreation.appliquer(p.equipement(), p.recompense());
        var inventaire = new ArrayList<>(p.objetsUtiles()); inventaire.add("Équipement de voyage");
        var langues = new TreeSet<>(d.langues()); langues.addAll(CatalogueLangues.noms(p.languesSupplementaires()));
        var fiche = new FichePersonnageAnneauUnique2(creation.name(), d.age(), creation.details().origin().culture().culture(), d.avantageCulturel(), d.attributs(), derivees,
                derivees.enduranceMax(), derivees.espoirMax(), derivees.paradeDeBase() + equipement.bonusParade(),
                rangsFinaux(d), particularites, vocation, 10, depenses(d), inventaire, 1, 1,
                List.of(p.recompense().recompense().name()), List.of(vertu.name()), favorites, equipement, d.niveauDeVie(), langues, "");
        fiche.setMonture(CatalogueMontures.resoudre(p.monture(),d.niveauDeVie()));
        fiche.setSeuilAmeliore(p.vertu().seuil());
        return fiche;
    }
}
