package fr.gestionpersonnage.domain.anneauunique2.creation;

import fr.gestionpersonnage.domain.anneauunique2.*;

import java.util.List;
import java.util.Map;

public record Options(Map<String, List<Attributs>> culturalAttributes, List<Vocation> callings, Map<String, ReglesCulturelles> cultureRules, List<Vertu> virtues, List<Recompense> rewards,
                      Map<Vocation, java.util.Set<Competence>> callingFavouredSkills, List<Caracteristique> culturalAttributeChoices,
        java.util.Collection<ArticleEquipement> equipmentCatalog, Map<String,String> mountTypes,
        Map<NiveauDeVie,Integer> mountVigour, Map<String,String> optionalLanguages,
        Map<Vocation,String> nomsVocations, Map<Vertu,String> nomsVertus, Map<Recompense,String> nomsRecompenses,
        Map<Vocation,String> voiesOmbre, Map<Competence,String> nomsCompetences, Map<String,String> nomsQualites,
        Map<NiveauDeVie,String> nomsNiveauxDeVie, Map<String,String> nomsCultures, java.util.Set<String> ennemisChampion, Map<AvantageCulturel,String> nomsAvantagesCulturels, List<Competence> combatSkills, List<String> usefulItems, Map<NiveauDeVie,Integer> usefulItemCounts,
        List<NiveauDeVie> livingStandards, Map<String,List<String>> equipmentByCulture,
        Map<Competence,Map<Integer,Integer>> experienceCosts, int experienceBudget,
        Map<Recompense,java.util.Set<CibleRecompense>> rewardTargets, Map<fr.gestionpersonnage.domain.anneauunique2.RangCompetence,Integer> skillRanks) { }
