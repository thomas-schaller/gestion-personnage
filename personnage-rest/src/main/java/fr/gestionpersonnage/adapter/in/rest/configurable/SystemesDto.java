package fr.gestionpersonnage.adapter.in.rest.configurable;

import fr.gestionpersonnage.application.configurable.DepotConfigurations;
import fr.gestionpersonnage.domain.Systeme;
import fr.gestionpersonnage.domain.configurable.ConfigurationSysteme;
import fr.gestionpersonnage.domain.configurable.SystemeConfigurable;

import java.util.Comparator;
import java.util.List;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

final class SystemesDto {
    private SystemesDto() { }

    record Champ(String id, String label, Integer minimum, Integer maximum, String creationRule, String testRule) {
        ConfigurationSysteme.Champ domaine() {
            require(minimum != null && maximum != null, "Les deux bornes du champ sont obligatoires.");
            return new ConfigurationSysteme.Champ(id, label, minimum, maximum, creationRule, testRule);
        }

        static Champ de(ConfigurationSysteme.Champ champ) {
            return new Champ(champ.identifiant(), champ.libelle(), champ.minimum(), champ.maximum(),
                    champ.regleCreation(), champ.regleTest());
        }
    }

    record Creation(String id, String name, List<Champ> attributes, List<Champ> skills) {
        ConfigurationSysteme domaine() { return configuration(id, name, attributes, skills); }
    }

    record Modification(Long version, String name, List<Champ> attributes, List<Champ> skills) {
        ConfigurationSysteme domaine(String id) { return configuration(id, name, attributes, skills); }
    }

    record Reponse(String id, String name, boolean readOnly, String status, Long version, Long publishedVersion,
                   List<Champ> attributes, List<Champ> skills) {
        static Reponse de(DepotConfigurations.SystemeVersionne courant) {
            var systeme = courant.systeme();
            var travail = systeme.travail();
            long publication = systeme.versions().size();
            var statut = systeme.estArchive() ? "ARCHIVED" : publication == 0 ? "DRAFT" : "PUBLISHED";
            return new Reponse(travail.systeme().identifiant(), travail.systeme().nom(), false, statut,
                    courant.versionTechnique(), publication, dto(travail.caracteristiques()), dto(travail.competences()));
        }

        static Reponse historique(Systeme systeme) {
            return new Reponse(systeme.identifiant(), systeme.nom(), true, "HISTORICAL", null, null, null, null);
        }
    }

    record Publication(long number, String id, String name, List<Champ> attributes, List<Champ> skills,
                       List<ReglesDto.Reponse> rules) {
        static Publication de(SystemeConfigurable.VersionPubliee publication) {
            var configuration = publication.configuration();
            var regles = publication.regles().values().stream()
                    .map(r -> ReglesDto.Reponse.de(r, null))
                    .sorted(Comparator.comparing(ReglesDto.Reponse::id)).toList();
            return new Publication(publication.numero(), configuration.systeme().identifiant(),
                    configuration.systeme().nom(), dto(configuration.caracteristiques()),
                    dto(configuration.competences()), regles);
        }
    }

    private static ConfigurationSysteme configuration(String id, String nom, List<Champ> attributs, List<Champ> competences) {
        return new ConfigurationSysteme(new Systeme(id, nom), domaine(attributs), domaine(competences));
    }

    private static List<ConfigurationSysteme.Champ> domaine(List<Champ> champs) {
        require(champs != null && champs.stream().allMatch(c -> c != null), "Liste de champs obligatoire, sans valeur nulle.");
        return champs.stream().map(Champ::domaine).toList();
    }

    private static List<Champ> dto(List<ConfigurationSysteme.Champ> champs) { return champs.stream().map(Champ::de).toList(); }
}
