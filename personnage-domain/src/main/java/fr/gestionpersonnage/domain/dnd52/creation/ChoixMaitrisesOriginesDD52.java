package fr.gestionpersonnage.domain.dnd52.creation;
import fr.gestionpersonnage.domain.creation.ChoixPersonnage;
import java.util.Set;
public record ChoixMaitrisesOriginesDD52(Set<String> competences, PreparationFicheDD52 preparation) implements ChoixPersonnage { }
