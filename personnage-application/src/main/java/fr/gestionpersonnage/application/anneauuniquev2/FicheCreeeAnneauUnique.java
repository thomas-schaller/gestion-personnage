package fr.gestionpersonnage.application.anneauuniquev2;

import fr.gestionpersonnage.domain.anneauunique2.*;
import java.util.*;

/** Instantané initial de la fiche créée, indépendant du parcours et de ses métadonnées. */
public record FicheCreeeAnneauUnique(UUID id,
        String nom,
        int age,
        Culture culture,
        String avantageCulturel,
        Attributs attributs,
        CaracteristiquesDerivees derivees,
        int endurance,
        int espoir,
        int parade,
        Map<Competence, RangCompetence> competences,
        Set<String> particularites,
        Vocation vocation,
        int experienceAcquise,
        Map<String, Integer> depensesExperience,
        List<String> equipement,
        int vaillance,
        int sagesse,
        List<String> recompenses,
        List<String> vertus,
        Set<Competence> favorites,
        EquipementCombat combat,
        NiveauDeVie niveauDeVie,
        Set<String> langues,
        String histoire,
        Caracteristique seuilAmeliore,
        SeuilsReussite seuilsReussite,
        int charge,
        int protection,
        int bonusJetProtection, AvantageCulturel effetCulturel, boolean jetVaillanceFavori, boolean jetSagesseFavori,
        int bonusDesContreAvarice, int bonusCommunaute, int bonusDegatsCoupPuissant, int bonusDeDestinPerforer, Monture monture) {
    public FicheCreeeAnneauUnique {
        competences = Map.copyOf(competences);
        particularites = Collections.unmodifiableSet(new TreeSet<>(particularites));
        depensesExperience = Map.copyOf(depensesExperience);
        equipement = List.copyOf(equipement);
        recompenses = List.copyOf(recompenses);
        vertus = List.copyOf(vertus);
        favorites = Collections.unmodifiableSet(new TreeSet<>(favorites));
        langues = Collections.unmodifiableSet(new TreeSet<>(langues));
    }
    public static FicheCreeeAnneauUnique depuis(UUID id, FichePersonnageAnneauUnique2 f) {
        return new FicheCreeeAnneauUnique(id, f.nom(), f.getAge(), f.culture(), f.avantageCulturel(), f.attributs(), f.caracteristiquesDerivees(), f.getEndurance(), f.getEspoir(), f.getParade(), f.getCompetences(), f.particularites(), f.vocation(), f.experienceAcquise(), f.depensesExperience(), f.equipement(), f.vaillance(), f.sagesse(), f.recompenses(), f.vertus(), f.getCompetencesFavorites(), f.getEquipementCombat(), f.getNiveauDeVie(), f.getLangues(), f.getHistoire(), f.getSeuilAmeliore(), f.getSeuilsReussite(), f.getCharge(), f.getProtection(), f.getBonusJetProtection(), f.getEffetCulturel(), f.estJetVaillanceFavori(), f.estJetSagesseFavori(), f.getBonusDesContreAvarice(), f.getBonusCommunaute(), f.getBonusDegatsCoupPuissant(), f.getBonusDeDestinPerforer(),f.getMonture());
    }
    // API publique conservée pour les clients et les extensions du domaine.
    @SuppressWarnings("unused")
    public FichePersonnageAnneauUnique2 fiche() {
        var fiche = new FichePersonnageAnneauUnique2(nom, age, culture, avantageCulturel, attributs, derivees, endurance, espoir, parade, competences, particularites, vocation, experienceAcquise, depensesExperience, equipement, vaillance, sagesse, recompenses, vertus, favorites, combat, niveauDeVie, langues, histoire);
        fiche.setSeuilAmeliore(seuilAmeliore);
        fiche.setMonture(monture);
        return fiche;
    }
}
