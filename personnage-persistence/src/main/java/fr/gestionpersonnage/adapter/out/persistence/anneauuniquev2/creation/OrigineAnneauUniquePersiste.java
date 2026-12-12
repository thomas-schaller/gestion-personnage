package fr.gestionpersonnage.adapter.out.persistence.anneauuniquev2.creation;

import fr.gestionpersonnage.domain.anneauunique2.Vocation;

/** L'identifiant de culture reste une chaîne dans les sauvegardes. */
public record OrigineAnneauUniquePersiste(String culture, Vocation calling) { }
