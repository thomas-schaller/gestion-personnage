package fr.gestionpersonnage.domain.dnd52.creation;

import java.util.Set;
import static fr.gestionpersonnage.domain.dnd52.CaracteristiqueDD52.*;

/** Compatibilité des configurations antérieures : les capacités SRD identifient leur profil initial. */
public final class ProfilsCapacitesSRDDD52 {
    private ProfilsCapacitesSRDDD52() { }
    public static ProfilCapacitesDD52 pourAptitudes(Set<String> ids) {
        if (ids.contains("RAGE")) return new ProfilCapacitesDD52(null,2,0,Set.of(),Set.of(),Set.of(),CONSTITUTION);
        if (ids.contains("INSPIRATION_BARDIQUE")) return profil(new ConfigurationMagieDD52("BARD",CHARISME,2,4,0,2,false,Set.of()),0);
        if (ids.contains("ORDRE_DIVIN")) return new ProfilCapacitesDD52(new ConfigurationMagieDD52("CLERIC",SAGESSE,3,4,0,2,false,Set.of()),0,0,Set.of("PROTECTEUR","THAUMATURGE"),Set.of(),Set.of(),null);
        if (ids.contains("ORDRE_PRIMORDIAL")) return new ProfilCapacitesDD52(new ConfigurationMagieDD52("DRUID",SAGESSE,2,4,0,2,false,Set.of("COMMUNICATION_AVEC_LES_ANIMAUX")),0,0,Set.of("GARDIEN","MAGICIEN"),Set.of(),Set.of(),null);
        if (ids.contains("SECOND_SOUFFLE")) return new ProfilCapacitesDD52(null,3,0,Set.of(),Set.of("TIR_A_L_ARC","DEFENSE","COMBAT_A_DEUX_MAINS","COMBAT_A_DEUX_ARMES"),Set.of(),null);
        if (ids.contains("ARTS_MARTIAUX")) return new ProfilCapacitesDD52(null,0,0,Set.of(),Set.of(),Set.of(),SAGESSE);
        if (ids.contains("IMPOSITION_DES_MAINS")) return profil(new ConfigurationMagieDD52("PALADIN",CHARISME,0,2,0,2,false,Set.of()),2);
        if (ids.contains("ENNEMI_JURE")) return profil(new ConfigurationMagieDD52("RANGER",SAGESSE,0,2,0,2,false,Set.of("MARQUE_DU_CHASSEUR")),2);
        if (ids.contains("ATTAQUE_SOURNOISE")) return new ProfilCapacitesDD52(null,2,2,Set.of(),Set.of(),Set.of(),null);
        if (ids.contains("SORCELLERIE_INNEE")) return profil(new ConfigurationMagieDD52("SORCERER",CHARISME,4,2,0,2,false,Set.of()),0);
        if (ids.contains("MAGIE_DE_PACTE")) return new ProfilCapacitesDD52(new ConfigurationMagieDD52("WARLOCK",CHARISME,2,2,0,1,true,Set.of()),0,0,Set.of(),Set.of(),Set.of("ARMURE_D_OMBRES","ESPRIT_OCCULTE","PACTE_DE_LA_LAME","PACTE_DE_LA_CHAINE","PACTE_DU_GRIMOIRE"),null);
        if (ids.contains("RECUPERATION_ARCANIQUE")) return profil(new ConfigurationMagieDD52("WIZARD",INTELLIGENCE,3,4,6,2,false,Set.of()),0);
        return ProfilCapacitesDD52.vide();
    }
    private static ProfilCapacitesDD52 profil(ConfigurationMagieDD52 magie, int bottes) { return new ProfilCapacitesDD52(magie,bottes,0,Set.of(),Set.of(),Set.of(),null); }
}
