package fr.gestionpersonnage.adapter.in.rest.dd52.creation;

import fr.gestionpersonnage.domain.dnd52.creation.DonneesCreationDD52;

public record ReponseDonjonsEtDragons(int level, int experience, OrigineDonjonsEtDragonsDto origin,
                                     CaracteristiquesDonjonsEtDragonsDto abilities, ValeursDonjonsEtDragonsDto calculated, DonneesCreationDD52 donnees, java.util.List<String> elementsManquants) {
    @com.fasterxml.jackson.annotation.JsonProperty("achats")
    public fr.gestionpersonnage.domain.dnd52.creation.BilanAchatsDD52 getAchats() {
        return fr.gestionpersonnage.domain.dnd52.creation.ReglesAchatsDD52.calculer(donnees);
    }
}
