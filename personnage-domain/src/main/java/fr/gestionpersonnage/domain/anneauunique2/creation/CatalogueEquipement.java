package fr.gestionpersonnage.domain.anneauunique2.creation;

import fr.gestionpersonnage.domain.anneauunique2.*;
import java.util.*;
import java.text.Normalizer;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Équipement de guerre ordinaire du livre de base, avant toute récompense. */
public final class CatalogueEquipement {
    private CatalogueEquipement() { }
    public static final Map<String,ArticleEquipement> ARTICLES = construire();
    private static Map<String,ArticleEquipement> construire() {
        var a = new LinkedHashMap<String,ArticleEquipement>();
        arme(a,"DAGUE","Dague",null,2,14,null,0,"BAGARRE","PERFORATION_COMME_EPEE");
        arme(a,"MATRAQUE","Matraque",null,3,12,null,0,"BAGARRE");
        arme(a,"GOURDIN","Gourdin",null,4,14,null,1,"BAGARRE");
        arme(a,"EPEE_COURTE","Épée courte",Competence.EPEES,3,16,null,1);
        arme(a,"EPEE","Épée",Competence.EPEES,4,16,null,2);
        arme(a,"EPEE_LONGUE","Épée longue",Competence.EPEES,5,16,18,3,"UNE_OU_DEUX_MAINS");
        arme(a,"LANCE_COURTE","Lance courte",Competence.LANCES,3,14,null,2,"LANCER");
        arme(a,"LANCE","Lance",Competence.LANCES,4,14,16,3,"UNE_OU_DEUX_MAINS","LANCER");
        arme(a,"GRANDE_LANCE","Grande lance",Competence.LANCES,5,16,null,4,"DEUX_MAINS");
        arme(a,"HACHE","Hache",Competence.HACHES,5,18,null,2);
        arme(a,"HACHE_A_LONG_MANCHE","Hache à long manche",Competence.HACHES,6,18,20,3,"UNE_OU_DEUX_MAINS");
        arme(a,"GRANDE_HACHE","Grande hache",Competence.HACHES,7,20,null,4,"DEUX_MAINS");
        arme(a,"PIOCHE","Pioche",Competence.HACHES,7,18,null,3,"DEUX_MAINS");
        arme(a,"ARC","Arc",Competence.ARCS,3,14,null,2,"DISTANCE","DEUX_MAINS");
        arme(a,"GRAND_ARC","Grand arc",Competence.ARCS,4,16,null,4,"DISTANCE","DEUX_MAINS");
        armure(a,"CHEMISE_DE_CUIR","Chemise de cuir",1,3,NiveauDeVie.PAUVRE);
        armure(a,"CORSELET_DE_CUIR","Corselet de cuir",2,6,NiveauDeVie.PAUVRE);
        armure(a,"CHEMISE_DE_MAILLES","Chemise de mailles",3,9,NiveauDeVie.COURANT);
        armure(a,"COTTE_DE_MAILLES","Cotte de mailles",4,12,NiveauDeVie.PROSPERE);
        a.put("CASQUE",new ArticleEquipement("CASQUE","Casque","CASQUE",NiveauDeVie.PAUVRE,null,null,new Casque("Casque",1,4),null));
        bouclier(a,"RONDELLE","Rondelle",1,2,NiveauDeVie.PAUVRE);
        bouclier(a,"BOUCLIER","Bouclier",2,4,NiveauDeVie.COURANT);
        bouclier(a,"GRAND_BOUCLIER","Grand bouclier",3,6,NiveauDeVie.PROSPERE);
        return Collections.unmodifiableMap(a);
    }
    private static void arme(Map<String,ArticleEquipement> a,String id,String nom,Competence competence,int degats,int blessure,Integer deuxMains,int charge,String... qualites) {
        a.put(id,new ArticleEquipement(id,nom,"ARME",NiveauDeVie.PAUVRE,new Arme(nom,competence,degats,blessure,charge,Set.of(qualites),deuxMains),null,null,null));
    }
    private static void armure(Map<String,ArticleEquipement> a,String id,String nom,int protection,int charge,NiveauDeVie minimum) {
        a.put(id,new ArticleEquipement(id,nom,"ARMURE",minimum,null,new Armure(nom,protection,charge),null,null));
    }
    private static void bouclier(Map<String,ArticleEquipement> a,String id,String nom,int parade,int charge,NiveauDeVie minimum) {
        a.put(id,new ArticleEquipement(id,nom,"BOUCLIER",minimum,null,null,null,new Bouclier(nom,parade,charge)));
    }
    public static ArticleEquipement article(String id,String categorie) {
        var a = ARTICLES.get(id); require(a != null && a.categorie().equals(categorie), "Article inconnu pour cette catégorie : " + id); return a;
    }
    public static EquipementCombat resoudre(SelectionEquipement s) {
        return new EquipementCombat(s.armes().stream().map(id -> article(id,"ARME").arme()).toList(),
                s.armure()==null ? null : article(s.armure(),"ARMURE").armure(),
                s.casque()==null ? null : article(s.casque(),"CASQUE").casque(),
                s.bouclier()==null ? null : article(s.bouclier(),"BOUCLIER").bouclier());
    }
    private static String normaliser(String valeur) {
        return Normalizer.normalize(valeur,Normalizer.Form.NFD).replaceAll("\\p{M}","").toLowerCase(Locale.ROOT).replaceAll("[^a-z]","");
    }
    /** L'ancien format structuré reste accepté lorsque toutes ses valeurs correspondent au catalogue. */
    public static EquipementCombat verifierValeurs(EquipementCombat e) {
        var armes = new ArrayList<Arme>();
        for (var arme : e.armes()) {
            var a = parNom(arme.nom(),"ARME"); var v = a.arme();
            require(v.competence()==arme.competence() && v.degats()==arme.degats() && v.blessure()==arme.blessure()
                    && v.charge()==arme.charge() && v.qualites().equals(arme.qualites()) && Objects.equals(v.blessureDeuxMains(),arme.blessureDeuxMains()), "Les valeurs de l'arme doivent provenir du catalogue.");
            armes.add(v);
        }
        Armure armure = null; Casque casque = null; Bouclier bouclier = null;
        if(e.armure()!=null) { armure=parNom(e.armure().nom(),"ARMURE").armure(); require(armure.equals(e.armure()),"Valeurs d'armure non conformes au catalogue."); }
        if(e.casque()!=null) { casque=parNom(e.casque().nom(),"CASQUE").casque(); require(casque.equals(e.casque()),"Valeurs de casque non conformes au catalogue."); }
        if(e.bouclier()!=null) { bouclier=parNom(e.bouclier().nom(),"BOUCLIER").bouclier(); require(bouclier.equals(e.bouclier()),"Valeurs de bouclier non conformes au catalogue."); }
        return new EquipementCombat(armes,armure,casque,bouclier);
    }
    private static ArticleEquipement parNom(String nom,String categorie) {
        return ARTICLES.values().stream().filter(a -> a.categorie().equals(categorie) && normaliser(a.nom()).equals(normaliser(nom)))
                .findFirst().orElseThrow(() -> new fr.gestionpersonnage.domain.ViolationRegles("Objet absent du catalogue : " + nom));
    }
    public static void verifierAcces(EquipementCombat e,NiveauDeVie niveau,Map<Competence,RangCompetence> rangs) {
        var tous = new ArrayList<ArticleEquipement>();
        var competences = new HashSet<Competence>(); var noms = new HashSet<String>();
        for(var arme:e.armes()) {
            tous.add(parNom(arme.nom(),"ARME")); require(noms.add(arme.nom()),"Arme sélectionnée plusieurs fois.");
            if(!arme.bagarre()) { require(competences.add(arme.competence()),"Choisir une seule arme par compétence de combat.");
                require(rangs.getOrDefault(arme.competence(),RangCompetence.AUCUNE).getValeur()>0,"L'arme nécessite une compétence entraînée."); }
        }
        if(e.armure()!=null) tous.add(parNom(e.armure().nom(),"ARMURE"));
        if(e.casque()!=null) tous.add(parNom(e.casque().nom(),"CASQUE"));
        if(e.bouclier()!=null) tous.add(parNom(e.bouclier().nom(),"BOUCLIER"));
        for(var a:tous) require(niveau.ordinal()>=a.niveauDeVieMinimum().ordinal(),"Niveau de vie insuffisant pour : " + a.nom());
    }
}
