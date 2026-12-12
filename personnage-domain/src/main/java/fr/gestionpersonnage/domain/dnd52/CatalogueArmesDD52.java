package fr.gestionpersonnage.domain.dnd52;

import java.util.*;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

public final class CatalogueArmesDD52 {
    private CatalogueArmesDD52() { }
    public static final Map<String,ArmeDD52> ARMES = Map.ofEntries(
        Map.entry("GOURDIN", new ArmeDD52("GOURDIN", "Gourdin", "ARMES_COURANTES", false, false, true, "RALENTISSEMENT", new ProfilArmeDD52("1d4", "CONTONDANTS", null, Set.of("LEGERE"), 5, 0, 0))),
        Map.entry("DAGUE", new ArmeDD52("DAGUE", "Dague", "ARMES_COURANTES", false, true, true, "ENTAILLE", new ProfilArmeDD52("1d4", "PERFORANTS", null, Set.of("FINESSE", "LEGERE", "LANCER"), 5, 20, 60))),
        Map.entry("MASSUE", new ArmeDD52("MASSUE", "Massue", "ARMES_COURANTES", false, false, false, "POUSSEE", new ProfilArmeDD52("1d8", "CONTONDANTS", null, Set.of("DEUX_MAINS"), 5, 0, 0))),
        Map.entry("HACHETTE", new ArmeDD52("HACHETTE", "Hachette", "ARMES_COURANTES", false, false, true, "CONTRARIETE", new ProfilArmeDD52("1d6", "TRANCHANTS", null, Set.of("LEGERE", "LANCER"), 5, 20, 60))),
        Map.entry("JAVELINE", new ArmeDD52("JAVELINE", "Javeline", "ARMES_COURANTES", false, false, false, "RALENTISSEMENT", new ProfilArmeDD52("1d6", "PERFORANTS", null, Set.of("LANCER"), 5, 30, 120))),
        Map.entry("MARTEAU_LEGER", new ArmeDD52("MARTEAU_LEGER", "Marteau léger", "ARMES_COURANTES", false, false, true, "ENTAILLE", new ProfilArmeDD52("1d4", "CONTONDANTS", null, Set.of("LEGERE", "LANCER"), 5, 20, 60))),
        Map.entry("MASSE_D_ARMES", new ArmeDD52("MASSE_D_ARMES", "Masse d’armes", "ARMES_COURANTES", false, false, false, "SAPE", new ProfilArmeDD52("1d6", "CONTONDANTS", null, Set.of(), 5, 0, 0))),
        Map.entry("BATON", new ArmeDD52("BATON", "Bâton", "ARMES_COURANTES", false, false, false, "RENVERSEMENT", new ProfilArmeDD52("1d6", "CONTONDANTS", "1d8", Set.of("POLYVALENTE"), 5, 0, 0))),
        Map.entry("SERPE", new ArmeDD52("SERPE", "Serpe", "ARMES_COURANTES", false, false, true, "ENTAILLE", new ProfilArmeDD52("1d4", "TRANCHANTS", null, Set.of("LEGERE"), 5, 0, 0))),
        Map.entry("LANCE", new ArmeDD52("LANCE", "Lance", "ARMES_COURANTES", false, false, false, "SAPE", new ProfilArmeDD52("1d6", "PERFORANTS", "1d8", Set.of("LANCER", "POLYVALENTE"), 5, 20, 60))),
        Map.entry("FLECHETTE", new ArmeDD52("FLECHETTE", "Fléchette", "ARMES_COURANTES", true, true, false, "CONTRARIETE", new ProfilArmeDD52("1d4", "PERFORANTS", null, Set.of("FINESSE", "LANCER"), 0, 20, 60))),
        Map.entry("ARBALETE_LEGERE", new ArmeDD52("ARBALETE_LEGERE", "Arbalète légère", "ARMES_COURANTES", true, false, false, "RALENTISSEMENT", new ProfilArmeDD52("1d8", "PERFORANTS", null, Set.of("MUNITIONS", "CHARGEMENT", "DEUX_MAINS"), 0, 80, 320))),
        Map.entry("ARC_COURT", new ArmeDD52("ARC_COURT", "Arc court", "ARMES_COURANTES", true, false, false, "CONTRARIETE", new ProfilArmeDD52("1d6", "PERFORANTS", null, Set.of("MUNITIONS", "DEUX_MAINS"), 0, 80, 320))),
        Map.entry("FRONDE", new ArmeDD52("FRONDE", "Fronde", "ARMES_COURANTES", true, false, false, "RALENTISSEMENT", new ProfilArmeDD52("1d4", "CONTONDANTS", null, Set.of("MUNITIONS"), 0, 30, 120))),
        Map.entry("HACHE_D_ARMES", new ArmeDD52("HACHE_D_ARMES", "Hache d’armes", "ARMES_DE_GUERRE", false, false, false, "RENVERSEMENT", new ProfilArmeDD52("1d8", "TRANCHANTS", "1d10", Set.of("POLYVALENTE"), 5, 0, 0))),
        Map.entry("FLEAU_D_ARMES", new ArmeDD52("FLEAU_D_ARMES", "Fléau d’armes", "ARMES_DE_GUERRE", false, false, false, "SAPE", new ProfilArmeDD52("1d8", "CONTONDANTS", null, Set.of(), 5, 0, 0))),
        Map.entry("COUTILLE", new ArmeDD52("COUTILLE", "Coutille", "ARMES_DE_GUERRE", false, false, false, "ECORCHURE", new ProfilArmeDD52("1d10", "TRANCHANTS", null, Set.of("LOURDE", "ALLONGE", "DEUX_MAINS"), 10, 0, 0))),
        Map.entry("HACHE_A_DEUX_MAINS", new ArmeDD52("HACHE_A_DEUX_MAINS", "Hache à deux mains", "ARMES_DE_GUERRE", false, false, false, "ENCHAINEMENT", new ProfilArmeDD52("1d12", "TRANCHANTS", null, Set.of("LOURDE", "DEUX_MAINS"), 5, 0, 0))),
        Map.entry("EPEE_A_DEUX_MAINS", new ArmeDD52("EPEE_A_DEUX_MAINS", "Épée à deux mains", "ARMES_DE_GUERRE", false, false, false, "ECORCHURE", new ProfilArmeDD52("2d6", "TRANCHANTS", null, Set.of("LOURDE", "DEUX_MAINS"), 5, 0, 0))),
        Map.entry("HALLEBARDE", new ArmeDD52("HALLEBARDE", "Hallebarde", "ARMES_DE_GUERRE", false, false, false, "ENCHAINEMENT", new ProfilArmeDD52("1d10", "TRANCHANTS", null, Set.of("LOURDE", "ALLONGE", "DEUX_MAINS"), 10, 0, 0))),
        Map.entry("LANCE_D_ARCON", new ArmeDD52("LANCE_D_ARCON", "Lance d’arçon", "ARMES_DE_GUERRE", false, false, false, "RENVERSEMENT", new ProfilArmeDD52("1d10", "PERFORANTS", null, Set.of("LOURDE", "ALLONGE", "DEUX_MAINS_SAUF_MONTE"), 10, 0, 0))),
        Map.entry("EPEE_LONGUE", new ArmeDD52("EPEE_LONGUE", "Épée longue", "ARMES_DE_GUERRE", false, false, false, "SAPE", new ProfilArmeDD52("1d8", "TRANCHANTS", "1d10", Set.of("POLYVALENTE"), 5, 0, 0))),
        Map.entry("MAILLET", new ArmeDD52("MAILLET", "Maillet", "ARMES_DE_GUERRE", false, false, false, "RENVERSEMENT", new ProfilArmeDD52("2d6", "CONTONDANTS", null, Set.of("LOURDE", "DEUX_MAINS"), 5, 0, 0))),
        Map.entry("MORGENSTERN", new ArmeDD52("MORGENSTERN", "Morgenstern", "ARMES_DE_GUERRE", false, false, false, "SAPE", new ProfilArmeDD52("1d8", "PERFORANTS", null, Set.of(), 5, 0, 0))),
        Map.entry("PIQUE", new ArmeDD52("PIQUE", "Pique", "ARMES_DE_GUERRE", false, false, false, "POUSSEE", new ProfilArmeDD52("1d10", "PERFORANTS", null, Set.of("LOURDE", "ALLONGE", "DEUX_MAINS"), 10, 0, 0))),
        Map.entry("RAPIERE", new ArmeDD52("RAPIERE", "Rapière", "ARMES_DE_GUERRE", false, true, false, "CONTRARIETE", new ProfilArmeDD52("1d8", "PERFORANTS", null, Set.of("FINESSE"), 5, 0, 0))),
        Map.entry("CIMETERRE", new ArmeDD52("CIMETERRE", "Cimeterre", "ARMES_DE_GUERRE", false, true, true, "ENTAILLE", new ProfilArmeDD52("1d6", "TRANCHANTS", null, Set.of("FINESSE", "LEGERE"), 5, 0, 0))),
        Map.entry("EPEE_COURTE", new ArmeDD52("EPEE_COURTE", "Épée courte", "ARMES_DE_GUERRE", false, true, true, "CONTRARIETE", new ProfilArmeDD52("1d6", "PERFORANTS", null, Set.of("FINESSE", "LEGERE"), 5, 0, 0))),
        Map.entry("TRIDENT", new ArmeDD52("TRIDENT", "Trident", "ARMES_DE_GUERRE", false, false, false, "RENVERSEMENT", new ProfilArmeDD52("1d8", "PERFORANTS", "1d10", Set.of("LANCER", "POLYVALENTE"), 5, 20, 60))),
        Map.entry("MARTEAU_DE_GUERRE", new ArmeDD52("MARTEAU_DE_GUERRE", "Marteau de guerre", "ARMES_DE_GUERRE", false, false, false, "POUSSEE", new ProfilArmeDD52("1d8", "CONTONDANTS", "1d10", Set.of("POLYVALENTE"), 5, 0, 0))),
        Map.entry("PIC_DE_GUERRE", new ArmeDD52("PIC_DE_GUERRE", "Pic de guerre", "ARMES_DE_GUERRE", false, false, false, "SAPE", new ProfilArmeDD52("1d8", "PERFORANTS", "1d10", Set.of("POLYVALENTE"), 5, 0, 0))),
        Map.entry("FOUET", new ArmeDD52("FOUET", "Fouet", "ARMES_DE_GUERRE", false, true, false, "RALENTISSEMENT", new ProfilArmeDD52("1d4", "TRANCHANTS", null, Set.of("FINESSE", "ALLONGE"), 10, 0, 0))),
        Map.entry("SARBACANE", new ArmeDD52("SARBACANE", "Sarbacane", "ARMES_DE_GUERRE", true, false, false, "CONTRARIETE", new ProfilArmeDD52("1", "PERFORANTS", null, Set.of("MUNITIONS", "CHARGEMENT"), 0, 25, 100))),
        Map.entry("ARBALETE_DE_POING", new ArmeDD52("ARBALETE_DE_POING", "Arbalète de poing", "ARMES_DE_GUERRE", true, false, true, "CONTRARIETE", new ProfilArmeDD52("1d6", "PERFORANTS", null, Set.of("MUNITIONS", "LEGERE", "CHARGEMENT"), 0, 30, 120))),
        Map.entry("ARBALETE_LOURDE", new ArmeDD52("ARBALETE_LOURDE", "Arbalète lourde", "ARMES_DE_GUERRE", true, false, false, "POUSSEE", new ProfilArmeDD52("1d10", "PERFORANTS", null, Set.of("MUNITIONS", "LOURDE", "CHARGEMENT", "DEUX_MAINS"), 0, 100, 400))),
        Map.entry("ARC_LONG", new ArmeDD52("ARC_LONG", "Arc long", "ARMES_DE_GUERRE", true, false, false, "RALENTISSEMENT", new ProfilArmeDD52("1d8", "PERFORANTS", null, Set.of("MUNITIONS", "LOURDE", "DEUX_MAINS"), 0, 150, 600)))
    );
    public static ArmeDD52 arme(String id) { require(id != null && ARMES.containsKey(id), "Arme inconnue : " + id); return ARMES.get(id); }
    public static boolean maitrisee(ArmeDD52 arme, Set<String> formations) {
        return formations.contains(arme.categorie()) || formations.contains(arme.identifiant())
                || (arme.categorie().equals("ARMES_DE_GUERRE") && (formations.contains("ARMES_DE_GUERRE_LEGERES") && arme.legere()
                || formations.contains("ARMES_DE_GUERRE_FINESSE_OU_LEGERES") && (arme.finesse() || arme.legere())));
    }
}
