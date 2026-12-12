package fr.gestionpersonnage.domain.dnd52.creation;

import fr.gestionpersonnage.domain.creation.ChoixPersonnage;
import fr.gestionpersonnage.domain.dnd52.ClassePersonnageDD52;

/** Décision transmise au parcours de création ; les règles sont vérifiées lors de son application. */
public record ChoixClasse(ClassePersonnageDD52 classe) implements ChoixPersonnage { }
