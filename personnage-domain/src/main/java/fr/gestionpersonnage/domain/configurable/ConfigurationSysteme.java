package fr.gestionpersonnage.domain.configurable;

import fr.gestionpersonnage.domain.Systeme;

import java.util.HashSet;
import java.util.List;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Configuration de travail ; les règles sont référencées par identifiant de catalogue. */
public record ConfigurationSysteme(Systeme systeme, List<Champ> caracteristiques, List<Champ> competences) {
    public ConfigurationSysteme {
        require(systeme != null && systeme.identifiant().matches("[A-Z][A-Z0-9_]{0,31}"),
                "Identifiant de système invalide.");
        caracteristiques = copierChamps(caracteristiques);
        competences = copierChamps(competences);
    }

    /** Les associations de règles peuvent être absentes pendant la configuration. */
    public record Champ(String identifiant, String libelle, int minimum, int maximum,
                        String regleCreation, String regleTest) {
        public Champ {
            require(identifiant != null && !identifiant.isBlank(), "Identifiant de champ obligatoire.");
            require(libelle != null && !libelle.isBlank(), "Libellé de champ obligatoire.");
            require(minimum <= maximum, "Bornes de champ invalides.");
        }
    }

    private static List<Champ> copierChamps(List<Champ> champs) {
        require(champs != null, "Liste de champs obligatoire.");
        var ids = new HashSet<String>();
        for (var champ : champs) {
            require(champ != null && ids.add(champ.identifiant()), "Champ absent ou dupliqué.");
        }
        return List.copyOf(champs);
    }
}
