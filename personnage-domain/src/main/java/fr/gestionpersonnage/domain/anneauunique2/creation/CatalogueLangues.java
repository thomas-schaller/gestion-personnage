package fr.gestionpersonnage.domain.anneauunique2.creation;
import java.util.*;
import static fr.gestionpersonnage.domain.ViolationRegles.require;
/** Choix narratifs facultatifs ; aucun quota ou coût mécanique n'est inventé. */
public final class CatalogueLangues {
    private CatalogueLangues() { }
    public static final Map<String,String> LANGUES=Map.ofEntries(
        Map.entry("LANGUE_COMMUNE","Langue commune"),Map.entry("DALIEN","Dalien"),Map.entry("KHUZDUL","Khuzdul"),
        Map.entry("SINDARIN","Sindarin"),Map.entry("QUENYA","Quenya"),Map.entry("ADUNAIQUE","Adûnaïque"),
        Map.entry("ROHIRIQUE","Rohirique"),Map.entry("DUNLEEN","Dunléen"),Map.entry("LANGUE_ORQUE","Langue orque"),Map.entry("NOIR_PARLER","Noir Parler"));
    public static Set<String> noms(Set<String> ids) {
        var noms=new TreeSet<String>();
        for(var id:ids) { require(LANGUES.containsKey(id),"Langue inconnue : "+id); noms.add(LANGUES.get(id)); }
        return Collections.unmodifiableSet(noms);
    }
}
