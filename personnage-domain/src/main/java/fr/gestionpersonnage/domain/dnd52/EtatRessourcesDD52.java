package fr.gestionpersonnage.domain.dnd52;

import java.util.*;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** État mutable des réserves. Les actions de combat et leurs cibles restent du ressort de l'appelant. */
public final class EtatRessourcesDD52 {
    private final Map<String,ReserveDD52> definitions;
    private final Map<String,Integer> disponibles = new TreeMap<>();
    public EtatRessourcesDD52(Map<String,ReserveDD52> definitions) {
        this.definitions = Map.copyOf(definitions); definitions.forEach((id, reserve) -> disponibles.put(id, reserve.maximum()));
    }
    public Map<String,Integer> disponibles() { return Map.copyOf(disponibles); }
    public void depenser(String id, int nombre) {
        require(nombre > 0 && disponibles.containsKey(id) && disponibles.get(id) >= nombre, "Réserve absente ou insuffisante : " + id);
        disponibles.put(id, disponibles.get(id) - nombre);
    }
    public void recuperer(String id, int nombre) {
        require(nombre > 0 && definitions.containsKey(id), "Récupération invalide.");
        disponibles.put(id, Math.min(definitions.get(id).maximum(), disponibles.get(id) + nombre));
    }
    public void reposCourt() { definitions.forEach((id,r) -> disponibles.put(id, Math.min(r.maximum(), disponibles.get(id) + r.recuperationReposCourt()))); }
    public void reposLong() { definitions.forEach((id,r) -> disponibles.put(id,r.maximum())); }
}
