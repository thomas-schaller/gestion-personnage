package fr.gestionpersonnage.domain.anneauunique2.creation;
import java.util.Set;
import fr.gestionpersonnage.domain.creation.ChoixPersonnage;
import static fr.gestionpersonnage.domain.ViolationRegles.require;
/** Remplacement des langues supplémentaires, sans retirer les langues culturelles. */
public record ChoixLangues(Set<String> langues) implements ChoixPersonnage {
    public ChoixLangues { require(langues!=null && langues.stream().allMatch(id->id!=null && !id.isBlank()),"Langues supplémentaires invalides."); langues=Set.copyOf(langues); }
}
