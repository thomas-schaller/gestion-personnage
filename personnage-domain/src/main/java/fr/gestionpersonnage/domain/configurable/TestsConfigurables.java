package fr.gestionpersonnage.domain.configurable;

import fr.gestionpersonnage.domain.ViolationRegles;
import fr.gestionpersonnage.domain.test.DefinitionTest;
import fr.gestionpersonnage.domain.test.TestPrepare;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Catalogue et préparation à partir de la fiche et de sa publication immuable. */
public final class TestsConfigurables {
    private static final String CARACTERISTIQUE = "caracteristique:";
    private static final String COMPETENCE = "competence:";

    private TestsConfigurables() { }

    public static List<DefinitionTest> disponibles(FichePersonnageConfigurable fiche) {
        var publication = fiche.publication();
        var tests = new ArrayList<DefinitionTest>();
        for (var champ : publication.configuration().caracteristiques()) {
            var regle = (RegleConfigurable.ContreDifficulte) publication.regles().get(champ.regleTest()).mecanique();
            tests.add(new DefinitionTest(CARACTERISTIQUE + champ.identifiant(), champ.libelle(), "Caractéristiques",
                    List.of(DefinitionTest.Option.entier("difficulte", "Difficulté", regle.difficulteParDefaut(),
                            Integer.MIN_VALUE, Integer.MAX_VALUE))));
        }
        for (var champ : publication.configuration().competences()) {
            tests.add(new DefinitionTest(COMPETENCE + champ.identifiant(), champ.libelle(), "Compétences", List.of()));
        }
        return List.copyOf(tests);
    }

    public static TestPrepare preparer(FichePersonnageConfigurable fiche, String id, Map<String, String> options) {
        var definition = disponibles(fiche).stream().filter(t -> t.id().equals(id)).findFirst()
                .orElseThrow(() -> new ViolationRegles("Test configurable indisponible."));
        var valeurs = definition.valider(options);
        var publication = fiche.publication();
        boolean attribut = id.startsWith(CARACTERISTIQUE);
        String champId = id.substring((attribut ? CARACTERISTIQUE : COMPETENCE).length());
        var champs = attribut ? publication.configuration().caracteristiques() : publication.configuration().competences();
        var champ = champs.stream().filter(c -> c.identifiant().equals(champId)).findFirst().orElseThrow();
        var mecanique = publication.regles().get(champ.regleTest()).mecanique();
        if (attribut) {
            require(mecanique instanceof RegleConfigurable.ContreDifficulte, "Règle de caractéristique incompatible.");
            return ((RegleConfigurable.ContreDifficulte) mecanique)
                    .preparer(fiche.caracteristiques().get(champId), Integer.valueOf(valeurs.get("difficulte")));
        }
        require(mecanique instanceof RegleConfigurable.SousSeuil, "Règle de compétence incompatible.");
        return ((RegleConfigurable.SousSeuil) mecanique).preparer(fiche.competences().get(champId));
    }
}
