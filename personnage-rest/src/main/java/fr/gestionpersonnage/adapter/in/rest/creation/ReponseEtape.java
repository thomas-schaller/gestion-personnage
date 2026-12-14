package fr.gestionpersonnage.adapter.in.rest.creation;

import fr.gestionpersonnage.domain.creation.EtapeCreation;

import java.util.List;
import java.util.Collection;
import fr.gestionpersonnage.adapter.in.rest.creation.decouverte.ActionApi;

public record ReponseEtape(String id, String label, boolean implemented, List<ReponseEtape> substeps, List<String> actionIds, List<String> fields, String description) {
    static ReponseEtape from(EtapeCreation etape) { return from(etape,List.of()); }
    public static ReponseEtape from(EtapeCreation etape,Collection<ActionApi> actions) {
        return new ReponseEtape(etape.identifiant(), etape.libelle(), etape.priseEnCharge(),
                etape.sousEtapes().stream().map(e->from(e,actions)).toList(),actions.stream().filter(a->a.stepIds().contains(etape.identifiant())).map(ActionApi::id).toList(),etape instanceof fr.gestionpersonnage.domain.dnd52.creation.EtapeCreationDD52 ? fr.gestionpersonnage.adapter.in.rest.creation.decouverte.PresentationParcoursDD52.champs(etape.identifiant()) : List.of(),etape instanceof fr.gestionpersonnage.domain.anneauunique2.creation.EtapeCreation ? fr.gestionpersonnage.adapter.in.rest.creation.decouverte.PresentationParcoursAnneauUnique.consigne(etape.identifiant()) : "");
    }
}
