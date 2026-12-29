package fr.gestionpersonnage.domain.configurable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

/**
 * Agrégat métier : configuration de travail et publications autonomes.
 * L'application devra charger les règles de manière cohérente et persister la publication atomiquement.
 */
public final class SystemeConfigurable {
    private ConfigurationSysteme travail;
    private final List<VersionPubliee> versions = new ArrayList<>();
    private boolean archive;

    public SystemeConfigurable(ConfigurationSysteme travail) {
        require(travail != null, "Configuration de travail obligatoire.");
        this.travail = travail;
    }

    public ConfigurationSysteme travail() { return travail; }
    public List<VersionPubliee> versions() { return List.copyOf(versions); }
    public boolean estArchive() { return archive; }

    public void modifier(ConfigurationSysteme configuration) {
        require(!archive, "Système archivé.");
        require(configuration != null
                && travail.systeme().identifiant().equals(configuration.systeme().identifiant()),
                "L'identifiant du système est immuable.");
        travail = configuration;
    }

    public void archiver() { archive = true; }

    public VersionPubliee publier(Map<String, RegleConfigurable> catalogue) {
        require(!archive, "Système archivé.");
        require(catalogue != null, "Catalogue obligatoire.");
        require(!travail.caracteristiques().isEmpty() && !travail.competences().isEmpty(),
                "Renseignez les caractéristiques et les compétences avant publication.");
        var regles = new HashMap<String, RegleConfigurable>();
        for (var champ : travail.caracteristiques()) {
            validerChamp(champ, catalogue, regles, RegleConfigurable.ContreDifficulte.class);
        }
        for (var champ : travail.competences()) {
            validerChamp(champ, catalogue, regles, RegleConfigurable.SousSeuil.class);
        }
        // Toutes les validations précèdent la mutation de l'agrégat.
        var version = new VersionPubliee(versions.size() + 1L, travail, regles);
        versions.add(version);
        return version;
    }

    private static void validerChamp(ConfigurationSysteme.Champ champ,
                                     Map<String, RegleConfigurable> catalogue,
                                     Map<String, RegleConfigurable> copie,
                                     Class<? extends RegleConfigurable.Mecanique> typeTest) {
        var creation = charger(champ.regleCreation(), catalogue, copie);
        require(creation.mecanique() instanceof RegleConfigurable.Creation,
                "Règle de création incompatible : " + champ.identifiant());
        var mecanique = (RegleConfigurable.Creation) creation.mecanique();
        require(mecanique.minimum() >= champ.minimum() && mecanique.maximum() <= champ.maximum(),
                "La règle de création produit des valeurs hors des bornes : " + champ.identifiant());
        var test = charger(champ.regleTest(), catalogue, copie);
        require(typeTest.isInstance(test.mecanique()), "Règle de test incompatible : " + champ.identifiant());
    }

    private static RegleConfigurable charger(String id, Map<String, RegleConfigurable> catalogue,
                                              Map<String, RegleConfigurable> copie) {
        require(id != null && !id.isBlank(), "Association de règle obligatoire.");
        var regle = catalogue.get(id);
        require(regle != null && id.equals(regle.identifiant()), "Règle inconnue : " + id);
        copie.put(id, regle);
        return regle;
    }

    /** Les paramètres de règles sont des valeurs immuables, indépendantes du catalogue. */
    public static final class VersionPubliee {
        private final long numero;
        private final ConfigurationSysteme configuration;
        private final Map<String, RegleConfigurable> regles;

        private VersionPubliee(long numero, ConfigurationSysteme configuration,
                               Map<String, RegleConfigurable> regles) {
            this.numero = numero;
            this.configuration = configuration;
            this.regles = Map.copyOf(regles);
        }

        public long numero() { return numero; }
        public ConfigurationSysteme configuration() { return configuration; }
        public Map<String, RegleConfigurable> regles() { return regles; }
    }
}
