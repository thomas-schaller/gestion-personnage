package fr.gestionpersonnage.adapter.in.rest.creation;

import fr.gestionpersonnage.application.creation.GuideCreation;
import fr.gestionpersonnage.domain.anneauunique2.creation.Options;
import fr.gestionpersonnage.domain.dnd52.creation.OptionsDD52;

import java.util.List;
import java.util.Map;
import fr.gestionpersonnage.adapter.in.rest.creation.decouverte.*;

public record ReponseGuide(String system, String name, String rulesEdition, String scope, List<ReponseEtape> steps,
                             List<String> limitations, OptionsDD52 dnd, Options oneRing, Object options, Map<String,LienApi> links, Map<String,ActionApi> actions, int workflowVersion, List<PresentationParcoursAnneauUnique.Information> summary) {
    public static ReponseGuide from(GuideCreation guide) {
        return new ReponseGuide(guide.system().identifiant(), guide.system().nom(), guide.rulesEdition(), guide.scope(),
                guide.steps().stream().map(ReponseEtape::from).toList(),
                guide.limitations(), guide.dnd(), guide.oneRing(),guide.options(),Map.of(),Map.of(),2,List.of());
    }
}
