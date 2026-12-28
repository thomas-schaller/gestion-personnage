package fr.gestionpersonnage.domain.anneauunique2;

import fr.gestionpersonnage.domain.test.DefinitionTest;
import fr.gestionpersonnage.domain.test.TestPrepare;
import java.util.*;
import static fr.gestionpersonnage.domain.ViolationRegles.require;
import static fr.gestionpersonnage.domain.test.DefinitionTest.Option.*;
import static fr.gestionpersonnage.domain.test.DefinitionTest.Choix;

public final class TestsAnneauUnique {
    private TestsAnneauUnique() {}
    public static List<DefinitionTest> disponibles(FichePersonnageAnneauUnique2 fiche) {
        return Arrays.stream(Competence.values()).filter(c -> !c.isEstCompetenceCombat())
                .map(c -> definition(c, fiche.estCompetenceFavorite(c), fiche.estEpuise(), fiche.estMelancolique())).toList();
    }
    static DefinitionTest definition(Competence competence, boolean favori, boolean epuise, boolean melancolique) {
        return new DefinitionTest("competence:" + competence.name(), competence.getNom(), "Compétences", List.of(
                selection("mode", "Mode", favori ? "favorable" : "normal", new Choix("normal", "Normal"),
                        new Choix("favorable", "Favorisé"), new Choix("defavorable", "Défavorisé")),
                entier("desBonus", "Dés de maîtrise supplémentaires ou retirés", 0, -6, 6),
                entier("modificateur", "Modificateur circonstanciel", 0, -1000, 1000),
                booleen("epuise", "Épuisé", epuise), booleen("melancolique", "Mélancolique", melancolique)));
    }
    static int seuil(Competence competence, SeuilsReussite seuils) {
        return switch (competence) {
            case PRESENCE, ATHLETISME, VIGILANCE, CHASSE, CHANT, ARTISANAT -> seuils.corps();
            case INSPIRATION, VOYAGE, INTUITION, SOINS, COURTOISIE, ART_GUERRE -> seuils.coeur();
            case PERSUASION, DISCRETION, INSPECTION, EXPLORATION, ENIGMES, CONNAISSANCES -> seuils.esprit();
            default -> throw new fr.gestionpersonnage.domain.ViolationRegles("Compétence de combat hors périmètre.");
        };
    }
    public static TestPrepare preparer(FichePersonnageAnneauUnique2 fiche, String id, Map<String,String> options) {
        var definition = disponibles(fiche).stream().filter(t -> t.id().equals(id)).findFirst();
        require(definition.isPresent(), "Test Anneau Unique indisponible.");
        var competence = Competence.valueOf(id.substring("competence:".length()));
        return preparer(fiche.getCompetence(competence).getValeur(), seuil(competence, fiche.getSeuilsReussite()), definition.orElseThrow(), options);
    }
    static TestPrepare preparer(int rang, int seuil, DefinitionTest definition, Map<String,String> options) {
        var valeurs = definition.valider(options);
        String mode = valeurs.get("mode");
        int nombre = Math.max(0, rang + Integer.parseInt(valeurs.get("desBonus")));
        int modificateur = Integer.parseInt(valeurs.get("modificateur"));
        boolean epuise = Boolean.parseBoolean(valeurs.get("epuise"));
        boolean melancolique = Boolean.parseBoolean(valeurs.get("melancolique"));
        var groupes = new ArrayList<TestPrepare.Groupe>();
        groupes.add(new TestPrepare.Groupe(12, "normal".equals(mode) ? 1 : 2));
        if (nombre > 0) groupes.add(new TestPrepare.Groupe(6, nombre));
        return new TestPrepare(groupes, des -> {
            var exploits = des.getFirst();
            var ordre = Comparator.comparingInt((Integer v) -> v == 12 ? 100 : v == 11 ? (melancolique ? -100 : 0) : v);
            int retenu = ("defavorable".equals(mode) ? exploits.stream().min(ordre) : exploits.stream().max(ordre)).orElseThrow();
            var maitrise = des.size() == 2 ? des.get(1) : List.<Integer>of();
            Integer total = retenu == 12 ? null : (retenu == 11 ? 0 : retenu)
                    + maitrise.stream().mapToInt(v -> epuise && v <= 3 ? 0 : v).sum() + modificateur;
            boolean reussite = total == null || (!(melancolique && retenu == 11) && total >= seuil);
            long tengwars = reussite ? maitrise.stream().filter(v -> v == 6).count() : 0;
            var details = new LinkedHashMap<String,String>(valeurs);
            details.put("desExploit", exploits.toString());
            details.put("exploitRetenu", Integer.toString(retenu));
            details.put("desSucces", maitrise.toString());
            details.put("rang", Integer.toString(rang));
            details.put("seuil", Integer.toString(seuil));
            details.put("tengwars", Long.toString(tengwars));
            String symbole = retenu == 12 ? "Gandalf" : retenu == 11 ? "Œil de Sauron" : Integer.toString(retenu);
            String description = "Dé d’exploit " + exploits + ", retenu " + symbole + ", dés de maîtrise " + maitrise
                    + (total == null ? "" : " ; total " + total + " / SR " + seuil) + " ; " + tengwars + " tengwar(s) : " + (reussite ? "Réussite" : "Échec");
            return new TestPrepare.Resultat(total, reussite, description, details);
        });
    }
}
