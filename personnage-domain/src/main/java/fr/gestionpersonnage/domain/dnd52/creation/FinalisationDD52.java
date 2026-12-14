package fr.gestionpersonnage.domain.dnd52.creation;

import fr.gestionpersonnage.domain.ViolationRegles;
import fr.gestionpersonnage.domain.dnd52.*;
import java.util.*;
import static fr.gestionpersonnage.domain.ViolationRegles.require;
import static fr.gestionpersonnage.domain.dnd52.CaracteristiqueDD52.*;

/** Assemblage et validation d'une fiche de niveau 1, sans nombres calculés fournis par le client. */
public final class FinalisationDD52 {
    private FinalisationDD52() { }
    static final Set<String> ALIGNEMENTS = Set.of("LOYAL_BON", "NEUTRE_BON", "CHAOTIQUE_BON", "LOYAL_NEUTRE", "NEUTRE", "CHAOTIQUE_NEUTRE", "LOYAL_MAUVAIS", "NEUTRE_MAUVAIS", "CHAOTIQUE_MAUVAIS");
    private static final Map<String,CaracteristiqueDD52> COMPETENCES = Map.ofEntries(
            Map.entry("ACROBATIES", DEXTERITE), Map.entry("DRESSAGE", SAGESSE), Map.entry("ARCANES", INTELLIGENCE),
            Map.entry("ATHLETISME", FORCE), Map.entry("TROMPERIE", CHARISME), Map.entry("HISTOIRE", INTELLIGENCE),
            Map.entry("INTUITION", SAGESSE), Map.entry("INTIMIDATION", CHARISME), Map.entry("INVESTIGATION", INTELLIGENCE),
            Map.entry("MEDECINE", SAGESSE), Map.entry("NATURE", INTELLIGENCE), Map.entry("PERCEPTION", SAGESSE),
            Map.entry("REPRESENTATION", CHARISME), Map.entry("PERSUASION", CHARISME), Map.entry("RELIGION", INTELLIGENCE),
            Map.entry("ESCAMOTAGE", DEXTERITE), Map.entry("DISCRETION", DEXTERITE), Map.entry("SURVIE", SAGESSE));

    public static List<String> manquants(DonneesCreationDD52 d) {
        var erreurs = new ArrayList<String>();
        if (d.classe() == null || d.historique() == null || d.espece() == null || d.valeursCalculees() == null) erreurs.add("Compléter l'origine et les caractéristiques.");
        if (d.classe() != null && (!d.classe().configuration().renseignee() || d.competencesClasse().size() != d.classe().configuration().nombreCompetences())) erreurs.add("Compléter les maîtrises de classe.");
        if (d.languesChoisies().size() != 2) erreurs.add("Choisir deux langues standard.");
        if (d.equipementHistorique() == null) erreurs.add("Choisir l'équipement de l'historique.");
        if (d.preparation() == null) erreurs.add("Renseigner les décisions de finalisation.");
        else {
            var p = d.preparation();
            if (!p.identite().complete()) erreurs.add("Compléter l’âge, la taille et l’alignement.");
            if (p.equipementClasse() == null) erreurs.add("Choisir l'équipement de classe.");
            if (p.armurePortee() == null) erreurs.add("Choisir l'armure portée ou AUCUNE.");
            if (p.dons().isEmpty()) erreurs.add("Compléter les dons d'origine.");
        }
        if (erreurs.isEmpty()) {
            try { valider(d); } catch (ViolationRegles e) { erreurs.add(e.getMessage()); }
        }
        return List.copyOf(erreurs);
    }

    private static void valider(DonneesCreationDD52 d) {
        var p = d.preparation(); var c = p.capacites();
        require(d.espece().configuration().taillesProposees().contains(p.identite().taille()), "Choisir une taille proposée par l'espèce.");
        require(ALIGNEMENTS.contains(p.identite().alignement()), "Alignement inconnu.");
        equipementClasse(d);
        ReglesAchatsDD52.verifier(d);
        ReglesHeritageDD52.option(d);
        require(c.competencesEspece().size() == d.espece().configuration().nombreCompetencesAuChoix()
                && d.espece().configuration().competencesProposees().containsAll(c.competencesEspece())
                && Collections.disjoint(c.competencesEspece(), d.competences()), "Choisir les compétences supplémentaires de l'espèce.");
        CatalogueOutilsDD52.verifier(c.outilsClasse(), d.classe().configuration().choixOutils());
        CatalogueOutilsDD52.verifier(c.outilsHistorique(), d.historique().configuration().choixOutils());
        require(Collections.disjoint(c.outilsClasse(), d.outilsMaitrises()) && Collections.disjoint(c.outilsHistorique(), d.outilsMaitrises())
                && Collections.disjoint(c.outilsClasse(), c.outilsHistorique()), "Les outils choisis doivent compléter les maîtrises existantes.");
        validerDons(d);
        validerCapacitesClasse(d);
        validerSorts(d);
        // Refuser une extension dont on ne sait pas appliquer les effets plutôt que produire une fiche incomplète.
        effets(d);
        classeArmure(d);
    }

