package fr.gestionpersonnage.application.creation;

import fr.gestionpersonnage.domain.Systeme;
import fr.gestionpersonnage.domain.anneauunique2.creation.Options;
import fr.gestionpersonnage.domain.creation.EtapeCreation;
import fr.gestionpersonnage.domain.dnd52.creation.OptionsDD52;

import java.util.List;

/** Le périmètre est retourné avec chaque création pour éviter une validation implicite du jeu complet. */
public record GuideCreation(Systeme system, String rulesEdition, String scope,
                            List<? extends EtapeCreation> steps, List<String> limitations,
                            OptionsDD52 dnd, Options oneRing, Object options) {
    public GuideCreation(Systeme system,String rulesEdition,String scope,List<? extends EtapeCreation> steps,
            List<String> limitations,OptionsDD52 dnd,Options oneRing) {
        this(system,rulesEdition,scope,steps,limitations,dnd,oneRing,dnd!=null ? dnd : oneRing);
    }
    public GuideCreation {
        steps = List.copyOf(steps);
        limitations = List.copyOf(limitations);
    }
}
