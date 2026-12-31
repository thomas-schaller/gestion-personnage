package fr.gestionpersonnage.domain.configurable;

import fr.gestionpersonnage.domain.Systeme;
import fr.gestionpersonnage.domain.ViolationRegles;
import fr.gestionpersonnage.domain.creation.ChoixPersonnage;
import fr.gestionpersonnage.domain.creation.CreationPersonnage;
import fr.gestionpersonnage.domain.creation.EtapeCreation;
import fr.gestionpersonnage.domain.creation.MetadonneesCreationPersonnage;
import fr.gestionpersonnage.domain.creation.StatutCreationPersonnage;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Une création générique épinglée à une seule publication ; aucun accès au catalogue mutable. */
public final class CreationPersonnageConfigurable implements CreationPersonnage {
    public enum Groupe { CARACTERISTIQUES, COMPETENCES }

    public enum Etape implements EtapeCreation {
        CARACTERISTIQUES("Caractéristiques"), COMPETENCES("Compétences"),
        IDENTITE("Nom"), FINALISATION("Finaliser");

        private final String libelle;
        Etape(String libelle) { this.libelle = libelle; }
        @Override public String identifiant() { return name(); }
        @Override public String libelle() { return libelle; }
        @Override public boolean priseEnCharge() { return true; }
        @Override public List<Etape> sousEtapes() { return List.of(); }
    }

    /** Un plan ne demande que les dés bruts ; la sélection et la somme restent métier. */
    public record PlanGeneration(Groupe groupe, String champ, String libelle, int faces, int quantite) { }

    public record ChoixTirage(Groupe groupe, String champ, List<Integer> des) implements ChoixPersonnage {
        public ChoixTirage {
            require(groupe != null && champ != null && !champ.isBlank(), "Champ de tirage obligatoire.");
            require(des != null && des.stream().allMatch(v -> v != null), "Dés obligatoires.");
            des = List.copyOf(des);
        }
    }

    private final SystemeConfigurable.VersionPubliee publication;
    private MetadonneesCreationPersonnage metadonnees;
    private Map<String, List<Integer>> tiragesCaracteristiques;
    private Map<String, List<Integer>> tiragesCompetences;

    /** Reconstitution : les valeurs dérivent des tirages validés et de la publication d'origine. */
    public CreationPersonnageConfigurable(MetadonneesCreationPersonnage metadonnees,
                                          SystemeConfigurable.VersionPubliee publication,
                                          Map<String, List<Integer>> tiragesCaracteristiques,
                                          Map<String, List<Integer>> tiragesCompetences) {
        require(metadonnees != null && publication != null, "Métadonnées et publication obligatoires.");
        this.publication = publication;
        this.metadonnees = metadonnees;
        this.tiragesCaracteristiques = verifierTirages(Groupe.CARACTERISTIQUES, tiragesCaracteristiques);
        this.tiragesCompetences = verifierTirages(Groupe.COMPETENCES, tiragesCompetences);
        verifierStatut(metadonnees);
    }

    public static CreationPersonnageConfigurable demarrer(UUID id, String nom,
                                                           SystemeConfigurable.VersionPubliee publication,
                                                           Instant instant) {
        return new CreationPersonnageConfigurable(MetadonneesCreationPersonnage.brouillon(id, nom, instant),
                publication, Map.of(), Map.of());
    }

    @Override public MetadonneesCreationPersonnage metadonnees() { return metadonnees; }
    @Override public Systeme system() { return publication.configuration().systeme(); }
    public SystemeConfigurable.VersionPubliee publication() { return publication; }
    public Map<String, List<Integer>> tiragesCaracteristiques() { return tiragesCaracteristiques; }
    public Map<String, List<Integer>> tiragesCompetences() { return tiragesCompetences; }

    public Map<String, Integer> caracteristiques() { return valeurs(Groupe.CARACTERISTIQUES, tiragesCaracteristiques); }
    public Map<String, Integer> competences() { return valeurs(Groupe.COMPETENCES, tiragesCompetences); }

    /** Les plans sont également disponibles pour une relance explicite du brouillon. */
    public List<PlanGeneration> plansGeneration() {
        if (status() == StatutCreationPersonnage.FINALIZED) return List.of();
        var plans = new ArrayList<PlanGeneration>();
        for (var groupe : Groupe.values()) {
            for (var champ : champs(groupe)) {
                if (mecanique(champ) instanceof RegleConfigurable.GenerationDes generation) {
                    plans.add(new PlanGeneration(groupe, champ.identifiant(), champ.libelle(),
                            generation.faces(), generation.quantite()));
                }
            }
        }
        return List.copyOf(plans);
    }

    @Override public boolean noyauComplet() {
        return caracteristiques().size() == champs(Groupe.CARACTERISTIQUES).size()
                && competences().size() == champs(Groupe.COMPETENCES).size();
    }

    @Override public boolean estTerminee() { return noyauComplet() && !name().isBlank(); }

    @Override public Etape nextStep() {
        if (status() == StatutCreationPersonnage.FINALIZED) return null;
        if (caracteristiques().size() != champs(Groupe.CARACTERISTIQUES).size()) return Etape.CARACTERISTIQUES;
        if (competences().size() != champs(Groupe.COMPETENCES).size()) return Etape.COMPETENCES;
        if (name().isBlank()) return Etape.IDENTITE;
        return Etape.FINALISATION;
    }