    static void validerCapacitesClasse(DonneesCreationDD52 d) {
        var c = d.preparation().capacites();
        CatalogueOutilsDD52.verifier(c.outilsClasse(), d.classe().configuration().choixOutils());
        var profil = d.classe().configuration().profilCapacites();
        require(profil.ordres().isEmpty() ? c.ordre() == null : profil.ordres().contains(Objects.toString(c.ordre(), "")), "Choisir l'ordre correspondant à la configuration de classe.");
        require(profil.stylesCombat().isEmpty() ? c.styleCombat() == null : profil.stylesCombat().contains(Objects.toString(c.styleCombat(), "")), "Choisir un style proposé par la configuration.");
        require(profil.invocations().isEmpty() ? c.invocation() == null : profil.invocations().contains(Objects.toString(c.invocation(), "")), "Choisir une invocation proposée au niveau 1.");
        require(d.aptitudesClasse().contains("ARGOT_DES_VOLEURS") ? c.langueRoublard() != null && languesSupplementaires().contains(c.langueRoublard()) && !d.langues().contains(c.langueRoublard()) : c.langueRoublard() == null, "Choisir la langue supplémentaire du roublard.");
        require(!(d.aptitudesClasse().contains("INCANTATION") || d.aptitudesClasse().contains("MAGIE_DE_PACTE")) || profil.magie() != null, "Configurer le profil de magie de cette classe.");
        require(c.expertises().size() == profil.nombreExpertises() && competences(d).containsAll(c.expertises()), "Choisir deux compétences maîtrisées pour l'expertise du roublard.");
        int bottes = profil.nombreBottes();
        require(c.bottesArmes().size() == bottes, "Nombre de bottes d'armes incorrect.");
        for (String id : c.bottesArmes()) require(CatalogueArmesDD52.maitrisee(CatalogueArmesDD52.arme(id), maitrisesArmes(d)), "La botte nécessite la maîtrise de l'arme.");
    }

    public static Set<String> languesSupplementaires() {
        var langues = new TreeSet<>(ConfigurationsSRDDD52.LANGUES_STANDARD);
        langues.addAll(Set.of("ABYSSAL", "CELESTE", "PROFOND", "INFERNAL", "PRIMORDIAL", "SYLVESTRE", "COMMUN_DES_PROFONDEURS", "DRUIDIQUE", "ARGOT_DES_VOLEURS"));
        return Set.copyOf(langues);
    }

    public static String listeSortsInitiation(String don) {
        return switch (don) {
            case "INITIE_A_LA_MAGIE_CLERC" -> "CLERIC";
            case "INITIE_A_LA_MAGIE_DRUIDE" -> "DRUID";
            case "INITIE_A_LA_MAGIE_MAGICIEN" -> "WIZARD";
            default -> throw new ViolationRegles("Don d'initiation à la magie inconnu : " + don);
        };
    }

    private static void validerDons(DonneesCreationDD52 d) {
        var dons = d.preparation().dons();
        require(d.historique().configuration().donOrigine() != null, "Le don de l'historique doit être configuré.");
        require(dons.size() == (d.espece().configuration().donOrigineAuChoix() ? 2 : 1)
                && dons.getFirst().identifiant().equals(d.historique().configuration().donOrigine()), "Le premier don est celui de l'historique ; ajouter le don d'espèce si nécessaire.");
        var uniques = new HashSet<String>(); var dejaMaitrises = new HashSet<>(d.competences());
        dejaMaitrises.addAll(d.preparation().capacites().competencesEspece()); dejaMaitrises.addAll(outilsSansDons(d));
        for (var don : dons) {
            require(don.identifiant().equals("DOUE") || uniques.add(don.identifiant()), "Ce don n'est pas répétable pour les mêmes choix.");
            validerDon(don, dejaMaitrises, true);
        }
    }

