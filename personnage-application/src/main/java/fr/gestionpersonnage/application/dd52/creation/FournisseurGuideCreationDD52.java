package fr.gestionpersonnage.application.dd52.creation;

import fr.gestionpersonnage.application.creation.FournisseurGuideCreation;
import fr.gestionpersonnage.application.creation.GuideCreation;
import fr.gestionpersonnage.domain.dnd52.FabriqueSystemeDD52e;
import fr.gestionpersonnage.domain.dnd52.creation.DonjonsEtDragons;
import fr.gestionpersonnage.domain.dnd52.creation.EtapeCreationDD52;

import java.util.List;

public final class FournisseurGuideCreationDD52 implements FournisseurGuideCreation {
    private final fr.gestionpersonnage.domain.dnd52.creation.CatalogueCreationDD52 catalogue;
    public FournisseurGuideCreationDD52() { this(fr.gestionpersonnage.domain.dnd52.creation.CatalogueCreationDD52.manuelJoueur()); }
    public FournisseurGuideCreationDD52(fr.gestionpersonnage.domain.dnd52.creation.CatalogueCreationDD52 catalogue) { this.catalogue = catalogue; }
    @Override public GuideCreation fournir() {
        var system = FabriqueSystemeDD52e.INSTANCE.getSysteme();
        return new GuideCreation(system, "2024 / SRD 5.2.1", "LEVEL_ONE_V1",
                    EtapeCreationDD52.parcours(),
                    List.of("Niveau 1, 0 expérience ; tableau standard, achat de points ou tirage aux dés ; douze classes, neuf espèces et seize historiques (quatre du SRD 5.2.1 et douze du Manuel du Joueur 2024) par défaut.",
                            "La préparation valide les dons d'origine, outils, expertise, bottes, ordres, styles, invocations, héritages d'espèce et sorts de niveau 1.",
                            "Les 24 choix d'ascendance ou de lignée sont proposés par les configurations ; les pouvoirs des niveaux supérieurs ne sont pas accordés au niveau 1.",
                            "L'équipement provient des lots initiaux ou des achats de matériel non magique ; le budget est contrôlé et le solde conservé en cuivre.",
                            "Les effets conditionnels et leurs réserves sont fournis sur la fiche ; les jets, cibles, durées et effets des sorts sont résolus par l'appelant.",
                            "L'API enregistre la fiche initiale ; les modifications de jeu de la fiche mutable ne sont pas encore exposées par une API."),
                    DonjonsEtDragons.options(catalogue), null);
    }
}
