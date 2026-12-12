package fr.gestionpersonnage.adapter.in.rest.creation.decouverte;
import fr.gestionpersonnage.domain.Systeme;
import java.util.List;
/** Chaque adaptateur de système déclare ses actions et sa lecture de fiche. */
public interface FournisseurActionsCreation {
    Systeme systeme();
    List<DefinitionAction> actions();
    DefinitionAction lectureFiche();
}
