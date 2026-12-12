package fr.gestionpersonnage.domain.dnd52.creation;

import java.util.*;

/** Tables d'ascendances draconiques, lignées elfiques et gnomes et héritages fiélons du SRD 5.2.1. */
public final class HeritagesSRDDD52 {
    private HeritagesSRDDD52() { }
    public static Map<String,OptionHeritageDD52> pour(String espece) {
        var options = new LinkedHashMap<String,OptionHeritageDD52>();
        switch (espece) {
            case "DRAGONBORN" -> {
                ajouterDragon(options,"NOIR","Noir","ACIDE"); ajouterDragon(options,"BLEU","Bleu","FOUDRE");
                ajouterDragon(options,"AIRAIN","Airain","FEU"); ajouterDragon(options,"BRONZE","Bronze","FOUDRE");
                ajouterDragon(options,"CUIVRE","Cuivre","ACIDE"); ajouterDragon(options,"OR","Or","FEU");
                ajouterDragon(options,"VERT","Vert","POISON"); ajouterDragon(options,"ROUGE","Rouge","FEU");
                ajouterDragon(options,"ARGENT","Argent","FROID"); ajouterDragon(options,"BLANC","Blanc","FROID");
            }
            case "ELF" -> {
                ajouter(options,new OptionHeritageDD52("DROW","Drow",0,120,Set.of(),Set.of(),Set.of("LUMIERES_DANSANTES"),Set.of(),0,true));
                ajouter(options,new OptionHeritageDD52("HAUT_ELFE","Haut-elfe",0,0,Set.of("SORT_MINEUR_DE_HAUT_ELFE"),Set.of(),Set.of("PRESTIDIGITATION"),Set.of(),0,true));
                ajouter(options,new OptionHeritageDD52("ELFE_SYLVESTRE","Elfe sylvestre",35,0,Set.of(),Set.of(),Set.of("DRUIDISME"),Set.of(),0,true));
            }
            case "GNOME" -> {
                ajouter(options,new OptionHeritageDD52("GNOME_DES_FORETS","Gnome des forêts",0,0,Set.of(),Set.of(),Set.of("ILLUSION_MINEURE"),Set.of("COMMUNICATION_AVEC_LES_ANIMAUX"),1,true));
                ajouter(options,new OptionHeritageDD52("GNOME_DES_ROCHES","Gnome des roches",0,0,Set.of("APPAREIL_MECANIQUE"),Set.of(),Set.of("REPARATION","PRESTIDIGITATION"),Set.of(),0,true));
            }
            case "GOLIATH" -> {
                ajouterGeant(options,"NUAGES","Nuages","SAUT_DES_NUEES"); ajouterGeant(options,"FEU","Feu","BRULURE_IGNEE");
                ajouterGeant(options,"GIVRE","Givre","FROID_MORDANT"); ajouterGeant(options,"COLLINES","Collines","RENVERSEMENT_DES_COTEAUX");
                ajouterGeant(options,"PIERRE","Pierre","ENDURANCE_DE_LA_PIERRE"); ajouterGeant(options,"TEMPETE","Tempête","TONNERRE_DES_CIEUX");
            }
            case "TIEFLING" -> {
                ajouterFielon(options,"ABYSSAL","Abyssal","POISON","BOUFFEE_DE_POISON");
                ajouterFielon(options,"CHTONIEN","Chtonien","NECROTIQUES","CONTACT_GLACIAL");
                ajouterFielon(options,"INFERNAL","Infernal","FEU","TRAIT_DE_FEU");
            }
            default -> { }
        }
        return Collections.unmodifiableMap(options);
    }
    private static void ajouter(Map<String,OptionHeritageDD52> options, OptionHeritageDD52 o) { options.put(o.identifiant(),o); }
    private static void ajouterDragon(Map<String,OptionHeritageDD52> options, String id, String nom, String type) {
        ajouter(options,new OptionHeritageDD52(id,nom,0,0,Set.of(),Set.of(type),Set.of(),Set.of(),0,false));
    }
    private static void ajouterGeant(Map<String,OptionHeritageDD52> options, String id, String nom, String trait) {
        ajouter(options,new OptionHeritageDD52(id,nom,0,0,Set.of(trait),Set.of(),Set.of(),Set.of(),0,false));
    }
    private static void ajouterFielon(Map<String,OptionHeritageDD52> options, String id, String nom, String type, String tour) {
        ajouter(options,new OptionHeritageDD52(id,nom,0,0,Set.of(),Set.of(type),Set.of(tour,"THAUMATURGIE"),Set.of(),0,true));
    }
}
