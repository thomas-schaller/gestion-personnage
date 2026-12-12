package fr.gestionpersonnage.domain.creation;

import fr.gestionpersonnage.domain.Systeme;

import java.time.Instant;
import java.util.UUID;

/** Factory Method : chaque implémentation démarre le parcours de création de son jeu. */
public interface FabriqueCreationPersonnage {
    Systeme systeme();
    CreationPersonnage creer(UUID identifiant, String nom, Instant instant);
}
