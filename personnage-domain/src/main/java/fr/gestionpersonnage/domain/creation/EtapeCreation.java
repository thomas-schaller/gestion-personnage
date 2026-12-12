package fr.gestionpersonnage.domain.creation;

import java.util.List;

/** Description d'une étape propre à un jeu ; les identifiants sont locaux à son système. */
public interface EtapeCreation {
    boolean priseEnCharge();
    String identifiant();
    String libelle();
    List<? extends EtapeCreation> sousEtapes();
}
