package fr.gestionpersonnage.adapter.out.persistence.dd52.creation;

import fr.gestionpersonnage.domain.dnd52.creation.CaracteristiquesDD52;
import fr.gestionpersonnage.domain.dnd52.creation.DonneesCreationDD52;

public record ChoixDD52Persiste(OrigineDD52Persiste origin, CaracteristiquesDD52 abilities, DonneesCreationDD52 donnees) { }
