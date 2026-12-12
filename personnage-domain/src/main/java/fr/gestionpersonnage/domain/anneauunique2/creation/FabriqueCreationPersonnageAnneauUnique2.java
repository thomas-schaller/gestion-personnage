package fr.gestionpersonnage.domain.anneauunique2.creation;

import java.time.Instant;
import java.util.UUID;

import fr.gestionpersonnage.domain.Systeme;
import fr.gestionpersonnage.domain.anneauunique2.FabriqueSysteme;
import fr.gestionpersonnage.domain.creation.FabriqueCreationPersonnage;
import fr.gestionpersonnage.domain.creation.MetadonneesCreationPersonnage;

public final class FabriqueCreationPersonnageAnneauUnique2 implements FabriqueCreationPersonnage {
    @Override public Systeme systeme() { return FabriqueSysteme.INSTANCE.getSysteme(); }

    @Override public CreationPersonnageAnneauUnique2 creer(UUID identifiant, String nom, Instant instant) {
        return new CreationPersonnageAnneauUnique2(MetadonneesCreationPersonnage.brouillon(identifiant, nom, instant),
                new Choix(null, null));
    }
}
