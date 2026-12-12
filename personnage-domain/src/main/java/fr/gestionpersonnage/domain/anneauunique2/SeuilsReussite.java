package fr.gestionpersonnage.domain.anneauunique2;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

    
/** Les seuils de réussite sont distincts des attributs limités à 10. */
public record SeuilsReussite(int corps, int coeur, int esprit) {
    public static final int VALEUR_SEUILS_MAX = 20;
    public SeuilsReussite {
        require(corps >= 0 && coeur >= 0 && esprit >= 0, "Les seuils de réussite doivent être positifs ou nuls.");
        require(corps <= VALEUR_SEUILS_MAX && coeur <= VALEUR_SEUILS_MAX && esprit <= VALEUR_SEUILS_MAX, "Les seuils de réussite ne peuvent pas dépasser " + VALEUR_SEUILS_MAX + ".");
    }

    public static SeuilsReussite depuis(Attributs attributs) {
        require(attributs != null, "Les attributs sont obligatoires pour calculer les seuils de réussite.");
        return new SeuilsReussite(VALEUR_SEUILS_MAX - attributs.corps(),
                VALEUR_SEUILS_MAX - attributs.coeur(), VALEUR_SEUILS_MAX - attributs.esprit());
    }
}
