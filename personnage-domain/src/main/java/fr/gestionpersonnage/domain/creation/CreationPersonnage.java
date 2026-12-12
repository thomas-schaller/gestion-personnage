package fr.gestionpersonnage.domain.creation;

import java.time.Instant;
import java.util.UUID;

import fr.gestionpersonnage.domain.FichePersonnage;
import fr.gestionpersonnage.domain.Systeme;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Parcours de création sauvegardable ; la validation du noyau ne termine pas la création. */
public interface CreationPersonnage {

    boolean estTerminee();
    // API publique conservée pour les clients et les extensions du domaine.
    @SuppressWarnings("unused")
    FichePersonnage finaliser();
    // API publique conservée pour les clients et les extensions du domaine.
    @SuppressWarnings("unused")
    void complete(EtapeCreation etape, ChoixPersonnage choix);

    /** Applique une décision à cette instance, avec un instant fourni par l'application. */
    // API publique conservée pour les clients et les extensions du domaine.
    @SuppressWarnings("unused")
    void appliquerChoix(ChoixPersonnage choix, Instant instant);

    MetadonneesCreationPersonnage metadonnees();
    Systeme system();
    boolean noyauComplet();
    EtapeCreation nextStep();
    void modifierMetadonnees(MetadonneesCreationPersonnage metadonnees);

    default UUID id() { return metadonnees().id(); }
    default String name() { return metadonnees().name(); }
    default long version() { return metadonnees().version(); }
    default StatutCreationPersonnage status() { return metadonnees().status(); }
    default Instant createdAt() { return metadonnees().createdAt(); }
    default Instant updatedAt() { return metadonnees().updatedAt(); }

    default CreationPersonnage rename(String name, Instant now) {
        modifierMetadonnees(metadonnees().renommer(name, now));
        return this;
    }

    default CreationPersonnage validateCore(Instant now) {
        require(noyauComplet(), "Compléter l'origine et les caractéristiques avant validation.");
        modifierMetadonnees(metadonnees().valider(now));
        return this;
    }
}
