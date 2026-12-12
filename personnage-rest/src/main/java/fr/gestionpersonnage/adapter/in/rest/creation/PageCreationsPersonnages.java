package fr.gestionpersonnage.adapter.in.rest.creation;

import java.util.List;

public record PageCreationsPersonnages(List<ReponseCreationPersonnage> items, int offset, int limit) { }
