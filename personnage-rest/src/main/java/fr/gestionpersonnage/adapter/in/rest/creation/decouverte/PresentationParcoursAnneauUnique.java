package fr.gestionpersonnage.adapter.in.rest.creation.decouverte;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import fr.gestionpersonnage.domain.creation.CreationPersonnage;
import fr.gestionpersonnage.domain.anneauunique2.*;
import fr.gestionpersonnage.domain.anneauunique2.creation.*;
import java.util.*;

/** Contrat de présentation du parcours : le client applique des métadonnées sans règles du jeu. */
public final class PresentationParcoursAnneauUnique {
    private PresentationParcoursAnneauUnique() { }
    public record Information(String titre, String valeur) { }
    public static List<Information> resume(CreationPersonnage creation, Options options) {
        if (!(creation instanceof CreationPersonnageAnneauUnique2 c)) return List.of();
        var origine=c.details().origin(); var d=c.donnees(); var lignes=new ArrayList<Information>();
        lignes.add(new Information("Culture",origine==null ? "Non choisie" : origine.culture().culture().nom()));
        lignes.add(new Information("Vocation",origine==null || origine.calling()==null ? "Non choisie" : options.nomsVocations().get(origine.calling())));
        if(d.niveauDeVie()!=null) lignes.add(new Information("Niveau de vie",options.nomsNiveauxDeVie().get(d.niveauDeVie())));
        if(d.avantageCulturel()!=null) lignes.add(new Information("Avantage culturel",AvantageCulturel.depuis(d.avantageCulturel()).libelle()));
        if(d.attributs()!=null) {
            var a=d.attributs(); var sr=d.seuilsReussite(); var v=d.caracteristiquesDerivees();
            lignes.add(new Information("Attributs","Corps "+a.corps()+", Cœur "+a.coeur()+", Esprit "+a.esprit()));
            lignes.add(new Information("Seuils de réussite","Corps "+sr.corps()+", Cœur "+sr.coeur()+", Esprit "+sr.esprit()));
            lignes.add(new Information("Valeurs calculées","Endurance "+v.enduranceMax()+", Espoir "+v.espoirMax()+", Parade "+v.paradeDeBase()));
        }
        if(d.vaillance()!=null) lignes.add(new Information("Vaillance et Sagesse",d.vaillance()+" / "+d.sagesse()));
        return List.copyOf(lignes);
    }
    public static boolean disponible(String action, CreationPersonnageAnneauUnique2 c) {
        var d=c.donnees(); var p=d.preparation(); var origine=c.details().origin();
        return switch(action) {
            case "choose-cultural-benefit" -> origine!=null && AvantageCulturel.depuis(d.avantageCulturel())==AvantageCulturel.ROIS_DES_HOMMES;
            case "choose-calling-skills" -> origine!=null && origine.calling()!=null;
            case "choose-experience" -> !d.competencesFavorites().isEmpty();
            case "choose-equipment" -> !p.rangsExperience().isEmpty();
            case "choose-reward" -> p.equipement()!=null;
            case "choose-mount" -> d.niveauDeVie()!=null && CatalogueMontures.VIGUEUR.get(d.niveauDeVie())>0;
            case "choose-culture", "set-identity", "validate-core", "finalize" -> true;
            default -> origine!=null;
        };
    }
    public static String consigne(String id) {
        return switch(id) {
            case "ATTRIBUTS" -> "Choisissez un profil de votre culture. Les seuils de réussite et les valeurs dérivées sont calculés automatiquement.";
            case "RANGS_COMPETENCES" -> "Choisissez une compétence favorite de votre culture, une compétence de combat principale au rang 2, puis une autre compétence de combat au rang 1.";
            case "PARTICULARITES" -> "Choisissez exactement deux particularités parmi celles de votre culture. Elles décrivent les traits distinctifs de votre personnage.";
            case "NOM_AGE" -> "Renseignez l’âge. Le nom est repris du personnage du carnet.";
            case "EXPERIENCE_ACQUISE" -> "Dépensez exactement dix points d’expérience. Sélectionnez les rangs finaux ; le coût de chaque augmentation est indiqué dans les listes.";
            case "EQUIPEMENT_DEPART" -> "Choisissez une arme par compétence de combat entraînée, puis vos protections et objets utiles. Les propositions respectent votre culture et votre niveau de vie.";
            case "FINALISER" -> "Vérifiez votre personnage. La finalisation enregistre sa fiche et termine la création.";
            default -> "";
        };
    }
    public static ObjectNode enrichir(String action, ObjectNode schema, CreationPersonnage creation, Options options, ObjectMapper json) {
        var c=creation instanceof CreationPersonnageAnneauUnique2 au ? au : null;
        var d=c==null ? DonneesCreation.vide() : c.donnees(); var p=d.preparation();
        var origine=c==null ? null : c.details().origin(); var culture=origine==null ? null : origine.culture();
        var vocation=origine==null ? null : origine.calling();
        // Chaque action ne publie que son propre corps, même si plusieurs routes partagent un DTO.
        var requis=new HashSet<String>(); schema.path("required").forEach(n->requis.add(n.asText()));
        var props=(ObjectNode)schema.path("properties"); var noms=new ArrayList<String>(); props.fieldNames().forEachRemaining(noms::add);
        noms.stream().filter(n->!requis.contains(n)).forEach(props::remove);
        var valeurs=json.createObjectNode();
        switch(action) {
            case "set-identity" -> { champ(schema,"name").put("x-hidden",true); if(c!=null) valeurs.put("name",c.name()); }
            case "choose-culture" -> { if(culture!=null) valeurs.put("culture",culture.identifiant()); }
            case "set-attributes" -> {
                var profil=champ(schema,"oneRingAttributeSet"); var profils=culture==null ? List.<Attributs>of() : culture.presets();
                profil.put("x-choice-cards",true); var ids=new ArrayList<Integer>(); var labels=new LinkedHashMap<Integer,String>();
                for(int i=0;i<profils.size();i++) { var a=profils.get(i); ids.add(i+1); labels.put(i+1,"Profil "+(i+1)+" — Corps "+a.corps()+", Cœur "+a.coeur()+", Esprit "+a.esprit()); }
                choix(profil,ids,labels,json); if(c!=null && c.details().attributeSet()!=null) valeurs.put("oneRingAttributeSet",c.details().attributeSet());
            }
            case "choose-skills" -> {
                choix(champ(schema,"favorite"),culture==null ? List.of() : culture.reglesCulturelles().favoritesProposees(),options.nomsCompetences(),json);
                choix(champ(schema,"primaryCombat"),culture==null ? List.of() : culture.reglesCulturelles().combatsPrincipauxProposes(),options.nomsCompetences(),json);
                choix(champ(schema,"secondaryCombat"),options.combatSkills(),options.nomsCompetences(),json);
                for(var combat:options.combatSkills()) variante(schema,"primaryCombat",combat,Map.of("secondaryCombat",enumSchema(options.combatSkills().stream().filter(v->v!=combat).toList(),json)),json);
                d.competencesFavorites().stream().findFirst().ifPresent(v->valeurs.put("favorite",v.name()));
                d.competences().forEach((competence,rang)-> { if(competence.isEstCompetenceCombat()) { if(rang.getValeur()==2) valeurs.put("primaryCombat",competence.name()); if(rang.getValeur()==1) valeurs.put("secondaryCombat",competence.name()); } });
            }
            case "choose-features" -> { collection(champ(schema,"features"),culture==null ? List.of() : culture.reglesCulturelles().particularitesProposees(),2,Map.of(),json); valeurs.set("features",json.valueToTree(d.particularites())); }
            case "set-age" -> { champ(schema,"age").put("minimum",1); if(d.age()!=null) valeurs.put("age",d.age()); }
            case "choose-calling" -> { choix(champ(schema,"calling"),options.callings(),options.nomsVocations(),json); if(vocation!=null) valeurs.put("calling",vocation.name()); }
            case "choose-cultural-benefit" -> {
                requis(champ(schema,"avantage"),"attribut"); choix(champ(schema,"avantage.attribut"),options.culturalAttributeChoices(),Map.of("CORPS","Corps","COEUR","Cœur","ESPRIT","Esprit"),json);
                if(p.bonusCulturel()!=null) valeurs.set("avantage",json.valueToTree(Map.of("attribut",p.bonusCulturel())));
                champ(schema,"avantage").put("x-hidden",culture==null || AvantageCulturel.depuis(d.avantageCulturel())!=AvantageCulturel.ROIS_DES_HOMMES);
            }
            case "choose-calling-skills" -> {
                requis(champ(schema,"vocation"),vocation==Vocation.CHAMPION ? new String[]{"favorites","ennemi"} : new String[]{"favorites"});
                collection(champ(schema,"vocation.favorites"),vocation==null ? List.of() : options.callingFavouredSkills().get(vocation),2,options.nomsCompetences(),json);
                var ennemi=champ(schema,"vocation.ennemi"); choix(ennemi,options.ennemisChampion(),Map.of(),json); ennemi.put("x-hidden",vocation!=Vocation.CHAMPION); ennemi.putNull("x-hidden-value");
                var v=valeurs.putObject("vocation"); v.set("favorites",json.valueToTree(p.favoritesVocation())); v.set("ennemi",json.valueToTree(p.ennemiVocation()));
            }
            case "choose-experience" -> {
                requis(champ(schema,"experience"),"rangs"); var rangs=champ(schema,"experience.rangs"); rangs.remove("propertyNames"); rangs.put("additionalProperties",false); var champs=rangs.putObject("properties");
                var budget=schema.putObject("x-budget"); budget.put("path","experience.rangs"); budget.put("total",options.experienceBudget()); budget.put("title","Expérience"); var couts=budget.putObject("costs");
                var init=valeurs.putObject("experience").putObject("rangs");
                for(var competence:Competence.values()) {
                    int depart=d.competences().getOrDefault(competence,RangCompetence.AUCUNE).getValeur(); var s=champs.putObject(competence.name()); s.put("type","integer"); s.put("title",competence.getNom()+" (rang actuel : "+depart+")"); s.put("default",depart);
                    var choix=new ArrayList<Integer>(); var labels=new LinkedHashMap<Integer,String>(); var cout=couts.putObject(competence.name());
                    for(int cible=depart;cible<=(competence.isEstCompetenceCombat()?3:4);cible++) { int prix=ReglesFinalisation.cout(competence,depart,cible); choix.add(cible); labels.put(cible,"Rang "+cible+(cible==depart ? " — inchangé" : " — "+prix+" PX")); cout.put(String.valueOf(cible),prix); }
                    choix(s,choix,labels,json); init.put(competence.name(),p.rangsExperience().getOrDefault(competence,depart));
                }
            }
            case "choose-equipment" -> equipement(schema,valeurs,d,options,json);
            case "choose-virtue" -> {
                var v=champ(schema,"vertu"); requis(v,"vertu"); choix(champ(schema,"vertu.vertu"),options.virtues(),options.nomsVertus(),json);
                var favorites=champ(schema,"vertu.favorites"); collection(favorites,Arrays.stream(Competence.values()).filter(vv->!vv.isEstCompetenceCombat()).toList(),2,options.nomsCompetences(),json); favorites.put("x-hidden",true); favorites.set("x-hidden-value",json.createArrayNode());
                var seuil=champ(schema,"vertu.seuil"); choix(seuil,List.of(Caracteristique.values()),Map.of("CORPS","Corps","COEUR","Cœur","ESPRIT","Esprit"),json); seuil.put("x-hidden",true); seuil.putNull("x-hidden-value");
                variante(schema,"vertu.vertu",Vertu.MASTERY,Map.of("vertu",Map.of("required",List.of("vertu","favorites"),"properties",Map.of("favorites",Map.of("x-hidden",false)))),json);
                variante(schema,"vertu.vertu",Vertu.PROWESS,Map.of("vertu",Map.of("required",List.of("vertu","seuil"),"properties",Map.of("seuil",Map.of("x-hidden",false)))),json);
                if(p.vertu()!=null) valeurs.set("vertu",json.valueToTree(p.vertu()));
            }
            case "choose-reward" -> {
                var equip=p.equipement(); var recompense=champ(schema,"recompense"); requis(recompense,"recompense","cible");
                var disponibles=options.rewards().stream().filter(r->r.cibles().stream().anyMatch(t->possede(equip,t))).toList();
                choix(champ(schema,"recompense.recompense"),disponibles,options.nomsRecompenses(),json);
                champ(schema,"recompense.cible").put("x-hidden",true);
                choix(champ(schema,"recompense.cible"),List.of(),Map.of("ARME","Arme","ARMURE","Armure","CASQUE","Casque","BOUCLIER","Bouclier"),json);
                for(var r:options.rewards()) variante(schema,"recompense.recompense",r,Map.of("recompense",Map.of("properties",Map.of("cible",enumSchema(r.cibles().stream().filter(t->possede(equip,t)).toList(),json).put("x-hidden",false)))),json);
                var arme=champ(schema,"recompense.arme"); var indices=new ArrayList<Integer>(); var labels=new LinkedHashMap<Integer,String>();
                if(equip!=null) for(int i=0;i<equip.armes().size();i++) { indices.add(i); labels.put(i,equip.armes().get(i).nom()); }
                choix(arme,indices,labels,json); arme.put("x-hidden",true); arme.putNull("x-hidden-value");
                variante(schema,"recompense.cible",CibleRecompense.ARME,Map.of("recompense",Map.of("required",List.of("recompense","cible","arme"),"properties",Map.of("arme",Map.of("x-hidden",false)))),json);
                if(p.recompense()!=null) valeurs.set("recompense",json.valueToTree(p.recompense()));
            }
            case "choose-mount" -> {
                var types=d.niveauDeVie()!=null && CatalogueMontures.VIGUEUR.get(d.niveauDeVie())>0 ? options.mountTypes().keySet() : Set.of("AUCUNE");
                choix(champ(schema,"monture.type"),types,options.mountTypes(),json); requis(champ(schema,"monture"),"type"); champ(schema,"monture.nom").put("x-hidden",true); champ(schema,"monture.nom").putNull("x-hidden-value");
                valeurs.set("monture",json.valueToTree(p.monture()==null ? Map.of("type","AUCUNE") : p.monture()));
            }
            case "choose-languages" -> {
                var langues=options.optionalLanguages().keySet().stream().filter(id->!d.langues().contains(options.optionalLanguages().get(id))).toList();
                collection(champ(schema,"langues.langues"),langues,null,options.optionalLanguages(),json); requis(champ(schema,"langues"),"langues"); valeurs.set("langues",json.valueToTree(Map.of("langues",p.languesSupplementaires())));
            }
            default -> { }
        }
        titrer(schema); schema.set("x-initial-values",valeurs); return schema;
    }
    private static boolean possede(EquipementCombat e,CibleRecompense cible) {
        if(e==null) return false;
        return switch(cible) { case ARME -> !e.armes().isEmpty(); case ARMURE -> e.armure()!=null; case CASQUE -> e.casque()!=null; case BOUCLIER -> e.bouclier()!=null; };
    }
    private static void equipement(ObjectNode schema,ObjectNode valeurs,DonneesCreation d,Options options,ObjectMapper json) {
        var p=d.preparation(); var e=champ(schema,"equipement"); ((ObjectNode)e.path("properties")).remove("combat"); requis(e,"selection","objetsUtiles");
        var combats=ReglesFinalisation.rangsFinaux(d).entrySet().stream().filter(v->v.getKey().isEstCompetenceCombat() && v.getValue().getValeur()>0).map(Map.Entry::getKey).sorted().toList();
        var articles=options.equipmentCatalog().stream().filter(a->d.niveauDeVie()!=null && a.niveauDeVieMinimum().ordinal()<=d.niveauDeVie().ordinal()
                && ReglesFinalisation.objetAutoriseParCulture(AvantageCulturel.depuis(d.avantageCulturel()),a)
                && (a.arme()==null || a.arme().bagarre() || combats.contains(a.arme().competence()))).toList();
        var selection=champ(schema,"equipement.selection"); requis(selection,"armes");
        var init=valeurs.putObject("equipement"); init.set("objetsUtiles",json.valueToTree(p.objetsUtiles())); var initSelection=init.putObject("selection"); var initArmes=initSelection.putArray("armes");
        var armes=champ(schema,"equipement.selection.armes"); armes.put("minItems",combats.size()); var bagarre=articles.stream().filter(a->a.arme()!=null && a.arme().bagarre()).toList(); armes.put("maxItems",combats.size()+bagarre.size()); armes.put("x-fixed-items",combats.size());
        armes.put("description","Choisissez une arme pour chaque compétence de combat entraînée. Une arme de bagarre peut être ajoutée en complément.");
        var prefixes=armes.putArray("prefixItems");
        for(var combat:combats) {
            var s=prefixes.addObject(); s.put("type","string"); s.put("title","Arme — "+combat.getNom()); catalogue(s,articles.stream().filter(a->a.arme()!=null && a.arme().competence()==combat).toList(),false,json);
            var trouvee=p.equipement()==null ? null : p.equipement().armes().stream().filter(a->a.competence()==combat).findFirst().orElse(null);
            if(trouvee==null) initArmes.add(""); else initArmes.add(identifiant(options,trouvee.nom()));
        }
        for(var ignore:bagarre) { var s=prefixes.addObject(); s.put("type","string"); s.put("title","Arme de bagarre (facultatif)"); catalogue(s,bagarre,false,json); }
        catalogue((ObjectNode)armes.path("items"),articles.stream().filter(a->a.arme()!=null).toList(),false,json);
        if(p.equipement()!=null) p.equipement().armes().stream().filter(Arme::bagarre).forEach(a->initArmes.add(identifiant(options,a.nom())));
        for(var nom:List.of("armure","casque","bouclier")) {
            catalogue(champ(schema,"equipement.selection."+nom),articles.stream().filter(a->a.categorie().equals(nom.toUpperCase(Locale.ROOT))).toList(),true,json);
            String actuel=null; var equipe=p.equipement();
            if(equipe!=null) actuel=switch(nom) { case "armure" -> equipe.armure()==null ? null : equipe.armure().nom(); case "casque" -> equipe.casque()==null ? null : equipe.casque().nom(); default -> equipe.bouclier()==null ? null : equipe.bouclier().nom(); };
            initSelection.set(nom,json.valueToTree(actuel==null ? null : identifiant(options,actuel)));
        }
        collection(champ(schema,"equipement.objetsUtiles"),options.usefulItems(),d.niveauDeVie()==null ? 0 : options.usefulItemCounts().get(d.niveauDeVie()),Map.of(),json);
    }
    private static String identifiant(Options options,String nom) { return options.equipmentCatalog().stream().filter(a->a.nom().equals(nom)).map(ArticleEquipement::identifiant).findFirst().orElse(""); }
    private static ObjectNode champ(ObjectNode schema,String chemin) { var s=schema; for(var nom:chemin.split("\\.")) s=(ObjectNode)s.path("properties").path(nom); return s; }
    private static void requis(ObjectNode s,String... noms) { var a=s.putArray("required"); for(var n:noms) a.add(n); }
    private static ObjectNode enumSchema(Collection<?> valeurs,ObjectMapper json) { var s=json.createObjectNode(); s.set("enum",json.valueToTree(valeurs)); return s; }
    private static void choix(ObjectNode s,Collection<?> valeurs,Map<?,String> labels,ObjectMapper json) { s.set("enum",json.valueToTree(valeurs)); var noms=s.putObject("x-labels"); labels.forEach((k,v)->noms.put(k.toString(),v)); }
    private static void collection(ObjectNode s,Collection<?> valeurs,Integer nombre,Map<?,String> labels,ObjectMapper json) { var items=s.withObject("items"); items.put("type","string"); choix(items,valeurs,labels,json); s.put("uniqueItems",true); if(nombre!=null) { s.put("x-choice-list",true); s.put("minItems",nombre); s.put("maxItems",nombre); } }
    private static void catalogue(ObjectNode s,List<ArticleEquipement> articles,boolean nul,ObjectMapper json) { var ids=new ArrayList<String>(); var labels=new LinkedHashMap<String,String>(); if(nul) { ids.add(null); labels.put("null","Aucun"); } for(var a:articles) { ids.add(a.identifiant()); labels.put(a.identifiant(),a.nom()); } choix(s,ids,labels,json); }
    private static void variante(ObjectNode schema,String path,Object value,Map<String,?> proprietes,ObjectMapper json) { var v=schema.withArray("x-variants").addObject(); v.put("path",path); v.set("value",json.valueToTree(value)); v.putObject("schema").set("properties",json.valueToTree(proprietes)); }
    private static final Map<String,String> TITRES=Map.ofEntries(
        Map.entry("culture","Culture"),Map.entry("oneRingAttributeSet","Profil des attributs"),Map.entry("favorite","Compétence favorite"),Map.entry("primaryCombat","Combat principal (rang 2)"),Map.entry("secondaryCombat","Combat secondaire (rang 1)"),Map.entry("features","Deux particularités"),Map.entry("age","Âge"),Map.entry("calling","Vocation"),Map.entry("avantage","Bonus culturel"),Map.entry("attribut","Attribut à augmenter"),Map.entry("vocation","Aptitudes de vocation"),Map.entry("favorites","Compétences favorites"),Map.entry("ennemi","Ennemi juré du Champion"),Map.entry("experience","Expérience"),Map.entry("rangs","Rangs finaux"),Map.entry("equipement","Équipement"),Map.entry("selection","Équipement de combat"),Map.entry("armes","Armes"),Map.entry("armure","Armure"),Map.entry("casque","Casque"),Map.entry("bouclier","Bouclier"),Map.entry("objetsUtiles","Objets utiles"),Map.entry("vertu","Vertu"),Map.entry("seuil","Seuil à améliorer"),Map.entry("recompense","Récompense"),Map.entry("cible","Pièce à améliorer"),Map.entry("arme","Arme à améliorer"),Map.entry("monture","Monture"),Map.entry("type","Type de monture"),Map.entry("langues","Langues supplémentaires"));
    private static void titrer(ObjectNode schema) { schema.path("properties").properties().forEach(e->{ if(e.getValue() instanceof ObjectNode s) { if(!s.has("title") && TITRES.containsKey(e.getKey())) s.put("title",TITRES.get(e.getKey())); titrer(s); } }); }
}
