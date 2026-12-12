package fr.gestionpersonnage.domain.dnd52.creation;

import fr.gestionpersonnage.domain.dnd52.CaracteristiqueDD52;
import fr.gestionpersonnage.domain.dnd52.ClassePersonnageDD52;
import fr.gestionpersonnage.domain.dnd52.EspeceDD52;
import fr.gestionpersonnage.domain.dnd52.HistoriqueDD52;

import java.util.List;
import java.util.Map;
import java.util.Set;

public record OptionsDD52(List<String> classes, List<String> species,
                      Map<String, Set<CaracteristiqueDD52>> backgroundBonuses, List<Integer> standardArray, List<ClassePersonnageDD52> classDefinitions,
                      List<EspeceDD52> speciesDefinitions, List<HistoriqueDD52> backgroundDefinitions, OptionsFinalisationDD52 finalisation,
                      Map<CaracteristiqueDD52, String> nomsCaracteristiques,
                      List<MethodeCaracteristiquesDD52> methodesCaracteristiques, Map<Integer,Integer> coutsCaracteristiques) { }