    static void validerDon(SelectionDonDD52 don, Set<String> dejaMaitrises, boolean complet) {
        String id = don.identifiant();
        require(CatalogueDonsOrigineDD52.IDENTIFIANTS.contains(id), "Don d'origine inconnu du catalogue.");
        if (id.startsWith("INITIE_A_LA_MAGIE_")) {
            require((don.caracteristiqueMagie() == null ? !complet : Set.of(INTELLIGENCE, SAGESSE, CHARISME).contains(don.caracteristiqueMagie())), "Choisir Intelligence, Sagesse ou Charisme pour l'initiation à la magie.");
            verifierSorts(don.toursDeMagie(), listeSortsInitiation(id), 0, 2, complet);
            require(!complet || don.sortNiveau1() != null, "Choisir le sort de niveau 1 de l'initiation à la magie.");
            if (don.sortNiveau1() != null) CatalogueSortsDD52.verifier(Set.of(don.sortNiveau1()), listeSortsInitiation(id), 1, 1);
            require(don.maitrises().isEmpty(), "L'initiation à la magie n'accorde pas de maîtrise.");
        } else {
            require(don.caracteristiqueMagie() == null && don.toursDeMagie().isEmpty() && don.sortNiveau1() == null, "Ce don n'accorde pas de sorts.");
            if (Set.of("DOUE", "FACONNEUR", "MUSICIEN").contains(id)) {
                var autorises = new HashSet<>(CatalogueDonsOrigineDD52.outilsProposes(id));
                if (id.equals("DOUE")) { autorises.addAll(ConfigurationsSRDDD52.COMPETENCES); autorises.addAll(CatalogueOutilsDD52.tous()); }
                require(nombreValide(don.maitrises().size(), 3, complet) && autorises.containsAll(don.maitrises())
                        && Collections.disjoint(dejaMaitrises, don.maitrises()), "Choisir trois nouvelles maîtrises proposées par le don.");
                dejaMaitrises.addAll(don.maitrises());
            } else require(don.maitrises().isEmpty(), "Ce don n'accorde pas de maîtrise.");
        }
    }

    static boolean nombreValide(int taille, int attendu, boolean complet) { return complet ? taille == attendu : taille <= attendu; }
    static void verifierSorts(Set<String> ids, String classe, int niveau, int nombre, boolean complet) {
        require(nombreValide(ids.size(), nombre, complet), "Nombre de sorts incorrect.");
        CatalogueSortsDD52.verifier(ids, classe, niveau, ids.size());
    }

    static void validerSorts(DonneesCreationDD52 d) {
        var s = d.preparation().sorts(); var classe = d.classe().identifiant();
        var profil = d.classe().configuration().profilCapacites().magie();
        String liste = profil == null ? classe : profil.listeSorts();
        int tours = profil == null ? 0 : profil.toursDeMagie();
        if (Set.of("THAUMATURGE", "MAGICIEN").contains(Objects.toString(d.preparation().capacites().ordre(), ""))) tours++;
        CatalogueSortsDD52.verifier(s.toursDeMagie(), liste, 0, tours);
        CatalogueSortsDD52.verifier(s.prepares(), liste, 1, profil == null ? 0 : profil.sortsPrepares());
        require(profil == null || Collections.disjoint(s.prepares(),profil.toujoursPrepares()), "Les sorts toujours préparés ne comptent pas parmi les choix de classe.");
        CatalogueSortsDD52.verifier(s.grimoire(), liste, 1, profil == null ? 0 : profil.sortsGrimoire());
        require(profil == null || profil.sortsGrimoire() == 0 || s.grimoire().containsAll(s.prepares()), "Les sorts préparés doivent être inscrits au grimoire.");
        boolean tome = "PACTE_DU_GRIMOIRE".equals(d.preparation().capacites().invocation());
        CatalogueSortsDD52.verifier(s.toursDuTome(), null, 0, tome ? 3 : 0);
        CatalogueSortsDD52.verifier(s.rituelsDuTome(), null, 1, tome ? 2 : 0);
        require(Collections.disjoint(s.toursDeMagie(), s.toursDuTome()) && Collections.disjoint(s.prepares(), s.rituelsDuTome()), "Le Tome doit accorder des sorts non déjà préparés.");
        for (var don : d.preparation().dons()) require(Collections.disjoint(don.toursDeMagie(), s.toursDuTome())
                && (don.sortNiveau1() == null || !s.rituelsDuTome().contains(don.sortNiveau1())), "Le Tome doit accorder des sorts non déjà préparés par un don.");
        var heritage = ReglesHeritageDD52.option(d);
        require(heritage == null || Collections.disjoint(s.toursDuTome(),heritage.toursDeMagie())
                && Collections.disjoint(s.rituelsDuTome(),heritage.sortsPrepares()), "Le Tome doit accorder des sorts non déjà préparés par l'héritage.");
        for (String id : s.rituelsDuTome()) require(CatalogueSortsDD52.sort(id).rituel(), "Le Tome nécessite des rituels.");
    }

