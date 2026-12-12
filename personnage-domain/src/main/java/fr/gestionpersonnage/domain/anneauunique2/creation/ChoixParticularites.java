package fr.gestionpersonnage.domain.anneauunique2.creation;

import fr.gestionpersonnage.domain.creation.ChoixPersonnage;
import java.util.Set;

public record ChoixParticularites(Set<String> particularites) implements ChoixPersonnage { }
