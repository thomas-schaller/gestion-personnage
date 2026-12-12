package fr.gestionpersonnage.adapter.out.persistence.anneauuniquev2.creation;

import fr.gestionpersonnage.domain.anneauunique2.creation.DonneesCreation;

public record ChoixAnneauUniquePersiste(OrigineAnneauUniquePersiste origin, Integer attributeSet, DonneesCreation donnees) { }
