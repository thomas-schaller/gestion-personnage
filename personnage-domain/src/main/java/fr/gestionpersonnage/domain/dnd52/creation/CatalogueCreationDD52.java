package fr.gestionpersonnage.domain.dnd52.creation;

import fr.gestionpersonnage.domain.dnd52.*;
import java.util.*;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Registres ouverts : une extension fournit de nouvelles définitions, sans modifier les types métier. */
public final class CatalogueCreationDD52 {
    private final Map<String, ClassePersonnageDD52> classes;
    private final Map<String, EspeceDD52> especes;
    private final Map<String, HistoriqueDD52> historiques;
    public CatalogueCreationDD52(List<ClassePersonnageDD52> classes, List<EspeceDD52> especes, List<HistoriqueDD52> historiques) {
        this.classes = indexer(classes); this.especes = indexer(especes); this.historiques = indexer(historiques);
    }
    private static <T extends ElementCatalogueDD52> Map<String,T> indexer(List<T> valeurs) {
        require(valeurs != null, "Le catalogue doit être renseigné.");
        var index = new LinkedHashMap<String,T>();
        for (var valeur : valeurs) {
            require(valeur != null, "Une entrée du catalogue ne peut pas être nulle.");
            require(index.putIfAbsent(valeur.identifiant(), valeur) == null, "Identifiant dupliqué dans le catalogue.");
        }
        return Collections.unmodifiableMap(index);
    }
    private static <T> T chercher(Map<String,T> catalogue, String type, String identifiant) {
        require(identifiant != null, "L'identifiant de " + type + " est obligatoire.");
        var valeur = catalogue.get(identifiant);
        if (valeur == null) throw new OptionCreationDD52Inconnue(type, identifiant);
        return valeur;
    }
    public ClassePersonnageDD52 classe(String id) { return chercher(classes, "classe", id); }
    public EspeceDD52 espece(String id) { return chercher(especes, "espèce", id); }
    public HistoriqueDD52 historique(String id) { return chercher(historiques, "historique", id); }
    public List<ClassePersonnageDD52> classes() { return List.copyOf(classes.values()); }
    public List<EspeceDD52> especes() { return List.copyOf(especes.values()); }
    public List<HistoriqueDD52> historiques() { return List.copyOf(historiques.values()); }
    public static CatalogueCreationDD52 srd() {
        return new CatalogueCreationDD52(List.of(ClassePersonnageDD52.BARBARIAN, ClassePersonnageDD52.BARD, ClassePersonnageDD52.CLERIC, ClassePersonnageDD52.DRUID, ClassePersonnageDD52.FIGHTER, ClassePersonnageDD52.MONK, ClassePersonnageDD52.PALADIN, ClassePersonnageDD52.RANGER, ClassePersonnageDD52.ROGUE, ClassePersonnageDD52.SORCERER, ClassePersonnageDD52.WARLOCK, ClassePersonnageDD52.WIZARD),
                List.of(EspeceDD52.DRAGONBORN, EspeceDD52.DWARF, EspeceDD52.ELF, EspeceDD52.GNOME, EspeceDD52.GOLIATH, EspeceDD52.HALFELIN, EspeceDD52.HUMAN, EspeceDD52.ORC, EspeceDD52.TIEFLING),
                List.of(HistoriqueDD52.ACOLYTE, HistoriqueDD52.CRIMINEL, HistoriqueDD52.SAGE, HistoriqueDD52.SOLDAT));
    }
    /** Catalogue par défaut : SRD et compléments du Manuel du Joueur 2024. */
    public static CatalogueCreationDD52 manuelJoueur() {
        var srd = srd();
        return new CatalogueCreationDD52(srd.classes(), srd.especes(),
                List.of(HistoriqueDD52.ACOLYTE, HistoriqueDD52.ARTISAN, HistoriqueDD52.ARTISTE,
                        HistoriqueDD52.CHARLATAN, HistoriqueDD52.CRIMINEL, HistoriqueDD52.ERMITE,
                        HistoriqueDD52.FERMIER, HistoriqueDD52.GARDE, HistoriqueDD52.GUIDE,
                        HistoriqueDD52.MARCHAND, HistoriqueDD52.MARIN, HistoriqueDD52.NOBLE,
                        HistoriqueDD52.SAGE, HistoriqueDD52.SCRIBE, HistoriqueDD52.SOLDAT, HistoriqueDD52.VOYAGEUR));
    }

}
