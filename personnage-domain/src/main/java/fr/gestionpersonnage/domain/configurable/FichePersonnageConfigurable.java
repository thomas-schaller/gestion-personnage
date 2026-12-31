package fr.gestionpersonnage.domain.configurable;

import fr.gestionpersonnage.domain.FichePersonnage;
import fr.gestionpersonnage.domain.Systeme;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Fiche monosystème ; la publication et les valeurs mécaniques initiales sont immuables. */
public final class FichePersonnageConfigurable implements FichePersonnage {
    private final UUID id;
    private final SystemeConfigurable.VersionPubliee publication;
    private final Map<String, Integer> caracteristiques;
    private final Map<String, Integer> competences;
    private String nom;
    private int age; // 0 = non renseigné ; aucun âge imposé par la création configurable V1.

    FichePersonnageConfigurable(UUID id, String nom, SystemeConfigurable.VersionPubliee publication,
                                Map<String, Integer> caracteristiques, Map<String, Integer> competences) {
        require(id != null && publication != null, "Identifiant et publication obligatoires.");
        this.id = id;
        this.publication = publication;
        setNom(nom);
        this.caracteristiques = verifier(publication.configuration().caracteristiques(), caracteristiques);
        this.competences = verifier(publication.configuration().competences(), competences);
    }

    public UUID id() { return id; }
    @Override public String nom() { return nom; }
    @Override public Systeme systeme() { return publication.configuration().systeme(); }
    public SystemeConfigurable.VersionPubliee publication() { return publication; }
    public Map<String, Integer> caracteristiques() { return caracteristiques; }
    public Map<String, Integer> competences() { return competences; }

    @Override public void setNom(String nom) {
        require(nom != null && !nom.isBlank() && nom.strip().length() <= 120, "Nom de fiche invalide.");
        this.nom = nom.strip();
    }

    @Override public int getAge() { return age; }
    @Override public void setAge(int age) {
        require(age >= 0, "L'âge ne peut pas être négatif.");
        this.age = age;
    }

    private static Map<String, Integer> verifier(List<ConfigurationSysteme.Champ> champs, Map<String, Integer> valeurs) {
        require(valeurs != null && valeurs.size() == champs.size(), "Valeurs de fiche incomplètes.");
        for (var champ : champs) {
            var valeur = valeurs.get(champ.identifiant());
            require(valeur != null && valeur >= champ.minimum() && valeur <= champ.maximum(),
                    "Valeur de fiche invalide : " + champ.identifiant());
        }
        return Map.copyOf(valeurs);
    }
}
