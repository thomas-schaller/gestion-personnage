package fr.gestionpersonnage.domain.configurable;

import fr.gestionpersonnage.domain.ViolationRegles;
import fr.gestionpersonnage.domain.test.TestPrepare;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Définition du catalogue. Une modification remplace cette valeur, sans version métier. */
public record RegleConfigurable(String identifiant, String nom, Mecanique mecanique) {
    private static final Set<Integer> FACES = Set.of(4, 6, 8, 10, 12, 20, 100);
    // Limite d'un groupe dans Dice Roller.
    private static final int QUANTITE_MAX = 100;

    public static List<Integer> facesAutorisees() { return FACES.stream().sorted().toList(); }
    public static int quantiteMax() { return QUANTITE_MAX; }

    public RegleConfigurable {
        require(identifiant != null && !identifiant.isBlank() && identifiant.length() <= 255,
                "Identifiant de règle obligatoire (255 caractères maximum).");
        require(nom != null && !nom.isBlank(), "Nom de règle obligatoire.");
        require(mecanique != null, "Mécanique obligatoire.");
    }

    public sealed interface Mecanique permits Creation, SousSeuil, ContreDifficulte { }

    public sealed interface Creation extends Mecanique permits ValeurFixe, GenerationDes {
        int minimum();
        int maximum();
        int calculer(List<Integer> des);
    }

    public record ValeurFixe(int valeur) implements Creation {
        @Override public int minimum() { return valeur; }
        @Override public int maximum() { return valeur; }
        @Override public int calculer(List<Integer> des) {
            require(des != null && des.isEmpty(), "Cette règle ne demande aucun dé.");
            return valeur;
        }
    }

    /** Somme des meilleurs dés, sans tirage aléatoire. */
    public record GenerationDes(int faces, int quantite, int conserver) implements Creation {
        public GenerationDes {
            validerFaces(faces);
            require(quantite >= 1 && quantite <= QUANTITE_MAX, "Quantité de dés invalide.");
            require(conserver >= 1 && conserver <= quantite, "Sélection de dés invalide.");
        }
        @Override public int minimum() { return conserver; }
        @Override public int maximum() { return conserver * faces; }
        @Override public int calculer(List<Integer> des) {
            require(des != null && des.size() == quantite
                    && des.stream().allMatch(v -> v != null && v >= 1 && v <= faces),
                    "Résultat de dés invalide.");
            return des.stream().sorted(Comparator.reverseOrder()).limit(conserver).mapToInt(Integer::intValue).sum();
        }
    }

    /** Test de compétence : un dé, résultat inférieur ou égal à la valeur de compétence. */
    public record SousSeuil(int faces) implements Mecanique {
        public SousSeuil { validerFaces(faces); }
        public TestPrepare preparer(int competence) {
            return new TestPrepare(groupeUnique(faces), des -> {
                int total = des.getFirst().getFirst();
                return new TestPrepare.Resultat(total, total <= competence,
                        "Jet " + total + " / seuil " + competence + " : " + (total <= competence ? "Réussite" : "Échec"),
                        Map.of("seuil", Integer.toString(competence), "des", Integer.toString(total)));
            });
        }
    }

    /** Test de caractéristique : un dé + valeur de caractéristique contre une difficulté. */
    public record ContreDifficulte(int faces, int difficulteParDefaut) implements Mecanique {
        public ContreDifficulte { validerFaces(faces); }
        public TestPrepare preparer(int caracteristique, Integer difficulte) {
            int seuil = difficulte == null ? difficulteParDefaut : difficulte;
            return new TestPrepare(groupeUnique(faces), des -> {
                int total;
                try {
                    total = Math.addExact(des.getFirst().getFirst(), caracteristique);
                } catch (ArithmeticException ex) {
                    throw new ViolationRegles("Total du test hors limites.");
                }
                int de = des.getFirst().getFirst();
                boolean reussite = total >= seuil;
                return new TestPrepare.Resultat(total, reussite,
                        "Jet " + de + " + valeur " + caracteristique + " = " + total + " / difficulté " + seuil
                                + " : " + (reussite ? "Réussite" : "Échec"),
                        Map.of("seuil", Integer.toString(seuil), "des", Integer.toString(de),
                                "bonusFiche", Integer.toString(caracteristique)));
            });
        }
    }

    private static void validerFaces(int faces) {
        require(FACES.contains(faces), "Type de dé non pris en charge.");
    }

    private static List<TestPrepare.Groupe> groupeUnique(int faces) {
        return List.of(new TestPrepare.Groupe(faces, 1));
    }

}
