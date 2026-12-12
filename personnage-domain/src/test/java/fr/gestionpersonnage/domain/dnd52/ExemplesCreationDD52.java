package fr.gestionpersonnage.domain.dnd52;

import fr.gestionpersonnage.domain.dnd52.creation.*;
import java.time.Instant;
import java.util.*;
import static fr.gestionpersonnage.domain.dnd52.CaracteristiqueDD52.*;

/** Jeux de décisions complets ; un fichier par type, également dans les tests. */
public final class ExemplesCreationDD52 {
    private ExemplesCreationDD52() { }
    public static final Instant NOW = Instant.parse("2026-12-12T10:00:00Z");
    public static CreationPersonnageDD52 noyau(String classe, String espece, String historique) {
        var catalogue = CatalogueCreationDD52.manuelJoueur();
        var c = new FabriqueCreationPersonnageDD52().creer(UUID.randomUUID(), "Aventurier",NOW);
        c.choisirOrigine(new OrigineDD52(catalogue.classe(classe),catalogue.espece(espece),catalogue.historique(historique)),NOW);
        var scores = Map.of(FORCE,8,DEXTERITE,15,CONSTITUTION,14,INTELLIGENCE,12,SAGESSE,13,CHARISME,10);
        var caracteristiques = catalogue.historique(historique).abilities().stream().sorted().limit(2).toList();
        c.choisirCaracteristiques(new CaracteristiquesDD52(scores,Map.of(caracteristiques.get(0),2,caracteristiques.get(1),1)),NOW);
        c.choisirCompetencesClasse(new TreeSet<>(catalogue.classe(classe).configuration().competencesProposees().stream().filter(s -> !c.donnees().competences().contains(s)).sorted().limit(c.donnees().classe().configuration().nombreCompetences()).toList()),NOW);
        c.choisirLangues(Set.of("ELFIQUE","NAIN"),NOW); c.choisirEquipementHistorique("A",NOW);
        return c;
    }
    private static Set<String> outils(ChoixOutilsDD52 choix, Set<String> exclus) {
        return new TreeSet<>(choix.categories().stream().flatMap(c -> CatalogueOutilsDD52.CATEGORIES.get(c).stream()).filter(id -> !exclus.contains(id)).sorted().limit(choix.nombre()).toList());
    }
    public static SelectionDonDD52 don(String id) { return don(id, Set.of()); }
    private static SelectionDonDD52 don(String id, Set<String> exclus) {
        if (id.startsWith("INITIE_A_LA_MAGIE_")) {
            String classe = FinalisationDD52.listeSortsInitiation(id);
            return new SelectionDonDD52(id,CHARISME,sorts(classe,0,2,Set.of()),sorts(classe,1,1,Set.of()).iterator().next(),Set.of());
        }
        Set<String> autorises = id.equals("DOUE") ? CatalogueOutilsDD52.tous() : CatalogueDonsOrigineDD52.outilsProposes(id);
        var maitrises = new TreeSet<>(autorises.stream().filter(outil -> !exclus.contains(outil)).sorted().limit(3).toList());
        return new SelectionDonDD52(id,null,Set.of(),null,maitrises);
    }
    private static Set<String> sorts(String classe, int niveau, int nombre, Set<String> exclus) {
        return new TreeSet<>(CatalogueSortsDD52.sorts().stream().filter(s -> s.niveau() == niveau && (classe == null || s.classes().contains(classe)) && !exclus.contains(s.identifiant())).map(SortDD52::identifiant).sorted().limit(nombre).toList());
    }
    public static PreparationFicheDD52 preparation(CreationPersonnageDD52 c) {
        var d = c.donnees(); String classe = d.classe().identifiant();
        var dejaMaitrises = new HashSet<>(d.outilsMaitrises());
        var outils = outils(d.classe().configuration().choixOutils(), dejaMaitrises); dejaMaitrises.addAll(outils);
        var outilsHistorique = outils(d.historique().configuration().choixOutils(), dejaMaitrises); dejaMaitrises.addAll(outilsHistorique);
        String ordre = classe.equals("CLERIC") ? "THAUMATURGE" : classe.equals("DRUID") ? "MAGICIEN" : null;
        var formations = d.maitrisesArmes();
        int bottes = classe.equals("FIGHTER") ? 3 : Set.of("BARBARIAN","PALADIN","RANGER","ROGUE").contains(classe) ? 2 : 0;
        var armes = new TreeSet<>(CatalogueArmesDD52.ARMES.values().stream().filter(a -> CatalogueArmesDD52.maitrisee(a,formations)).map(ArmeDD52::identifiant).sorted().limit(bottes).toList());
        var competencesEspece = new TreeSet<>(d.espece().configuration().competencesProposees().stream().filter(s -> !d.competences().contains(s)).sorted().limit(d.espece().configuration().nombreCompetencesAuChoix()).toList());
        var expertises = classe.equals("ROGUE") ? new TreeSet<>(d.competences().stream().sorted().limit(2).toList()) : Set.<String>of();
        var capacites = new ChoixCapacitesDD52(ordre,classe.equals("FIGHTER") ? "DEFENSE" : null,classe.equals("WARLOCK") ? "ESPRIT_OCCULTE" : null,
                expertises,armes,outils,outilsHistorique,competencesEspece,classe.equals("ROGUE") ? "ABYSSAL" : null);
        var dons = new ArrayList<SelectionDonDD52>();
        dons.add(don(d.historique().configuration().donOrigine(), dejaMaitrises)); dejaMaitrises.addAll(dons.getFirst().maitrises());
        if (d.espece().configuration().donOrigineAuChoix()) dons.add(don("DOUE", dejaMaitrises));
        int tours = switch (classe) { case "BARD","WARLOCK" -> 2; case "DRUID" -> 3; case "CLERIC","SORCERER" -> 4; case "WIZARD" -> 3; default -> 0; };
        int prepares = switch (classe) { case "BARD","CLERIC","DRUID","WIZARD" -> 4; case "PALADIN","RANGER","SORCERER","WARLOCK" -> 2; default -> 0; };
        var magie = new SelectionSortsDD52(sorts(classe,0,tours,Set.of()),sorts(classe,1,prepares,Set.of("MARQUE_DU_CHASSEUR","COMMUNICATION_AVEC_LES_ANIMAUX")),classe.equals("WIZARD") ? sorts(classe,1,6,Set.of("COMMUNICATION_AVEC_LES_ANIMAUX")) : Set.of(),Set.of(),Set.of());
        String armure = switch (classe) { case "FIGHTER","PALADIN" -> "COTTE_DE_MAILLES"; case "CLERIC" -> "CHEMISE_DE_MAILLES"; case "BARD","DRUID","ROGUE","WARLOCK" -> "CUIR"; case "RANGER" -> "CUIR_CLOUTE"; default -> "AUCUNE"; };
        var choixHeritage = d.espece().configuration().heritages().values().stream().min(Comparator.comparing(OptionHeritageDD52::identifiant))
                .map(h -> new SelectionHeritageDD52(h.identifiant(),h.caracteristiqueMagieAuChoix() ? CHARISME : null)).orElse(null);
        return new PreparationFicheDD52(new IdentiteDD52(30,d.espece().configuration().taillesProposees().stream().sorted().findFirst().orElseThrow(),"NEUTRE","Non précisé","","","",""),capacites,dons,magie,"A",armure,Set.of("CLERIC","DRUID","PALADIN").contains(classe),outils.isEmpty() ? null : outils.iterator().next(),choixHeritage,d.historique().identifiant().equals("VOYAGEUR") && d.equipementHistorique().identifiant().equals("A") ? "JEU_DE_DES" : null);
    }
    public static CreationPersonnageDD52 complete(String classe) {
        var c = noyau(classe,"DWARF","CRIMINEL"); c.choisirPreparation(preparation(c),NOW); return c;
    }
}
