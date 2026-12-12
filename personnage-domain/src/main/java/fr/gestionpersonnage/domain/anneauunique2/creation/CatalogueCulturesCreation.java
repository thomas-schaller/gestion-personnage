package fr.gestionpersonnage.domain.anneauunique2.creation;

import fr.gestionpersonnage.domain.anneauunique2.Attributs;
import fr.gestionpersonnage.domain.anneauunique2.Culture;
import fr.gestionpersonnage.domain.anneauunique2.Competence;
import fr.gestionpersonnage.domain.anneauunique2.NiveauDeVie;
import fr.gestionpersonnage.domain.anneauunique2.RangCompetence;
import java.util.EnumMap;
import java.util.Set;

import static fr.gestionpersonnage.domain.anneauunique2.Competence.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Catalogue ouvert, construit à partir de configurations de culture. */
public final class CatalogueCulturesCreation {
    private final Map<String, CultureCreation> parIdentifiant;
    private final List<CultureCreation> cultures;

    public CatalogueCulturesCreation(List<CultureCreation> cultures) {
        var index = new LinkedHashMap<String, CultureCreation>();
        for (var culture : cultures) {
            if (culture == null || index.putIfAbsent(culture.identifiant(), culture) != null) {
                throw new IllegalArgumentException("Culture absente ou identifiant dupliqué dans le catalogue.");
            }
        }
        this.parIdentifiant = Map.copyOf(index);
        this.cultures = List.copyOf(index.values());
    }

    public List<CultureCreation> toutes() { return cultures; }

    public CultureCreation pourIdentifiant(String identifiant) {
        require(identifiant != null, "La culture est obligatoire.");
        var culture = parIdentifiant.get(identifiant);
        if (culture == null) throw new CultureCreationInconnue(identifiant);
        return culture;
    }

