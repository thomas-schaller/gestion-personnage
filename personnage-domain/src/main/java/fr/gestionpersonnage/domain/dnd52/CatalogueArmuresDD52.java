package fr.gestionpersonnage.domain.dnd52;

import java.util.Map;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

public final class CatalogueArmuresDD52 {
    private CatalogueArmuresDD52() { }
    public static final Map<String,ArmureDD52> ARMURES = Map.ofEntries(
        entree("MATELASSEE", "Armure matelassée", "ARMURES_LEGERES",11,99,0,true,500),
        entree("CUIR", "Armure de cuir", "ARMURES_LEGERES",11,99,0,false,1000),
        entree("CUIR_CLOUTE", "Armure de cuir clouté", "ARMURES_LEGERES",12,99,0,false,4500),
        entree("PEAUX", "Armure de peaux", "ARMURES_INTERMEDIAIRES",12,2,0,false,1000),
        entree("CHEMISE_DE_MAILLES", "Chemise de mailles", "ARMURES_INTERMEDIAIRES",13,2,0,false,5000),
        entree("ECAILLES", "Armure d’écailles", "ARMURES_INTERMEDIAIRES",14,2,0,true,5000),
        entree("CUIRASSE", "Cuirasse", "ARMURES_INTERMEDIAIRES",14,2,0,false,40000),
        entree("DEMI_PLATE", "Demi-plate", "ARMURES_INTERMEDIAIRES",15,2,0,true,75000),
        entree("BROIGNE", "Broigne", "ARMURES_LOURDES",14,0,0,true,3000),
        entree("COTTE_DE_MAILLES", "Cotte de mailles", "ARMURES_LOURDES",16,0,13,true,7500),
        entree("CLIBANION", "Clibanion", "ARMURES_LOURDES",17,0,15,true,20000),
        entree("HARNOIS", "Harnois", "ARMURES_LOURDES",18,0,15,true,150000));
    private static Map.Entry<String,ArmureDD52> entree(String id,String nom,String formation,int ca,int dex,int force,boolean discretion,long prix) {
        return Map.entry(id,new ArmureDD52(id,nom,formation,ca,dex,force,discretion,prix));
    }
    public static ArmureDD52 armure(String id) { require(id != null && ARMURES.containsKey(id), "Armure inconnue : " + id); return ARMURES.get(id); }
}
