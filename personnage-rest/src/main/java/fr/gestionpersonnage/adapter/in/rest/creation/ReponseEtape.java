package fr.gestionpersonnage.adapter.in.rest.creation;

import fr.gestionpersonnage.domain.creation.EtapeCreation;

import java.util.List;
import java.util.Collection;
import fr.gestionpersonnage.adapter.in.rest.creation.decouverte.ActionApi;

public record ReponseEtape(String id, String label, boolean implemented, List<ReponseEtape> substeps, List<String> actionIds) {
    static ReponseEtape from(EtapeCreation etape) { return from(etape,List.of()); }
    public static ReponseEtape from(EtapeCreation etape,Collection<ActionApi> actions) {
        return new ReponseEtape(etape.identifiant(), etape.libelle(), etape.priseEnCharge(),
                etape.sousEtapes().stream().map(e->from(e,actions)).toList(),actions.stream().filter(a->a.stepIds().contains(etape.identifiant())).map(ActionApi::id).toList());
    }
}
