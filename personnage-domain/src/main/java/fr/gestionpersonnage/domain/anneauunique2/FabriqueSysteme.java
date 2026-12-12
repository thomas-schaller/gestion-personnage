package fr.gestionpersonnage.domain.anneauunique2;

import fr.gestionpersonnage.domain.Systeme;

/** Fabrique singleton de la famille de ce jeu ; chaque parcours créé est indépendant. */
public enum FabriqueSysteme implements fr.gestionpersonnage.domain.FabriqueFamilleSysteme {
    INSTANCE;

    public static final String IDENTIFIANT = "THE_ONE_RING_2E";
    public static final String NOM = "L'Anneau Unique — deuxième édition";

    private final Systeme systeme = new Systeme(IDENTIFIANT, NOM);

    @Override
    public Systeme getSysteme() {
        return systeme;
    }

    @Override public fr.gestionpersonnage.domain.anneauunique2.creation.CreationPersonnageAnneauUnique2 commencerCreation() {
        return new fr.gestionpersonnage.domain.anneauunique2.creation.FabriqueCreationPersonnageAnneauUnique2()
                .creer(java.util.UUID.randomUUID(), null,
                        java.time.Instant.now().truncatedTo(java.time.temporal.ChronoUnit.MICROS));
    }
}
