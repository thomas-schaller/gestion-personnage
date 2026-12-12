package fr.gestionpersonnage.domain.anneauunique2.creation;

import java.util.Objects;

import fr.gestionpersonnage.domain.anneauunique2.Competence;
import fr.gestionpersonnage.domain.anneauunique2.NiveauDeVie;
import fr.gestionpersonnage.domain.anneauunique2.RangCompetence;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import java.util.Collections;
import java.util.TreeSet;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Données fixes et choix proposés par une culture, avant vocation et expérience. */
public record ReglesCulturelles(String avantageCulturel, NiveauDeVie niveauDeVie,
                               Set<String> langues, Map<Competence, RangCompetence> competencesInitiales,
                               Set<Competence> favoritesProposees, Set<Competence> combatsPrincipauxProposes,
                               Set<String> particularitesProposees) {
    public ReglesCulturelles {
        require(avantageCulturel != null && !avantageCulturel.isBlank() && niveauDeVie != null,
                "L'avantage culturel et le niveau de vie sont obligatoires.");
        require(langues != null && !langues.isEmpty() && langues.stream().allMatch(ReglesCulturelles::texteRenseigne),
                "Les langues culturelles doivent être renseignées.");
        require(competencesInitiales != null && competencesInitiales.keySet().stream().allMatch(Objects::nonNull)
                && competencesInitiales.values().stream().allMatch(Objects::nonNull), "Les rangs culturels doivent concerner les compétences communes.");
        require(competencesInitiales.entrySet().stream().allMatch(e -> !e.getKey().isEstCompetenceCombat() || e.getValue() == RangCompetence.AUCUNE),
                "Les rangs de combat sont déterminés par un choix du joueur.");
        var rangs = new EnumMap<Competence, RangCompetence>(Competence.class);
        for (var competence : Competence.values()) {
            if (!competence.isEstCompetenceCombat()) {
                require(competencesInitiales.containsKey(competence), "Toutes les compétences communes doivent avoir un rang culturel.");
            }
            rangs.put(competence, competencesInitiales.getOrDefault(competence, RangCompetence.AUCUNE));
        }
        require(favoritesProposees != null && !favoritesProposees.isEmpty()
                && favoritesProposees.stream().allMatch(c -> c != null && !c.isEstCompetenceCombat()), "Choix de compétences favorites invalides.");
        require(combatsPrincipauxProposes != null && !combatsPrincipauxProposes.isEmpty()
                && combatsPrincipauxProposes.stream().allMatch(c -> c != null && c.isEstCompetenceCombat()), "Choix de compétences de combat invalides.");
        require(particularitesProposees != null && particularitesProposees.size() >= 2
                && particularitesProposees.stream().allMatch(ReglesCulturelles::texteRenseigne), "Les particularités proposées doivent être renseignées.");
        langues = Collections.unmodifiableSet(new TreeSet<>(langues));
        competencesInitiales = Map.copyOf(rangs);
        favoritesProposees = Collections.unmodifiableSet(new TreeSet<>(favoritesProposees));
        combatsPrincipauxProposes = Collections.unmodifiableSet(new TreeSet<>(combatsPrincipauxProposes));
        particularitesProposees = Collections.unmodifiableSet(new TreeSet<>(particularitesProposees));
    }

    private static boolean texteRenseigne(String texte) { return texte != null && !texte.isBlank(); }
}
