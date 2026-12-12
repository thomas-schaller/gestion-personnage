package fr.gestionpersonnage.domain.anneauunique2.creation;

import fr.gestionpersonnage.domain.anneauunique2.Attributs;
import fr.gestionpersonnage.domain.anneauunique2.SeuilsReussite;

public record ValeursCalculees(Attributs attributes, SeuilsReussite targetNumbers,
                    int endurance, int hope, int parry, int valour, int wisdom) { }
