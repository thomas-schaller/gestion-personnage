package fr.gestionpersonnage.domain.dnd52.creation;

import fr.gestionpersonnage.domain.dnd52.*;
import java.util.*;
import static fr.gestionpersonnage.domain.ViolationRegles.require;
import static fr.gestionpersonnage.domain.dnd52.creation.FinalisationDD52.*;

/** Refuse les choix impossibles sans exiger les choix qui n'ont pas encore été faits. */
public final class ReglesPreparationProgressiveDD52 {
    private ReglesPreparationProgressiveDD52() { }

    public static void verifier(DonneesCreationDD52 d) {
        require(d.classe() != null, "Choisir la classe avant de préparer la fiche.");
        var p = d.preparation(); var i = p.identite(); var c = p.capacites();
        if (i.alignement() != null) require(ALIGNEMENTS.contains(i.alignement()), "Alignement inconnu.");
        if (i.taille() != null && d.espece() != null)
            require(d.espece().configuration().taillesProposees().contains(i.taille()), "Choisir une taille proposée par l'espèce.");
        if (p.equipementClasse() != null) require(d.classe().configuration().equipementsProposes().stream()
                .anyMatch(e -> e.identifiant().equals(p.equipementClasse())), "Équipement de classe inconnu.");
        if (p.armurePortee() != null) require((p.armurePortee().equals("AUCUNE") || CatalogueArmuresDD52.ARMURES.containsKey(p.armurePortee())), "Armure inconnue.");
        for (String outil : Arrays.asList(p.outilEquipementClasse(), p.outilEquipementHistorique()))
            if (outil != null) require(CatalogueOutilsDD52.tous().contains(outil), "Outil d'équipement inconnu.");
        verifierOutils(c.outilsClasse(), d.classe().configuration().choixOutils());
        if (d.historique() != null) verifierOutils(c.outilsHistorique(), d.historique().configuration().choixOutils());
        else require(c.outilsHistorique().isEmpty(), "Choisir l'historique avant ses outils.");
        var profil = d.classe().configuration().profilCapacites();
        option(c.ordre(), profil.ordres(), "Ordre"); option(c.styleCombat(), profil.stylesCombat(), "Style de combat");
        option(c.invocation(), profil.invocations(), "Invocation");
        require(c.expertises().size() <= profil.nombreExpertises() && ConfigurationsSRDDD52.COMPETENCES.containsAll(c.expertises()), "Expertises invalides.");
        require(c.bottesArmes().size() <= profil.nombreBottes(), "Trop de bottes d'armes.");
        var maitrises = new HashSet<>(d.maitrisesArmes());
        if (Set.of("PROTECTEUR", "GARDIEN").contains(Objects.toString(c.ordre(), ""))) maitrises.add("ARMES_DE_GUERRE");
        for (String id : c.bottesArmes()) require(CatalogueArmesDD52.maitrisee(CatalogueArmesDD52.arme(id), maitrises), "La botte nécessite la maîtrise de l'arme.");
        if (d.espece() != null) {
            var config = d.espece().configuration();
            require(c.competencesEspece().size() <= config.nombreCompetencesAuChoix()
                    && config.competencesProposees().containsAll(c.competencesEspece()), "Compétences d'espèce invalides.");
            require(Collections.disjoint(c.competencesEspece(), d.competences()), "Choisir des compétences d’espèce qui ne sont pas déjà maîtrisées.");
            if (p.heritage() != null) {
                var h = config.heritages().get(p.heritage().heritage()); require(h != null, "Héritage inconnu pour cette espèce.");
                var car = p.heritage().caracteristiqueMagie();
                require(car == null || h.caracteristiqueMagieAuChoix() && Set.of(CaracteristiqueDD52.INTELLIGENCE, CaracteristiqueDD52.SAGESSE, CaracteristiqueDD52.CHARISME).contains(car), "Caractéristique de magie d'héritage invalide.");
            }
        } else require(c.competencesEspece().isEmpty() && p.heritage() == null, "Choisir l'espèce avant ses capacités.");
        if (c.langueRoublard() != null) require(d.aptitudesClasse().contains("ARGOT_DES_VOLEURS") && languesSupplementaires().contains(c.langueRoublard())
                && !d.langues().contains(c.langueRoublard()), "Langue supplémentaire du roublard invalide.");
        verifierDons(d);
        ReglesAchatsDD52.verifier(d);
        var magie = profil.magie(); var sorts = p.sorts();
        String liste = magie == null ? d.classe().identifiant() : magie.listeSorts();
        int tours = magie == null ? 0 : magie.toursDeMagie();
        if (Set.of("THAUMATURGE", "MAGICIEN").contains(Objects.toString(c.ordre(), ""))
                || c.ordre() == null && (profil.ordres().contains("THAUMATURGE") || profil.ordres().contains("MAGICIEN"))) tours++;
        verifierSorts(sorts.toursDeMagie(), liste, 0, tours, false);
        verifierSorts(sorts.prepares(), liste, 1, magie == null ? 0 : magie.sortsPrepares(), false);
        verifierSorts(sorts.grimoire(), liste, 1, magie == null ? 0 : magie.sortsGrimoire(), false);
        boolean tome = "PACTE_DU_GRIMOIRE".equals(c.invocation());
        verifierSorts(sorts.toursDuTome(), null, 0, tome ? 3 : 0, false);
        verifierSorts(sorts.rituelsDuTome(), null, 1, tome ? 2 : 0, false);
        for (String id : sorts.rituelsDuTome()) require(CatalogueSortsDD52.sort(id).rituel(), "Le Tome nécessite des rituels.");
    }

    private static void verifierDons(DonneesCreationDD52 d) {
        var dons = d.preparation().dons();
        int nombre = d.espece() == null || d.espece().configuration().donOrigineAuChoix() ? 2 : 1;
        require(dons.size() <= nombre, "Trop de dons d'origine.");
        require(dons.isEmpty() || d.historique() != null, "Choisir l'historique avant les dons.");
        if (!dons.isEmpty()) require(dons.getFirst().identifiant().equals(d.historique().configuration().donOrigine()), "Le premier don est celui de l'historique.");
        var acquis = new HashSet<>(d.competences()); acquis.addAll(d.outilsMaitrises());
        var c = d.preparation().capacites(); acquis.addAll(c.competencesEspece()); acquis.addAll(c.outilsClasse()); acquis.addAll(c.outilsHistorique());
        var uniques = new HashSet<String>();
        for (var don : dons) {
            require(don.identifiant().equals("DOUE") || uniques.add(don.identifiant()), "Don d'origine non répétable.");
            validerDon(don, acquis, false);
        }
    }
    private static void option(String id, Set<String> options, String nom) {
        require(id == null || options.contains(id), nom + " non proposé par la classe.");
    }
    private static void verifierOutils(Set<String> ids, ChoixOutilsDD52 choix) {
        var autorises = new HashSet<String>(); choix.categories().forEach(c -> autorises.addAll(CatalogueOutilsDD52.CATEGORIES.getOrDefault(c, Set.of())));
        require(ids.size() <= choix.nombre() && autorises.containsAll(ids), "Outils non proposés par la configuration.");
    }
}