    public static CatalogueCulturesCreation livreDeBase() {
        return new CatalogueCulturesCreation(List.of(
                new CultureCreation("BARDINGS", new Culture("Bardides"),
                        20, 8, 12, List.of(
                        new Attributs(5, 7, 2), new Attributs(4, 7, 3),
                        new Attributs(5, 6, 3), new Attributs(4, 6, 4),
                        new Attributs(5, 5, 4), new Attributs(6, 6, 2)),
                        new ReglesCulturelles("Cœur vaillant", NiveauDeVie.PROSPERE,
                                Set.of("Dalien", "Langue commune"),
                                rangsCommuns(1, 2, 3, 1, 1, 0, 0, 2, 1, 2, 0, 1, 1, 2, 0, 1, 2, 1),
                                Set.of(INSPIRATION, ATHLETISME), Set.of(ARCS, EPEES),
                                Set.of("Audacieux", "Ardent", "Beau", "Farouche", "Généreux", "Fier", "Grand", "Volontaire"))),
                new CultureCreation("DWARVES_OF_DURINS_FOLK", new Culture("Nains du peuple de Durin"),
                        22, 8, 10, List.of(
                        new Attributs(7, 2, 5), new Attributs(7, 3, 4),
                        new Attributs(6, 3, 5), new Attributs(6, 4, 4),
                        new Attributs(5, 4, 5), new Attributs(6, 2, 6)),
                        new ReglesCulturelles("Redoutable", NiveauDeVie.PROSPERE,
                                Set.of("Khuzdul", "Langue commune"),
                                rangsCommuns(2, 0, 0, 1, 3, 0, 0, 0, 3, 0, 0, 2, 1, 1, 2, 2, 1, 1),
                                Set.of(VOYAGE, ARTISANAT), Set.of(HACHES, EPEES),
                                Set.of("Rusé", "Farouche", "Altier", "Fier", "Secret", "Sévère", "Prudent", "Volontaire"))),
                new CultureCreation("ELVES_OF_LINDON", new Culture("Elfes de Lindon"),
                        20, 8, 12, List.of(
                        new Attributs(5, 2, 7), new Attributs(4, 3, 7),
                        new Attributs(5, 3, 6), new Attributs(4, 4, 6),
                        new Attributs(5, 4, 5), new Attributs(6, 2, 6)),
                        new ReglesCulturelles("Talent elfique", NiveauDeVie.FRUGAL,
                                Set.of("Sindarin", "Langue commune"),
                                rangsCommuns(2, 1, 0, 2, 0, 3, 2, 0, 0, 2, 1, 0, 2, 0, 0, 2, 0, 3),
                                Set.of(CHANT, CONNAISSANCES), Set.of(ARCS, LANCES),
                                Set.of("Beau", "Vue perçante", "Altier", "Joyeux", "Patient", "Subtil", "Rapide", "Prudent"))),
                new CultureCreation("HOBBITS", new Culture("Hobbits de la Comté"),
                        18, 10, 12, List.of(
                        new Attributs(3, 6, 5), new Attributs(3, 7, 4),
                        new Attributs(2, 7, 5), new Attributs(4, 6, 4),
                        new Attributs(4, 5, 5), new Attributs(2, 6, 6)),
                        new ReglesCulturelles("Sens hobbit", NiveauDeVie.COURANT,
                                Set.of("Langue commune"),
                                rangsCommuns(0, 0, 2, 0, 0, 3, 2, 2, 0, 0, 1, 0, 2, 2, 3, 1, 0, 0),
                                Set.of(DISCRETION, COURTOISIE), Set.of(ARCS, EPEES),
                                Set.of("Ardent", "Éloquent", "Fidèle", "Honorable", "Curieux", "Vue perçante", "Joyeux", "Rustique"))),
                new CultureCreation("MEN_OF_BREE", new Culture("Hommes de Bree"),
                        20, 10, 10, List.of(
                        new Attributs(2, 5, 7), new Attributs(3, 4, 7),
                        new Attributs(3, 5, 6), new Attributs(4, 4, 6),
                        new Attributs(4, 5, 5), new Attributs(2, 6, 6)),
                        new ReglesCulturelles("Sang de Bree", NiveauDeVie.COURANT,
                                Set.of("Langue commune"),
                                rangsCommuns(0, 2, 2, 1, 1, 1, 1, 2, 1, 1, 0, 1, 1, 3, 2, 2, 0, 0),
                                Set.of(INTUITION, ENIGMES), Set.of(HACHES, LANCES),
                                Set.of("Rusé", "Éloquent", "Fidèle", "Généreux", "Curieux", "Patient", "Rustique", "Sincère"))),
                // Profils avant le bonus d'attribut au choix de l'avantage culturel.
                new CultureCreation("RANGERS_OF_THE_NORTH", new Culture("Rôdeurs du Nord"),
                        20, 6, 14, List.of(
                        new Attributs(7, 5, 2), new Attributs(7, 4, 3),
                        new Attributs(6, 5, 3), new Attributs(6, 4, 4),
                        new Attributs(5, 5, 4), new Attributs(6, 6, 2)),
                        new ReglesCulturelles("Rois des Hommes", NiveauDeVie.FRUGAL,
                                Set.of("Langue commune"),
                                rangsCommuns(1, 0, 0, 2, 2, 2, 2, 0, 1, 2, 2, 2, 0, 0, 0, 0, 2, 2),
                                Set.of(CHASSE, CONNAISSANCES), Set.of(LANCES, EPEES),
                                Set.of("Audacieux", "Honorable", "Secret", "Sévère", "Subtil", "Rapide", "Grand", "Sincère")))));
    }

    /** Ordre des compétences communes : Présence, Inspiration, Persuasion, puis les cinq lignes suivantes. */
    private static Map<Competence, RangCompetence> rangsCommuns(int... valeurs) {
        var competences = List.of(PRESENCE, INSPIRATION, PERSUASION, ATHLETISME, VOYAGE, DISCRETION,
                VIGILANCE, INTUITION, INSPECTION, CHASSE, SOINS, EXPLORATION,
                CHANT, COURTOISIE, ENIGMES, ARTISANAT, ART_GUERRE, CONNAISSANCES);
        require(valeurs.length == competences.size(), "Le tableau culturel doit contenir dix-huit rangs.");
        var rangs = new EnumMap<Competence, RangCompetence>(Competence.class);
        for (int i = 0; i < valeurs.length; i++) {
            require(valeurs[i] >= 0 && valeurs[i] <= 3, "Rang culturel initial invalide.");
            rangs.put(competences.get(i), RangCompetence.values()[valeurs[i]]);
        }
        return rangs;
    }
}