    private static OptionEquipementDD52 equipementClasse(DonneesCreationDD52 d) {
        return d.classe().configuration().equipementsProposes().stream().filter(e -> e.identifiant().equals(d.preparation().equipementClasse())).findFirst()
                .orElseThrow(() -> new ViolationRegles("Choisir un équipement proposé par la classe."));
    }
    private static Set<String> outilsSansDons(DonneesCreationDD52 d) {
        var outils = new TreeSet<>(d.outilsMaitrises()); outils.addAll(d.preparation().capacites().outilsClasse()); outils.addAll(d.preparation().capacites().outilsHistorique()); return outils;
    }
    private static Set<String> competences(DonneesCreationDD52 d) {
        var valeurs = new TreeSet<>(d.competences()); valeurs.addAll(d.preparation().capacites().competencesEspece());
        d.preparation().dons().forEach(don -> don.maitrises().stream().filter(COMPETENCES::containsKey).forEach(valeurs::add)); return valeurs;
    }
    private static Set<String> maitrisesArmes(DonneesCreationDD52 d) {
        var valeurs = new TreeSet<>(d.maitrisesArmes());
        if (Set.of("PROTECTEUR", "GARDIEN").contains(Objects.toString(d.preparation().capacites().ordre(), ""))) valeurs.add("ARMES_DE_GUERRE"); return valeurs;
    }
    private static Set<String> formationsArmures(DonneesCreationDD52 d) {
        var valeurs = new TreeSet<>(d.formationsArmures());
        if ("PROTECTEUR".equals(d.preparation().capacites().ordre())) valeurs.add("ARMURES_LOURDES");
        if ("GARDIEN".equals(d.preparation().capacites().ordre())) valeurs.add("ARMURES_INTERMEDIAIRES"); return valeurs;
    }
    private static List<String> equipement(DonneesCreationDD52 d) {
        var valeurs = new ArrayList<String>();
        for (String objet : equipementClasse(d).objets()) {
            if (objet.contains("(au choix)")) {
                require(d.preparation().outilEquipementClasse() != null && d.preparation().capacites().outilsClasse().contains(d.preparation().outilEquipementClasse()), "Choisir l'outil ou l'instrument de l'équipement de classe parmi ses maîtrises.");
                valeurs.add(d.preparation().outilEquipementClasse());
            } else valeurs.add(objet);
        }
        boolean choixNonMaitrise = false;
        for (String objet : d.equipementHistorique().objets()) {
            if (!objet.contains("(au choix)")) valeurs.add(objet);
            else if (!d.preparation().capacites().outilsHistorique().isEmpty())
                valeurs.addAll(d.preparation().capacites().outilsHistorique());
            else {
                // Le Voyageur possède un jeu sans en acquérir la maîtrise.
                String choix = d.preparation().outilEquipementHistorique();
                require(objet.equals("Jeu (au choix)") && choix != null
                        && CatalogueOutilsDD52.CATEGORIES.get("JEUX").contains(choix), "Choisir le jeu de l'équipement d'historique.");
                valeurs.add(choix); choixNonMaitrise = true;
            }
        }
        require(choixNonMaitrise || d.preparation().outilEquipementHistorique() == null, "Cet équipement d'historique ne demande pas de choix d'outil supplémentaire.");
        require(equipementClasse(d).objets().stream().anyMatch(o -> o.contains("(au choix)")) || d.preparation().outilEquipementClasse() == null, "Cet équipement ne demande pas de choix d'outil.");
        for (var achat : d.preparation().achats()) valeurs.add(CatalogueEquipementDD52.article(achat.identifiant()).inventaire(achat.quantite()));
        return List.copyOf(valeurs);
    }
    private static boolean possede(List<String> inventaire, String nom) {
        return inventaire.stream().anyMatch(objet -> objet.equals(nom) || objet.startsWith(nom + " ("));
    }
    static int classeArmure(DonneesCreationDD52 d) {
        var p = d.preparation(); var mod = d.valeursCalculees().modifiers(); var inventaire = equipement(d);
        int ca; String categorie;
        if (p.armurePortee().equals("AUCUNE")) {
            categorie = "AUCUNE"; ca = 10 + mod.get(DEXTERITE);
            var defense = d.classe().configuration().profilCapacites().defenseSansArmure();
            if (defense != null && (!d.aptitudesClasse().contains("ARTS_MARTIAUX") || !p.bouclierEquipe())) ca = Math.max(ca,10 + mod.get(DEXTERITE) + mod.get(defense));
        } else {
            var armure = CatalogueArmuresDD52.armure(p.armurePortee()); categorie = armure.formation();
            require(possede(inventaire, armure.nom()), "Armure absente de l'inventaire.");
            ca = armure.calculerClasseArmure(mod.get(DEXTERITE));
        }
        require(categorie.equals("AUCUNE") || formationsArmures(d).contains(categorie), "Formation à l'armure portée requise lors de la création.");
        if (p.bouclierEquipe()) { require(possede(inventaire, "Bouclier") && formationsArmures(d).contains("BOUCLIERS"), "Bouclier possédé et formation nécessaires."); ca += 2; }
        if (!categorie.equals("AUCUNE") && "DEFENSE".equals(p.capacites().styleCombat())) ca++;
        return ca;
    }
    private static List<EffetCapaciteDD52> effets(DonneesCreationDD52 d) {
        var ids = new TreeSet<>(d.aptitudesClasse()); ids.addAll(d.traitsEspece()); d.preparation().dons().forEach(don -> ids.add(don.identifiant()));
        ids.remove("MANIFESTATIONS_OCCULTES"); ids.remove("ORDRE_DIVIN"); ids.remove("ORDRE_PRIMORDIAL"); ids.remove("STYLE_DE_COMBAT");
        if (ids.remove("DEFENSE_SANS_ARMURE")) {
            var car = d.classe().configuration().profilCapacites().defenseSansArmure();
            require(car == CONSTITUTION || car == SAGESSE, "Configurer la défense sans armure.");
            ids.add(car == CONSTITUTION ? "DEFENSE_SANS_ARMURE_BARBARE" : "DEFENSE_SANS_ARMURE_MOINE");
        }
        if (!d.preparation().armurePortee().equals("AUCUNE") && CatalogueArmuresDD52.armure(d.preparation().armurePortee()).desavantageDiscretion()) ids.add("DESAVANTAGE_DISCRETION_ARMURE");
        var heritage = ReglesHeritageDD52.option(d);
        if (heritage != null) ids.addAll(heritage.traits());
        var c = d.preparation().capacites();
        if (c.ordre() != null) ids.add(c.ordre()); if (c.styleCombat() != null) ids.add(c.styleCombat()); if (c.invocation() != null) ids.add(c.invocation());
        c.bottesArmes().forEach(id -> ids.add(CatalogueArmesDD52.arme(id).botte()));
        return ids.stream().map(CatalogueEffetsDD52::effet).distinct().toList();
    }
    private static List<SourceMagieDD52> magie(DonneesCreationDD52 d) {
        var valeurs = new ArrayList<SourceMagieDD52>(); var s = d.preparation().sorts(); String classe = d.classe().identifiant();
        var prepares = new TreeSet<>(s.prepares()); var tours = new TreeSet<>(s.toursDeMagie());
        var profil = d.classe().configuration().profilCapacites().magie();
        if (profil != null) prepares.addAll(profil.toujoursPrepares());
        if ("PACTE_DE_LA_CHAINE".equals(d.preparation().capacites().invocation())) prepares.add("APPEL_DE_FAMILIER");
        if ("ARMURE_D_OMBRES".equals(d.preparation().capacites().invocation())) prepares.add("ARMURE_DU_MAGE");
        prepares.addAll(s.rituelsDuTome()); tours.addAll(s.toursDuTome());
        if (!prepares.isEmpty() || !tours.isEmpty()) {
            require(profil != null, "Configurer la caractéristique de magie.");
            CaracteristiqueDD52 car = profil.caracteristique();
            valeurs.add(source(d, classe, car, tours, prepares, s.grimoire(), null));
        }
        int occurrence = 0;
        for (var don : d.preparation().dons()) {
            if (don.identifiant().startsWith("INITIE_A_LA_MAGIE_")) valeurs.add(source(d, don.identifiant(), don.caracteristiqueMagie(), don.toursDeMagie(), Set.of(don.sortNiveau1()), Set.of(), "INITIE_A_LA_MAGIE_" + occurrence));
            occurrence++;
        }
        var heritage = ReglesHeritageDD52.option(d);
        if (heritage != null && (!heritage.toursDeMagie().isEmpty() || !heritage.sortsPrepares().isEmpty()))
            valeurs.add(source(d,"MAGIE_ESPECE_" + d.espece().identifiant(),d.preparation().heritage().caracteristiqueMagie(),
                    heritage.toursDeMagie(),heritage.sortsPrepares(),Set.of(),heritage.utilisationsGratuitesParBonusMaitrise() > 0 ? "MAGIE_ESPECE" : null));
        return List.copyOf(valeurs);
    }
    private static SourceMagieDD52 source(DonneesCreationDD52 d, String id, CaracteristiqueDD52 car, Set<String> tours, Set<String> sorts, Set<String> livre, String reserve) {
        int bonus = d.valeursCalculees().modifiers().get(car) + d.valeursCalculees().proficiencyBonus();
        return new SourceMagieDD52(id, car, 8 + bonus, bonus, tours, sorts, livre, reserve,
                id.equals(d.classe().identifiant()) ? d.classe().nom() : TraductionsReglesDD52.nomSource(id));
    }
    private static Map<String,ReserveDD52> reserves(DonneesCreationDD52 d) {
        var reserves = new TreeMap<String,ReserveDD52>();
        var aptitudes = d.aptitudesClasse();
        var reserveMaitrise = new ReserveDD52(d.valeursCalculees().proficiencyBonus(), 0);
        if (aptitudes.contains("RAGE")) reserves.put("RAGE",new ReserveDD52(2,1));
        if (aptitudes.contains("INSPIRATION_BARDIQUE")) reserves.put("INSPIRATION_BARDIQUE",new ReserveDD52(Math.max(1,d.valeursCalculees().modifiers().get(CHARISME)),0));
        if (aptitudes.contains("SECOND_SOUFFLE")) reserves.put("SECOND_SOUFFLE",new ReserveDD52(2,1));
        if (aptitudes.contains("IMPOSITION_DES_MAINS")) reserves.put("IMPOSITION_DES_MAINS",new ReserveDD52(5,0));
        if (aptitudes.contains("ENNEMI_JURE")) reserves.put("MARQUE_DU_CHASSEUR",new ReserveDD52(2,0));
        if (aptitudes.contains("SORCELLERIE_INNEE")) reserves.put("SORCELLERIE_INNEE",new ReserveDD52(2,0));
        if (aptitudes.contains("RECUPERATION_ARCANIQUE")) reserves.put("RECUPERATION_ARCANIQUE",new ReserveDD52(1,0));
        var magie = d.classe().configuration().profilCapacites().magie();
        if (magie != null) reserves.put(magie.recuperationReposCourt() ? "EMPLACEMENTS_DE_PACTE" : "EMPLACEMENTS_DE_SORTS",new ReserveDD52(magie.emplacements(),magie.recuperationReposCourt() ? magie.emplacements() : 0));
        if (d.traitsEspece().contains("CONNAISSANCE_DE_LA_PIERRE")) reserves.put("CONNAISSANCE_DE_LA_PIERRE", reserveMaitrise);
        int occurrence = 0; for (var don : d.preparation().dons()) { if (don.identifiant().startsWith("INITIE_A_LA_MAGIE_")) reserves.put("INITIE_A_LA_MAGIE_" + occurrence,new ReserveDD52(1,0)); occurrence++; }
        var heritage = ReglesHeritageDD52.option(d);
        if (heritage != null && heritage.utilisationsGratuitesParBonusMaitrise() > 0) reserves.put("MAGIE_ESPECE",new ReserveDD52(heritage.utilisationsGratuitesParBonusMaitrise() * d.valeursCalculees().proficiencyBonus(),0));
        if (d.traitsEspece().contains("SOUFFLE")) reserves.put("SOUFFLE",reserveMaitrise);
        if (d.traitsEspece().contains("ASCENDANCE_GIGANTE")) reserves.put("ASCENDANCE_GIGANTE",reserveMaitrise);
        if (d.traitsEspece().contains("POUSSEE_D_ADRENALINE")) reserves.put("POUSSEE_D_ADRENALINE",new ReserveDD52(d.valeursCalculees().proficiencyBonus(),d.valeursCalculees().proficiencyBonus()));
        if (d.traitsEspece().contains("ACHARNEMENT")) reserves.put("ACHARNEMENT",new ReserveDD52(1,0));
        if (d.preparation().dons().stream().anyMatch(don -> don.identifiant().equals("CHANCEUX")))
            reserves.put("CHANCEUX", reserveMaitrise);
        reserves.put("DES_DE_VIE",new ReserveDD52(1,0));
        return Map.copyOf(reserves);
    }

