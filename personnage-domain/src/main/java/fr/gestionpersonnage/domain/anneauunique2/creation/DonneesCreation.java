package fr.gestionpersonnage.domain.anneauunique2.creation;

import java.util.Objects;

import fr.gestionpersonnage.domain.anneauunique2.Attributs;
import fr.gestionpersonnage.domain.anneauunique2.CaracteristiquesDerivees;
import fr.gestionpersonnage.domain.anneauunique2.Competence;
import fr.gestionpersonnage.domain.anneauunique2.NiveauDeVie;
import fr.gestionpersonnage.domain.anneauunique2.RangCompetence;
import fr.gestionpersonnage.domain.anneauunique2.SeuilsReussite;

import java.util.Map;
import java.util.Set;
import java.util.Collections;
import java.util.TreeSet;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Instantané des données déjà acquises ; null signifie qu'une information n'est pas encore déterminée.
 * La création mutable remplace cet instantané après chaque décision validée.
 * Le nom est conservé dans les métadonnées de la création, sans duplication ici.
 */
public record DonneesCreation(String avantageCulturel, NiveauDeVie niveauDeVie, Set<String> langues,
                             Attributs attributs, CaracteristiquesDerivees caracteristiquesDerivees,
                             Map<Competence, RangCompetence> competences, Set<Competence> competencesFavorites,
                             Set<String> particularites, Integer age, Integer vaillance, Integer sagesse, PreparationFiche preparation) {
    public DonneesCreation {
        preparation = preparation == null ? PreparationFiche.vide() : preparation;
        require((attributs == null) == (caracteristiquesDerivees == null), "Les attributs et leurs caractéristiques dérivées doivent être déterminés ensemble.");
        require(avantageCulturel == null || !avantageCulturel.isBlank(), "L'avantage culturel ne peut pas être vide.");
        require((vaillance == null) == (sagesse == null), "La Vaillance et la Sagesse doivent être déterminées ensemble.");
        require(attributs == null || vaillance != null, "Les rangs initiaux doivent être renseignés lorsque les attributs sont acquis.");
        require(vaillance == null || (vaillance >= 1 && vaillance <= 6 && sagesse >= 1 && sagesse <= 6), "Rangs de Vaillance et de Sagesse invalides.");
        require(age == null || age > 0, "L'âge doit être positif.");
        require(langues != null && langues.stream().allMatch(DonneesCreation::texteRenseigne), "Les langues doivent être renseignées.");
        require(competences != null && competences.keySet().stream().allMatch(Objects::nonNull)
                && competences.values().stream().allMatch(Objects::nonNull), "Les rangs de compétences doivent être renseignés.");
        require(competencesFavorites != null && competencesFavorites.stream().allMatch(c -> c != null && !c.isEstCompetenceCombat()), "Les compétences favorites doivent être des compétences communes.");
        require(particularites != null && particularites.stream().allMatch(DonneesCreation::texteRenseigne), "Les particularités doivent être renseignées.");
        langues = Collections.unmodifiableSet(new TreeSet<>(langues));
        competences = Map.copyOf(competences);
        competencesFavorites = Collections.unmodifiableSet(new TreeSet<>(competencesFavorites));
        particularites = Collections.unmodifiableSet(new TreeSet<>(particularites));
    }

    public static DonneesCreation vide() {
        return new DonneesCreation(null, null, Set.of(), null, null, Map.of(), Set.of(), Set.of(), null, null, null, PreparationFiche.vide());
    }

    public static DonneesCreation depuis(CultureCreation culture) {
        var regles = culture.reglesCulturelles();
        return new DonneesCreation(regles.avantageCulturel(), regles.niveauDeVie(), regles.langues(),
                null, null, regles.competencesInitiales(), Set.of(), Set.of(), null, 1, 1, PreparationFiche.vide());
    }

    public SeuilsReussite seuilsReussite() {
        return attributs == null ? null : SeuilsReussite.depuis(attributs);
    }

    public DonneesCreation avecAttributs(Attributs valeurs, CaracteristiquesDerivees derivees) {
        return new DonneesCreation(avantageCulturel, niveauDeVie, langues, valeurs, derivees,
                competences, competencesFavorites, particularites, age, vaillance, sagesse, preparation);
    }

    public DonneesCreation avecCompetences(Map<Competence, RangCompetence> rangs, Set<Competence> favorites) {
        return new DonneesCreation(avantageCulturel, niveauDeVie, langues, attributs, caracteristiquesDerivees,
                rangs, favorites, particularites, age, vaillance, sagesse, preparation);
    }

    public DonneesCreation avecParticularites(Set<String> valeurs) {
        return new DonneesCreation(avantageCulturel, niveauDeVie, langues, attributs, caracteristiquesDerivees,
                competences, competencesFavorites, valeurs, age, vaillance, sagesse, preparation);
    }

    public DonneesCreation avecAge(Integer valeur) {
        return new DonneesCreation(avantageCulturel, niveauDeVie, langues, attributs, caracteristiquesDerivees,
                competences, competencesFavorites, particularites, valeur, vaillance, sagesse, preparation);
    }

    public DonneesCreation avecPreparation(PreparationFiche valeur) {
        if (preparation.equals(valeur)) return this;
        return new DonneesCreation(avantageCulturel, niveauDeVie, langues, attributs, caracteristiquesDerivees,
                competences, competencesFavorites, particularites, age, vaillance, sagesse, valeur);
    }

    private static boolean texteRenseigne(String texte) { return texte != null && !texte.isBlank(); }
}