    @Override public void appliquerChoix(ChoixPersonnage choix, Instant instant) {
        verifierOuverte();
        require(choix instanceof ChoixTirage, "Ce choix ne correspond pas au système configurable.");
        var tirage = (ChoixTirage) choix;
        var champ = champ(tirage.groupe(), tirage.champ());
        verifierTirage(champ, tirage.des());
        var courant = tirage.groupe() == Groupe.CARACTERISTIQUES ? tiragesCaracteristiques : tiragesCompetences;
        var nouveaux = new HashMap<>(courant);
        nouveaux.put(tirage.champ(), tirage.des());
        var nouvelleMetadonnee = metadonnees.modifierChoix(instant);
        // Aucun changement de l'agrégat avant validation intégrale.
        if (tirage.groupe() == Groupe.CARACTERISTIQUES) tiragesCaracteristiques = Map.copyOf(nouveaux);
        else tiragesCompetences = Map.copyOf(nouveaux);
        metadonnees = nouvelleMetadonnee;
    }

    @Override public void complete(EtapeCreation etape, ChoixPersonnage choix) {
        require(choix instanceof ChoixTirage, "Un tirage est attendu.");
        var tirage = (ChoixTirage) choix;
        require(etape == (tirage.groupe() == Groupe.CARACTERISTIQUES ? Etape.CARACTERISTIQUES : Etape.COMPETENCES),
                "Le choix ne correspond pas à l'étape indiquée.");
        appliquerChoix(choix, Instant.now().truncatedTo(ChronoUnit.MICROS));
    }

    @Override public void modifierMetadonnees(MetadonneesCreationPersonnage nouvelles) {
        verifierOuverte();
        require(nouvelles != null && nouvelles.id().equals(id()) && nouvelles.createdAt().equals(createdAt()),
                "Les métadonnées doivent concerner la même création.");
        require(nouvelles.version() == version() + 1, "Révision de création invalide.");
        verifierStatut(nouvelles);
        metadonnees = nouvelles;
    }

    @Override public FichePersonnageConfigurable finaliser() {
        require(estTerminee(), "Compléter le nom et les valeurs avant finalisation.");
        return new FichePersonnageConfigurable(id(), name(), publication, caracteristiques(), competences());
    }

    /** Clôture de la création : l'application persistera la fiche et cette transition atomiquement. */
    public FichePersonnageConfigurable cloturer(Instant instant) {
        verifierOuverte();
        var fiche = finaliser();
        modifierMetadonnees(new MetadonneesCreationPersonnage(id(), name(), version() + 1,
                StatutCreationPersonnage.FINALIZED, createdAt(), instant));
        return fiche;
    }

    private void verifierOuverte() {
        require(status() != StatutCreationPersonnage.FINALIZED, "Une création finalisée est clôturée.");
    }

    private void verifierStatut(MetadonneesCreationPersonnage metadonnees) {
        require(metadonnees.status() == StatutCreationPersonnage.DRAFT || noyauComplet(),
                "Le noyau de la création est incomplet.");
        require(metadonnees.status() != StatutCreationPersonnage.FINALIZED || !metadonnees.name().isBlank(),
                "Le nom est obligatoire pour finaliser.");
    }

    private List<ConfigurationSysteme.Champ> champs(Groupe groupe) {
        return groupe == Groupe.CARACTERISTIQUES ? publication.configuration().caracteristiques()
                : publication.configuration().competences();
    }

    private ConfigurationSysteme.Champ champ(Groupe groupe, String id) {
        return champs(groupe).stream().filter(c -> c.identifiant().equals(id)).findFirst()
                .orElseThrow(() -> new ViolationRegles("Champ inconnu : " + id));
    }

    private RegleConfigurable.Creation mecanique(ConfigurationSysteme.Champ champ) {
        return (RegleConfigurable.Creation) publication.regles().get(champ.regleCreation()).mecanique();
    }

    private int calculer(ConfigurationSysteme.Champ champ, List<Integer> des) {
        int valeur = mecanique(champ).calculer(des);
        require(valeur >= champ.minimum() && valeur <= champ.maximum(), "Valeur hors des bornes du champ.");
        return valeur;
    }

    private void verifierTirage(ConfigurationSysteme.Champ champ, List<Integer> des) {
        require(mecanique(champ) instanceof RegleConfigurable.GenerationDes,
                "Ce champ ne demande aucun tirage.");
        calculer(champ, des);
    }

    private Map<String, List<Integer>> verifierTirages(Groupe groupe, Map<String, List<Integer>> tirages) {
        require(tirages != null, "Tirages obligatoires.");
        var copie = new HashMap<String, List<Integer>>();
        tirages.forEach((id, des) -> {
            verifierTirage(champ(groupe, id), des);
            copie.put(id, List.copyOf(des));
        });
        return Map.copyOf(copie);
    }

    private Map<String, Integer> valeurs(Groupe groupe, Map<String, List<Integer>> tirages) {
        var resultat = new HashMap<String, Integer>();
        for (var champ : champs(groupe)) {
            if (mecanique(champ) instanceof RegleConfigurable.ValeurFixe) {
                resultat.put(champ.identifiant(), calculer(champ, List.of()));
            } else if (tirages.containsKey(champ.identifiant())) {
                resultat.put(champ.identifiant(), calculer(champ, tirages.get(champ.identifiant())));
            }
        }
        return Map.copyOf(resultat);
    }
}