    private static List<AttaqueDD52> attaques(DonneesCreationDD52 d, List<String> inventaire) {
        var attaques = new ArrayList<AttaqueDD52>(); var v = d.valeursCalculees();
        boolean moine = d.aptitudesClasse().contains("ARTS_MARTIAUX") && d.preparation().armurePortee().equals("AUCUNE") && !d.preparation().bouclierEquipe();
        CaracteristiqueDD52 car = moine && v.modifiers().get(DEXTERITE) > v.modifiers().get(FORCE) ? DEXTERITE : FORCE;
        boolean bagarreur = d.preparation().dons().stream().anyMatch(don -> don.identifiant().equals("BAGARREUR_DE_TAVERNE"));
        String desMainsNues = moine ? "1d6" : bagarreur ? "1d4" : "1";
        attaques.add(new AttaqueDD52("MAINS_NUES",car,v.modifiers().get(car) + v.proficiencyBonus(),v.modifiers().get(car),desMainsNues,
                new ProfilArmeDD52(desMainsNues,"CONTONDANTS",null,Set.of(),5,0,0),null));
        CatalogueArmesDD52.ARMES.values().stream().sorted(Comparator.comparing(ArmeDD52::identifiant)).forEach(arme -> {
            boolean possedee = inventaire.stream().anyMatch(objet -> objet.equals(arme.nom()) || objet.startsWith(arme.nom() + " (") || objet.contains("(" + arme.nom() + ")"));
            if (!possedee) return;
            boolean armeMoine = moine && !arme.distance() && (arme.categorie().equals("ARMES_COURANTES") || arme.legere());
            CaracteristiqueDD52 caracteristique = arme.distance() ? DEXTERITE : FORCE;
            if ((arme.finesse() || armeMoine) && v.modifiers().get(DEXTERITE) > v.modifiers().get(FORCE)) caracteristique = DEXTERITE;
            if (arme.distance() && arme.finesse() && v.modifiers().get(FORCE) > v.modifiers().get(DEXTERITE)) caracteristique = FORCE;
            int mod = v.modifiers().get(caracteristique);
            int bonus = mod + (CatalogueArmesDD52.maitrisee(arme,maitrisesArmes(d)) ? v.proficiencyBonus() : 0)
                    + (arme.distance() && "TIR_A_L_ARC".equals(d.preparation().capacites().styleCombat()) ? 2 : 0);
            String des = armeMoine && arme.profil().desDegats().equals("1d4") ? "1d6" : arme.profil().desDegats();
            attaques.add(new AttaqueDD52(arme.identifiant(),caracteristique,bonus,mod,des,arme.profil(),d.preparation().capacites().bottesArmes().contains(arme.identifiant()) ? arme.botte() : null));
        });
        return List.copyOf(attaques);
    }

