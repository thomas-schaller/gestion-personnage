package fr.gestionpersonnage.domain.dnd52.creation;

import java.util.List;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Brouillon des décisions de préparation ; les champs manquants sont exigés à la finalisation. */
public record PreparationFicheDD52(IdentiteDD52 identite, ChoixCapacitesDD52 capacites,
        List<SelectionDonDD52> dons, SelectionSortsDD52 sorts, String equipementClasse,
        String armurePortee, boolean bouclierEquipe, String outilEquipementClasse, SelectionHeritageDD52 heritage, String outilEquipementHistorique, List<AchatEquipementDD52> achats) {
    public PreparationFicheDD52(IdentiteDD52 identite, ChoixCapacitesDD52 capacites,
            List<SelectionDonDD52> dons, SelectionSortsDD52 sorts, String equipementClasse,
            String armurePortee, boolean bouclierEquipe, String outilEquipementClasse,
            SelectionHeritageDD52 heritage, String outilEquipementHistorique) {
        this(identite,capacites,dons,sorts,equipementClasse,armurePortee,bouclierEquipe,outilEquipementClasse,heritage,outilEquipementHistorique,List.of());
    }
    public PreparationFicheDD52(IdentiteDD52 identite, ChoixCapacitesDD52 capacites,
            List<SelectionDonDD52> dons, SelectionSortsDD52 sorts, String equipementClasse,
            String armurePortee, boolean bouclierEquipe, String outilEquipementClasse, SelectionHeritageDD52 heritage) {
        this(identite,capacites,dons,sorts,equipementClasse,armurePortee,bouclierEquipe,outilEquipementClasse,heritage,null);
    }
    public PreparationFicheDD52(IdentiteDD52 identite, ChoixCapacitesDD52 capacites,
            List<SelectionDonDD52> dons, SelectionSortsDD52 sorts, String equipementClasse,
            String armurePortee, boolean bouclierEquipe, String outilEquipementClasse) {
        this(identite,capacites,dons,sorts,equipementClasse,armurePortee,bouclierEquipe,outilEquipementClasse,null);
    }
    public PreparationFicheDD52 {
        identite = identite == null ? IdentiteDD52.vide() : identite;
        capacites = capacites == null ? ChoixCapacitesDD52.vide() : capacites;
        dons = dons == null ? List.of() : dons;
        require(dons.stream().allMatch(java.util.Objects::nonNull), "Les dons ne peuvent pas contenir de valeur nulle.");
        dons = List.copyOf(dons);
        achats = achats == null ? List.of() : achats;
        require(achats.stream().allMatch(java.util.Objects::nonNull), "Les achats ne peuvent pas contenir de valeur nulle.");
        achats = List.copyOf(achats);
        require(achats.stream().map(AchatEquipementDD52::identifiant).distinct().count() == achats.size(), "Regrouper les quantités d'un même article.");
        sorts = sorts == null ? SelectionSortsDD52.vide() : sorts;
    }
    public static PreparationFicheDD52 vide() { return new PreparationFicheDD52(null, null, null, null, null, null, false, null); }
    PreparationFicheDD52 avecDonHistoriqueAutomatique(String identifiant) {
        if (identifiant == null || !dons.isEmpty()) return this;
        var don = new SelectionDonDD52(identifiant, null, null, null, null);
        try {
            FinalisationDD52.validerDon(don, new java.util.HashSet<>(), true);
        } catch (fr.gestionpersonnage.domain.ViolationRegles choixNecessaire) {
            return this;
        }
        return new PreparationFicheDD52(identite, capacites, List.of(don), sorts, equipementClasse,
                armurePortee, bouclierEquipe, outilEquipementClasse, heritage, outilEquipementHistorique, achats);
    }
    PreparationFicheDD52 apresClasse() {
        var c = capacites;
        return new PreparationFicheDD52(identite,
                new ChoixCapacitesDD52(null, null, null, null, null, null, c.outilsHistorique(), c.competencesEspece(), null),
                dons, SelectionSortsDD52.vide(), null, null, false, null, heritage, outilEquipementHistorique, achats);
    }
    PreparationFicheDD52 apresHistorique() {
        var c = capacites;
        return new PreparationFicheDD52(identite,
                new ChoixCapacitesDD52(c.ordre(), c.styleCombat(), c.invocation(), null, c.bottesArmes(), c.outilsClasse(), null, c.competencesEspece(), c.langueRoublard()),
                null, sorts, equipementClasse, armurePortee, bouclierEquipe, outilEquipementClasse, heritage, null, achats);
    }
    PreparationFicheDD52 apresEspece(ConfigurationEspeceDD52 espece) {
        var c = capacites; var i = identite;
        String taille = i.taille() != null && espece.taillesProposees().contains(i.taille()) ? i.taille() : null;
        var nouvelleIdentite = new IdentiteDD52(i.age(), taille, i.alignement(), i.genre(), i.passe(), i.present(), i.apparence(), i.personnalite());
        return new PreparationFicheDD52(nouvelleIdentite,
                new ChoixCapacitesDD52(c.ordre(), c.styleCombat(), c.invocation(), c.expertises(), c.bottesArmes(), c.outilsClasse(), c.outilsHistorique(), null, c.langueRoublard()),
                dons.isEmpty() || espece.donOrigineAuChoix() ? dons : dons.subList(0, 1), sorts, equipementClasse, armurePortee, bouclierEquipe, outilEquipementClasse, null, outilEquipementHistorique, achats);
    }
    PreparationFicheDD52 apresCompetences() {
        var c = capacites;
        return new PreparationFicheDD52(identite,
                new ChoixCapacitesDD52(c.ordre(), c.styleCombat(), c.invocation(), null, c.bottesArmes(), c.outilsClasse(), c.outilsHistorique(), c.competencesEspece(), c.langueRoublard()),
                dons, sorts, equipementClasse, armurePortee, bouclierEquipe, outilEquipementClasse, heritage, outilEquipementHistorique, achats);
    }
    PreparationFicheDD52 apresLangues(java.util.Set<String> langues) {
        var c = capacites;
        return new PreparationFicheDD52(identite,
                new ChoixCapacitesDD52(c.ordre(), c.styleCombat(), c.invocation(), c.expertises(), c.bottesArmes(), c.outilsClasse(), c.outilsHistorique(), c.competencesEspece(),
                        langues.contains(c.langueRoublard() == null ? "" : c.langueRoublard()) ? null : c.langueRoublard()),
                dons, sorts, equipementClasse, armurePortee, bouclierEquipe, outilEquipementClasse, heritage, outilEquipementHistorique, achats);
    }
    PreparationFicheDD52 apresEquipementHistorique() {
        return new PreparationFicheDD52(identite, capacites, dons, sorts, equipementClasse, armurePortee, bouclierEquipe, outilEquipementClasse, heritage, null, achats);
    }

}
