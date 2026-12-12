package fr.gestionpersonnage.domain.dnd52.creation;

import fr.gestionpersonnage.domain.Systeme;
import fr.gestionpersonnage.domain.creation.FabriqueCreationPersonnage;
import fr.gestionpersonnage.domain.creation.MetadonneesCreationPersonnage;
import fr.gestionpersonnage.domain.dnd52.FabriqueSystemeDD52e;

import java.time.Instant;
import java.util.UUID;

public final class FabriqueCreationPersonnageDD52 implements FabriqueCreationPersonnage {
    @Override public Systeme systeme() { return FabriqueSystemeDD52e.INSTANCE.getSysteme(); }

    @Override public CreationPersonnageDD52 creer(UUID identifiant, String nom, Instant instant) {
        return new CreationPersonnageDD52(MetadonneesCreationPersonnage.brouillon(identifiant, nom, instant),
                new ChoixDD52(null, null));
    }
}