    public static FichePersonnageDD52 creer(UUID id, String nom, DonneesCreationDD52 d) {
        var erreurs = manquants(d); require(erreurs.isEmpty(), String.join(" ", erreurs));
        var p = d.preparation(); var identite = p.identite(); var v = d.valeursCalculees();
        var competences = competences(d); var bonus = new TreeMap<String,Integer>();
        COMPETENCES.forEach((competence,car) -> bonus.put(competence, v.modifiers().get(car)
                + (competences.contains(competence) ? v.proficiencyBonus() * (p.capacites().expertises().contains(competence) ? 2 : 1) : 0)));
        if ("THAUMATURGE".equals(p.capacites().ordre())) for (String competence : List.of("ARCANES", "RELIGION")) bonus.merge(competence,Math.max(1,v.modifiers().get(SAGESSE)),Integer::sum);
        if ("MAGICIEN".equals(p.capacites().ordre())) for (String competence : List.of("ARCANES", "NATURE")) bonus.merge(competence,Math.max(1,v.modifiers().get(SAGESSE)),Integer::sum);
        var dons = new TreeSet<String>(); p.dons().forEach(don -> dons.add(don.identifiant()));
        var outils = new TreeSet<>(outilsSansDons(d)); p.dons().forEach(don -> don.maitrises().stream().filter(CatalogueOutilsDD52.tous()::contains).forEach(outils::add));
        var maitrises = new TreeSet<>(competences); maitrises.addAll(outils); maitrises.addAll(maitrisesArmes(d));
        if (dons.contains("BAGARREUR_DE_TAVERNE")) maitrises.add("ARMES_IMPROVISEES");
        int pointsVie = v.baseHitPoints() + (dons.contains("ROBUSTE") ? 2 : 0);
        var langues = new TreeSet<>(d.langues()); if (p.capacites().langueRoublard() != null) langues.add(p.capacites().langueRoublard());
        var magie = magie(d); var sorts = new TreeSet<String>(); magie.forEach(source -> { sorts.addAll(source.toursDeMagie()); sorts.addAll(source.prepares()); });
        var inventaire = equipement(d);
        var armes = inventaire.stream().filter(objet -> CatalogueArmesDD52.ARMES.values().stream().anyMatch(arme -> objet.equals(arme.nom()) || objet.startsWith(arme.nom() + " (") || objet.contains("(" + arme.nom() + ")"))).toList();
        var aptitudes = new TreeSet<>(d.aptitudesClasse()); if (p.capacites().ordre() != null) aptitudes.add(p.capacites().ordre()); if (p.capacites().styleCombat() != null) aptitudes.add(p.capacites().styleCombat()); if (p.capacites().invocation() != null) aptitudes.add(p.capacites().invocation());
        var fiche = new FichePersonnageDD52(id, nom, identite.age(), d.classe(), 1, 0, formationsArmures(d), d.historique(), d.espece(), dons, maitrises, inventaire, langues,
                Objects.toString(identite.passe(), ""), Objects.toString(identite.present(), ""), v.scores(), Objects.toString(identite.apparence(), ""), Objects.toString(identite.personnalite(), ""), identite.alignement(), aptitudes, d.jetsSauvegarde(), bonus,
                10 + bonus.get("PERCEPTION"), pointsVie, v.hitDie(), v.baseInitiative() + (dons.contains("VIGILANT") ? v.proficiencyBonus() : 0), classeArmure(d), armes, List.copyOf(sorts), Objects.toString(identite.genre(), "Non précisé"));
        var bottes = new TreeMap<String,String>(); p.capacites().bottesArmes().forEach(arme -> bottes.put(arme,CatalogueArmesDD52.arme(arme).botte()));
        var heritage = ReglesHeritageDD52.option(d);
        var resistances = new TreeSet<>(d.espece().configuration().resistances());
        if (heritage != null) resistances.addAll(heritage.resistances());
        int vision = Math.max(d.espece().configuration().visionDansLeNoirPieds(),heritage == null ? 0 : heritage.visionDansLeNoirPieds());
        int vitesse = Math.max(d.espece().configuration().vitessePieds(),heritage == null ? 0 : heritage.vitessePieds()); if (!p.armurePortee().equals("AUCUNE") && v.scores().get(FORCE) < CatalogueArmuresDD52.armure(p.armurePortee()).forceRequise()) vitesse = Math.max(0,vitesse - 10);
        var achats = ReglesAchatsDD52.calculer(d);
        fiche.initialiserMecanique(new MecaniqueFicheDD52(p.armurePortee(), p.bouclierEquipe(), identite.taille(), d.espece().configuration().typeCreature(), vitesse, vision,
                resistances, d.espece().configuration().avantagesSauvegarde(), maitrisesArmes(d), outils, p.capacites().expertises(), bottes, v.proficiencyBonus(), attaques(d,inventaire),
                Math.toIntExact(achats.soldeCuivre() / 100), pointsVie, magie, reserves(d), effets(d), heritage == null ? null : new HeritageEspeceDD52(heritage.identifiant(),heritage.nom(),
                        heritage.resistances().size() == 1 ? heritage.resistances().iterator().next() : null), achats.soldeCuivre(), achats.lignes()));
        return fiche;
    }
}
