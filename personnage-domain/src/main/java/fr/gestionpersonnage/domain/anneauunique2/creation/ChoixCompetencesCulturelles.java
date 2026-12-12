package fr.gestionpersonnage.domain.anneauunique2.creation;

import fr.gestionpersonnage.domain.creation.ChoixPersonnage;
import fr.gestionpersonnage.domain.anneauunique2.Competence;

public record ChoixCompetencesCulturelles(Competence favorite, Competence combatPrincipal, Competence combatSecondaire) implements ChoixPersonnage { }
