package fr.gestionpersonnage.adapter.in.rest.creation;

import fr.gestionpersonnage.adapter.in.rest.anneauuniquev2.creation.OrigineAnneauUniqueDto;
import fr.gestionpersonnage.adapter.in.rest.anneauuniquev2.creation.ReponseAnneauUnique;
import fr.gestionpersonnage.adapter.in.rest.anneauuniquev2.creation.ValeursAnneauUniqueDto;
import fr.gestionpersonnage.adapter.in.rest.dd52.creation.CaracteristiquesDonjonsEtDragonsDto;
import fr.gestionpersonnage.adapter.in.rest.dd52.creation.OrigineDonjonsEtDragonsDto;
import fr.gestionpersonnage.adapter.in.rest.dd52.creation.ReponseDonjonsEtDragons;
import fr.gestionpersonnage.adapter.in.rest.dd52.creation.ValeursDonjonsEtDragonsDto;
import fr.gestionpersonnage.application.creation.GuideCreation;
import fr.gestionpersonnage.domain.creation.CreationPersonnage;
import fr.gestionpersonnage.domain.creation.StatutCreationPersonnage;
import fr.gestionpersonnage.domain.dnd52.creation.CreationPersonnageDD52;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import fr.gestionpersonnage.adapter.in.rest.creation.decouverte.*;
import java.util.UUID;

public record ReponseCreationPersonnage(UUID id, String name, String system, long version,
                                 StatutCreationPersonnage status, String nextStep,
                                 Instant createdAt, Instant updatedAt, String scope,
                                 List<String> limitations, ReponseDonjonsEtDragons dnd, ReponseAnneauUnique oneRing, Object data, Map<String,LienApi> links, Map<String,ActionApi> actions, List<String> nextActionIds) {
    public static ReponseCreationPersonnage from(CreationPersonnage sheet, GuideCreation guide) {
        ReponseDonjonsEtDragons dnd = null;
        ReponseAnneauUnique oneRing = null;
        switch (sheet) {
            case CreationPersonnageDD52 creation -> dnd = new ReponseDonjonsEtDragons(creation.niveau(), creation.experience(),
                    OrigineDonjonsEtDragonsDto.from(creation.details().origin()),
                    CaracteristiquesDonjonsEtDragonsDto.from(creation.details().abilities()), ValeursDonjonsEtDragonsDto.from(creation.calculerValeurs()), creation.donnees(), fr.gestionpersonnage.domain.dnd52.creation.FinalisationDD52.manquants(creation.donnees()));
            case fr.gestionpersonnage.domain.anneauunique2.creation.CreationPersonnageAnneauUnique2 creation -> oneRing = new ReponseAnneauUnique(OrigineAnneauUniqueDto.from(creation.details().origin()),
                    creation.details().attributeSet(), ValeursAnneauUniqueDto.from(creation.calculerValeurs()), creation.donnees());
            default -> throw new IllegalArgumentException("Type de création non pris en charge : " + sheet.getClass().getName());
        }
        return new ReponseCreationPersonnage(sheet.id(), sheet.name(), sheet.system().identifiant(), sheet.version(), sheet.status(),
                sheet.nextStep() == null ? null : sheet.nextStep().identifiant(), sheet.createdAt(), sheet.updatedAt(), guide.scope(), guide.limitations(), dnd, oneRing, dnd!=null ? dnd : oneRing,Map.of(),Map.of(),List.of());
    }
}
