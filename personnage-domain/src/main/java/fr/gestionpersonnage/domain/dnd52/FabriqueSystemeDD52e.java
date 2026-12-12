package fr.gestionpersonnage.domain.dnd52;

import fr.gestionpersonnage.domain.FabriqueFamilleSysteme;
import fr.gestionpersonnage.domain.Systeme;
import fr.gestionpersonnage.domain.dnd52.creation.CreationPersonnageDD52;
import fr.gestionpersonnage.domain.dnd52.creation.FabriqueCreationPersonnageDD52;

/** Fabrique singleton de la famille de ce jeu ; chaque parcours créé est indépendant. */
public enum FabriqueSystemeDD52e implements FabriqueFamilleSysteme {
    INSTANCE;

    public static final String IDENTIFIANT = "DND_2024";
    public static final String NOM = "Donjons & Dragons 2024 — SRD 5.2";

    private final Systeme systeme = new Systeme(IDENTIFIANT, NOM);

    @Override
    public Systeme getSysteme() {
        return systeme;
    }

    @Override public CreationPersonnageDD52 commencerCreation() {
        return new FabriqueCreationPersonnageDD52()
                .creer(java.util.UUID.randomUUID(), null,
                        java.time.Instant.now().truncatedTo(java.time.temporal.ChronoUnit.MICROS));
    }
}
