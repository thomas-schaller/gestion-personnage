package fr.gestionpersonnage.domain.anneauunique2.creation;

import fr.gestionpersonnage.domain.anneauunique2.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Noyau culturel du livre de base v2, sans vertus, récompenses ou équipement. */
public final class ReglesCreation {
    private ReglesCreation() { }

    public static ValeursCalculees calculate(Choix details) {
        var donnees = details.donnees();
        if (donnees.attributs() == null) return null;
        var derivees = donnees.caracteristiquesDerivees();
        return new ValeursCalculees(donnees.attributs(), donnees.seuilsReussite(),
                derivees.enduranceMax(), derivees.espoirMax(), derivees.paradeDeBase(), donnees.vaillance(), donnees.sagesse());
    }

    public static Options options(CatalogueCulturesCreation catalogue) {
        var presets = new LinkedHashMap<String, List<Attributs>>();
        var regles = new LinkedHashMap<String, ReglesCulturelles>();
        for (var culture : catalogue.toutes()) {
            presets.put(culture.identifiant(), culture.presets());
            regles.put(culture.identifiant(), culture.reglesCulturelles());
        }
        var vocations = new java.util.EnumMap<Vocation, java.util.Set<Competence>>(Vocation.class);
        for (var vocation : Vocation.values()) vocations.put(vocation, ReglesFinalisation.favoritesVocation(vocation));
        return new Options(Map.copyOf(presets), List.of(Vocation.values()), Map.copyOf(regles), List.of(Vertu.values()), List.of(Recompense.values()), Map.copyOf(vocations), List.of(Caracteristique.values()), CatalogueEquipement.ARTICLES.values(),CatalogueMontures.TYPES,CatalogueMontures.VIGUEUR,CatalogueLangues.LANGUES,
                TraductionsAnneauUnique.VOCATIONS,TraductionsAnneauUnique.VERTUS,TraductionsAnneauUnique.RECOMPENSES,
                java.util.Arrays.stream(Vocation.values()).collect(java.util.stream.Collectors.toUnmodifiableMap(v->v,Vocation::getVoieOmbre)),
                java.util.Arrays.stream(Competence.values()).collect(java.util.stream.Collectors.toUnmodifiableMap(v->v,Competence::getNom)),TraductionsAnneauUnique.QUALITES,
                Map.of(NiveauDeVie.PAUVRE,"Pauvre",NiveauDeVie.FRUGAL,"Frugal",NiveauDeVie.COURANT,"Courant",NiveauDeVie.PROSPERE,"Prospère",NiveauDeVie.RICHE,"Riche",NiveauDeVie.TRES_RICHE,"Très riche"),
                catalogue.toutes().stream().collect(java.util.stream.Collectors.toUnmodifiableMap(CultureCreation::identifiant,c->c.culture().nom())), ReglesFinalisation.ENNEMIS_CHAMPION,
                java.util.Arrays.stream(AvantageCulturel.values()).collect(java.util.stream.Collectors.toUnmodifiableMap(a->a,AvantageCulturel::libelle)),
                java.util.Arrays.stream(Competence.values()).filter(Competence::isEstCompetenceCombat).toList(),
                List.of("Corde", "Lanterne", "Pipe", "Couverture", "Ustensiles de cuisine", "Instrument de musique", "Matériel d’écriture", "Outils d’artisan", "Bâton de marche", "Sac de couchage"),
                ReglesFinalisation.NOMBRE_OBJETS_UTILES,
                List.of(NiveauDeVie.values()),
                catalogue.toutes().stream().collect(java.util.stream.Collectors.toUnmodifiableMap(CultureCreation::identifiant,
                    c -> CatalogueEquipement.ARTICLES.values().stream().filter(a -> ReglesFinalisation.objetAutoriseParCulture(AvantageCulturel.depuis(c.reglesCulturelles().avantageCulturel()), a)).map(ArticleEquipement::identifiant).toList())),
                java.util.Arrays.stream(Competence.values()).collect(java.util.stream.Collectors.toUnmodifiableMap(c -> c,
                    c -> java.util.stream.IntStream.rangeClosed(0, c.isEstCompetenceCombat() ? 3 : 4).boxed().collect(java.util.stream.Collectors.toUnmodifiableMap(r -> r, r -> ReglesFinalisation.cout(c, 0, r))))),
                10, java.util.Arrays.stream(Recompense.values()).collect(java.util.stream.Collectors.toUnmodifiableMap(r -> r, Recompense::cibles)),
                java.util.Arrays.stream(RangCompetence.values()).collect(java.util.stream.Collectors.toUnmodifiableMap(r -> r, RangCompetence::getValeur)));
    }
}
