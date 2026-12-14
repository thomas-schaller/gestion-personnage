package fr.gestionpersonnage.domain.dnd52.creation;

import fr.gestionpersonnage.domain.dnd52.*;
import java.util.*;

/** Référentiels des choix de niveau 1, exposés par le guide. */
public record OptionsFinalisationDD52(Collection<SortDD52> sorts, Collection<ArmeDD52> armes,
        Map<String,Set<String>> outilsParCategorie, Set<String> outils, Collection<EffetCapaciteDD52> effets,
        List<String> donsOrigine, List<String> stylesCombat, List<String> invocationsNiveau1, Set<String> languesRoublard,
        Map<String,String> nomsOutils, Map<String,String> nomsCategoriesOutils, Map<String,Set<String>> outilsParDon, Set<String> languesStandard, Map<String,String> nomsLangues,
        Map<String,String> nomsAlignements, Map<String,String> nomsOrdres, Map<String,String> nomsStylesCombat, Collection<ArticleEquipementDD52> equipementAchetable, Collection<ArmureDD52> armures,
        Map<String,String> nomsCapacites, Map<String,String> nomsProprietesArmes, Map<String,String> nomsTypesDegats,
        Map<String,String> nomsEtats, Map<String,String> nomsTailles, Map<String,String> nomsTypesCreature,
        Map<String,String> nomsActions, Map<String,String> nomsRessources) {
    public static OptionsFinalisationDD52 srd() {
        return new OptionsFinalisationDD52(CatalogueSortsDD52.sorts(), CatalogueArmesDD52.ARMES.values(),
                CatalogueOutilsDD52.CATEGORIES, CatalogueOutilsDD52.tous(), CatalogueEffetsDD52.EFFETS.values(),
                CatalogueDonsOrigineDD52.IDENTIFIANTS,
                List.of("TIR_A_L_ARC", "DEFENSE", "COMBAT_A_DEUX_MAINS", "COMBAT_A_DEUX_ARMES"),
                List.of("ARMURE_D_OMBRES", "ESPRIT_OCCULTE", "PACTE_DE_LA_LAME", "PACTE_DE_LA_CHAINE", "PACTE_DU_GRIMOIRE"), FinalisationDD52.languesSupplementaires(),
                CatalogueOutilsDD52.NOMS, CatalogueOutilsDD52.NOMS_CATEGORIES,
                Map.of("DOUE", java.util.stream.Stream.concat(ConfigurationsSRDDD52.COMPETENCES.stream(), CatalogueOutilsDD52.tous().stream()).collect(java.util.stream.Collectors.toUnmodifiableSet()),
                        "FACONNEUR", CatalogueDonsOrigineDD52.outilsProposes("FACONNEUR"),
                        "MUSICIEN", CatalogueDonsOrigineDD52.outilsProposes("MUSICIEN")),
                ConfigurationsSRDDD52.LANGUES_STANDARD, TraductionsCreationDD52.NOMS_LANGUES, TraductionsCreationDD52.NOMS_ALIGNEMENTS,
                TraductionsCreationDD52.NOMS_ORDRES, TraductionsCreationDD52.NOMS_STYLES, CatalogueEquipementDD52.ARTICLES.values(), CatalogueArmuresDD52.ARMURES.values(),
                TraductionsReglesDD52.NOMS_CAPACITES, TraductionsReglesDD52.NOMS_PROPRIETES_ARMES, TraductionsReglesDD52.NOMS_TYPES_DEGATS,
                TraductionsReglesDD52.NOMS_ETATS, TraductionsReglesDD52.NOMS_TAILLES, TraductionsReglesDD52.NOMS_TYPES_CREATURE,
                TraductionsReglesDD52.NOMS_ACTIONS, TraductionsReglesDD52.nomsRessources());
    }
}
