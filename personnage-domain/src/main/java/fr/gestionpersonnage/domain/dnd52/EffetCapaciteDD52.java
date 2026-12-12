package fr.gestionpersonnage.domain.dnd52;

/** Effet conditionnel consultable par une API ; les conditions ne sont pas des bonus permanents. */
public record EffetCapaciteDD52(String identifiant, String action, String conditions,
        String effet, String duree, String ressource, String nom) {
    public EffetCapaciteDD52(String identifiant, String action, String conditions, String effet, String duree, String ressource) {
        this(identifiant,action,conditions,effet,duree,ressource,null);
    }
    public EffetCapaciteDD52 {
        nom = nom == null ? TraductionsReglesDD52.nomCapacite(identifiant) : nom;
    }
}
