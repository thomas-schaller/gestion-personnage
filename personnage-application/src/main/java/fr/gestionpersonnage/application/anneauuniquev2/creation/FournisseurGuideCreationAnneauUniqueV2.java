package fr.gestionpersonnage.application.anneauuniquev2.creation;

import fr.gestionpersonnage.application.creation.FournisseurGuideCreation;
import fr.gestionpersonnage.application.creation.GuideCreation;
import fr.gestionpersonnage.domain.anneauunique2.FabriqueSysteme;
import fr.gestionpersonnage.domain.anneauunique2.creation.CatalogueCulturesCreation;
import fr.gestionpersonnage.domain.anneauunique2.creation.EtapeCreation;
import fr.gestionpersonnage.domain.anneauunique2.creation.ReglesCreation;

import java.util.List;

public final class FournisseurGuideCreationAnneauUniqueV2 implements FournisseurGuideCreation {
    private final CatalogueCulturesCreation cultures;

    public FournisseurGuideCreationAnneauUniqueV2() {
        this(CatalogueCulturesCreation.livreDeBase());
    }

    public FournisseurGuideCreationAnneauUniqueV2(CatalogueCulturesCreation cultures) {
        this.cultures = cultures;
    }

    @Override public GuideCreation fournir() {
        var system = FabriqueSysteme.INSTANCE.getSysteme();
        return new GuideCreation(system, "Deuxième édition / livre de base", "CHARACTER_CREATION_V1",
                    EtapeCreation.parcours(),
                    List.of("Les attributs utilisent les profils culturels proposés ; le choix aléatoire du profil relève du front.",
                            "Les six avantages culturels, les aptitudes de vocation, les dix points d’expérience et les six vertus et récompenses communes sont pris en charge.",
                            "Le serveur résout les valeurs du catalogue de guerre et contrôle le niveau de vie, les compétences et les restrictions culturelles.",
                            "Les montures de départ sont déterminées par le niveau de vie ; les langues supplémentaires sont des choix narratifs facultatifs.",
                            "Les règles de jets et de phases sont exposées sur la fiche ; aucun moteur de dés ou gestionnaire de phases n’est fourni.",
                            "La validation du noyau reste distincte de la finalisation et de l’enregistrement de la fiche."),
                    null, ReglesCreation.options(cultures));
    }
}
