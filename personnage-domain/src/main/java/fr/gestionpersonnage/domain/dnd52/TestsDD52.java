package fr.gestionpersonnage.domain.dnd52;

import fr.gestionpersonnage.domain.test.DefinitionTest;
import fr.gestionpersonnage.domain.test.TestPrepare;
import java.util.*;
import static fr.gestionpersonnage.domain.ViolationRegles.require;
import static fr.gestionpersonnage.domain.test.DefinitionTest.Option.*;
import static fr.gestionpersonnage.domain.test.DefinitionTest.Choix;

public final class TestsDD52 {
    private TestsDD52() {}
    public static List<DefinitionTest> disponibles(FichePersonnageDD52 fiche) {
        var tests = new ArrayList<DefinitionTest>();
        fiche.modificateurs().keySet().stream().sorted().forEach(c -> tests.add(definition("caracteristique:" + c.name(), c.nom(), "Caractéristiques")));
        fiche.bonusCompetences().keySet().stream().sorted().forEach(c -> tests.add(definition("competence:" + c, c.replace('_', ' '), "Compétences")));
        fiche.jetsSauvegarde().keySet().stream().sorted().forEach(c -> tests.add(definition("sauvegarde:" + c.name(), c.nom(), "Jets de sauvegarde")));
        return List.copyOf(tests);
    }
    static DefinitionTest definition(String id, String libelle, String categorie) {
        return new DefinitionTest(id, libelle, categorie, List.of(
                selection("mode", "Mode", "normal", new Choix("normal", "Normal"),
                        new Choix("avantage", "Avantage"), new Choix("desavantage", "Désavantage")),
                entier("difficulte", "Degré de difficulté (DD)", 15, 0, 1000).avecChoix(
                        new Choix("5", "5 — Très facile"), new Choix("10", "10 — Facile"),
                        new Choix("15", "15 — Moyenne"), new Choix("20", "20 — Difficile"),
                        new Choix("25", "25 — Très difficile"), new Choix("30", "30 — Presque impossible")),
                entier("modificateur", "Bonus ou malus supplémentaire", 0, -1000, 1000).avanceeOption()));
    }
    public static TestPrepare preparer(FichePersonnageDD52 fiche, String id, Map<String,String> options) {
        var definition = disponibles(fiche).stream().filter(t -> t.id().equals(id)).findFirst();
        require(definition.isPresent(), "Test D&D indisponible.");
        var morceaux = id.split(":", 2);
        int bonus = switch (morceaux[0]) {
            case "caracteristique" -> fiche.modificateurs().get(CaracteristiqueDD52.valueOf(morceaux[1]));
            case "sauvegarde" -> fiche.jetsSauvegarde().get(CaracteristiqueDD52.valueOf(morceaux[1]));
            default -> fiche.bonusCompetences().get(morceaux[1]);
        };
        return preparer(bonus, definition.orElseThrow(), options);
    }
    static TestPrepare preparer(int bonus, DefinitionTest definition, Map<String,String> options) {
        var valeurs = definition.valider(options);
        String mode = valeurs.get("mode");
        int modificateur = Integer.parseInt(valeurs.get("modificateur"));
        Integer difficulte = "none".equals(valeurs.get("difficulte")) ? null : Integer.valueOf(valeurs.get("difficulte"));
        return new TestPrepare(List.of(new TestPrepare.Groupe(20, "normal".equals(mode) ? 1 : 2)), des -> {
            var jets = des.getFirst();
            int retenu = "desavantage".equals(mode) ? Collections.min(jets) : Collections.max(jets);
            int total = retenu + bonus + modificateur;
            Boolean reussite = difficulte == null ? null : total >= difficulte;
            var details = new LinkedHashMap<String,String>(valeurs);
            details.put("des", jets.toString());
            details.put("retenu", Integer.toString(retenu));
            details.put("bonusFiche", Integer.toString(bonus));
            String description = "d20 " + jets + ", retenu " + retenu + " + bonus " + bonus + " + modificateur " + modificateur + " = " + total
                    + (difficulte == null ? "" : " / DD " + difficulte + (reussite ? " : Réussite" : " : Échec"));
            return new TestPrepare.Resultat(total, reussite, description, details);
        });
    }
}
