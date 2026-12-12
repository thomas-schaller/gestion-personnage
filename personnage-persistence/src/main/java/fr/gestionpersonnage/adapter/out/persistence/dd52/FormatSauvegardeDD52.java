package fr.gestionpersonnage.adapter.out.persistence.dd52;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.gestionpersonnage.domain.dnd52.TraductionsSortsDD52;
import fr.gestionpersonnage.domain.dnd52.TraductionsReglesDD52;
import fr.gestionpersonnage.domain.dnd52.creation.TraductionsCreationDD52;
import java.util.*;
import java.util.regex.*;
import java.util.stream.Collectors;

/** Conversion à la lecture des sauvegardes D&D antérieures aux identifiants français. */
public final class FormatSauvegardeDD52 {
    private static final String VERSION = "versionIdentifiants";
    private static final Map<String,String> IDENTIFIANTS = Map.ofEntries(
        Map.<String,String>entry("STRENGTH", "FORCE"),
        Map.<String,String>entry("DEXTERITY", "DEXTERITE"),
        Map.<String,String>entry("WISDOM", "SAGESSE"),
        Map.<String,String>entry("CHARISMA", "CHARISME"),
        Map.<String,String>entry("CRIMINAL", "CRIMINEL"),
        Map.<String,String>entry("SOLDIER", "SOLDAT"),
        Map.<String,String>entry("CHARLATANT", "CHARLATAN"),
        Map.<String,String>entry("ALCHEMISTS_SUPPLIES", "MATERIEL_D_ALCHIMISTE"),
        Map.<String,String>entry("BREWERS_SUPPLIES", "MATERIEL_DE_BRASSEUR"),
        Map.<String,String>entry("CALLIGRAPHERS_SUPPLIES", "MATERIEL_DE_CALLIGRAPHE"),
        Map.<String,String>entry("CARPENTERS_TOOLS", "OUTILS_DE_CHARPENTIER"),
        Map.<String,String>entry("CARTOGRAPHERS_TOOLS", "OUTILS_DE_CARTOGRAPHE"),
        Map.<String,String>entry("COBBLERS_TOOLS", "OUTILS_DE_CORDONNIER"),
        Map.<String,String>entry("COOKS_UTENSILS", "USTENSILES_DE_CUISINIER"),
        Map.<String,String>entry("GLASSBLOWERS_TOOLS", "OUTILS_DE_SOUFFLEUR_DE_VERRE"),
        Map.<String,String>entry("JEWELERS_TOOLS", "OUTILS_DE_JOAILLIER"),
        Map.<String,String>entry("LEATHERWORKERS_TOOLS", "OUTILS_DE_TRAVAIL_DU_CUIR"),
        Map.<String,String>entry("MASONS_TOOLS", "OUTILS_DE_MACON"),
        Map.<String,String>entry("PAINTERS_SUPPLIES", "MATERIEL_DE_PEINTRE"),
        Map.<String,String>entry("POTTERS_TOOLS", "OUTILS_DE_POTIER"),
        Map.<String,String>entry("SMITHS_TOOLS", "OUTILS_DE_FORGERON"),
        Map.<String,String>entry("TINKERS_TOOLS", "OUTILS_DE_BRICOLEUR"),
        Map.<String,String>entry("WEAVERS_TOOLS", "OUTILS_DE_TISSERAND"),
        Map.<String,String>entry("WOODCARVERS_TOOLS", "OUTILS_DE_SCULPTEUR_SUR_BOIS"),
        Map.<String,String>entry("BAGPIPES", "CORNEMUSE"),
        Map.<String,String>entry("DRUM", "TAMBOUR"),
        Map.<String,String>entry("DULCIMER", "TYMPANON"),
        Map.<String,String>entry("FLUTE", "FLUTE"),
        Map.<String,String>entry("HORN", "COR"),
        Map.<String,String>entry("LUTE", "LUTH"),
        Map.<String,String>entry("LYRE", "LYRE"),
        Map.<String,String>entry("PAN_FLUTE", "FLUTE_DE_PAN"),
        Map.<String,String>entry("SHAWM", "CHALEMIE"),
        Map.<String,String>entry("VIOL", "VIOLE"),
        Map.<String,String>entry("DICE_SET", "JEU_DE_DES"),
        Map.<String,String>entry("DRAGONCHESS_SET", "JEU_D_ECHECS_DRACONIQUES"),
        Map.<String,String>entry("PLAYING_CARD_SET", "JEU_DE_CARTES"),
        Map.<String,String>entry("THREE_DRAGON_ANTE_SET", "JEU_DE_L_ANTE_DES_TROIS_DRAGONS"),
        Map.<String,String>entry("DISGUISE_KIT", "KIT_DE_DEGUISEMENT"),
        Map.<String,String>entry("FORGERY_KIT", "KIT_DE_CONTREFACON"),
        Map.<String,String>entry("HERBALISM_KIT", "KIT_D_HERBORISTE"),
        Map.<String,String>entry("NAVIGATORS_TOOLS", "OUTILS_DE_NAVIGATEUR"),
        Map.<String,String>entry("POISONERS_KIT", "KIT_D_EMPOISONNEUR"),
        Map.<String,String>entry("THIEVES_TOOLS", "OUTILS_DE_VOLEUR"),
        Map.<String,String>entry("ARTISANS_TOOLS", "OUTILS_D_ARTISAN"),
        Map.<String,String>entry("MUSICAL_INSTRUMENTS", "INSTRUMENTS_DE_MUSIQUE"),
        Map.<String,String>entry("GAMING_SET", "JEUX"),
        Map.<String,String>entry("MUSICIAN_INSTRUMENTS", "INSTRUMENTS_DE_MUSIQUE"),
        Map.<String,String>entry("ALERT", "VIGILANT"),
        Map.<String,String>entry("SAVAGE_ATTACKER", "ATTAQUANT_SAUVAGE"),
        Map.<String,String>entry("SKILLED", "DOUE"),
        Map.<String,String>entry("MAGIC_INITIATE", "INITIE_A_LA_MAGIE"),
        Map.<String,String>entry("MAGIC_INITIATE_CLERIC", "INITIE_A_LA_MAGIE_CLERC"),
        Map.<String,String>entry("MAGIC_INITIATE_DRUID", "INITIE_A_LA_MAGIE_DRUIDE"),
        Map.<String,String>entry("MAGIC_INITIATE_WIZARD", "INITIE_A_LA_MAGIE_MAGICIEN"),
        Map.<String,String>entry("MUSICIAN", "MUSICIEN"),
        Map.<String,String>entry("Faconneur", "FACONNEUR"),
        Map.<String,String>entry("TOUGH", "ROBUSTE"),
        Map.<String,String>entry("CLUB", "GOURDIN"),
        Map.<String,String>entry("DAGGER", "DAGUE"),
        Map.<String,String>entry("GREATCLUB", "MASSUE"),
        Map.<String,String>entry("HANDAXE", "HACHETTE"),
        Map.<String,String>entry("JAVELIN", "JAVELINE"),
        Map.<String,String>entry("LIGHT_HAMMER", "MARTEAU_LEGER"),
        Map.<String,String>entry("MACE", "MASSE_D_ARMES"),
        Map.<String,String>entry("QUARTERSTAFF", "BATON"),
        Map.<String,String>entry("SICKLE", "SERPE"),
        Map.<String,String>entry("SPEAR", "LANCE"),
        Map.<String,String>entry("DART", "FLECHETTE"),
        Map.<String,String>entry("LIGHT_CROSSBOW", "ARBALETE_LEGERE"),
        Map.<String,String>entry("SHORTBOW", "ARC_COURT"),
        Map.<String,String>entry("SLING", "FRONDE"),
        Map.<String,String>entry("BATTLEAXE", "HACHE_D_ARMES"),
        Map.<String,String>entry("FLAIL", "FLEAU_D_ARMES"),
        Map.<String,String>entry("GLAIVE", "COUTILLE"),
        Map.<String,String>entry("GREATAXE", "HACHE_A_DEUX_MAINS"),
        Map.<String,String>entry("GREATSWORD", "EPEE_A_DEUX_MAINS"),
        Map.<String,String>entry("HALBERD", "HALLEBARDE"),
        Map.<String,String>entry("LANCE", "LANCE_D_ARCON"),
        Map.<String,String>entry("LONGSWORD", "EPEE_LONGUE"),
        Map.<String,String>entry("MAUL", "MAILLET"),
        Map.<String,String>entry("MORNINGSTAR", "MORGENSTERN"),
        Map.<String,String>entry("PIKE", "PIQUE"),
        Map.<String,String>entry("RAPIER", "RAPIERE"),
        Map.<String,String>entry("SCIMITAR", "CIMETERRE"),
        Map.<String,String>entry("SHORTSWORD", "EPEE_COURTE"),
        Map.<String,String>entry("WARHAMMER", "MARTEAU_DE_GUERRE"),
        Map.<String,String>entry("WAR_PICK", "PIC_DE_GUERRE"),
        Map.<String,String>entry("WHIP", "FOUET"),
        Map.<String,String>entry("BLOWGUN", "SARBACANE"),
        Map.<String,String>entry("HAND_CROSSBOW", "ARBALETE_DE_POING"),
        Map.<String,String>entry("HEAVY_CROSSBOW", "ARBALETE_LOURDE"),
        Map.<String,String>entry("LONGBOW", "ARC_LONG"),
        Map.<String,String>entry("UNARMED", "MAINS_NUES"),
        Map.<String,String>entry("LEATHER", "CUIR"),
        Map.<String,String>entry("STUDDED_LEATHER", "CUIR_CLOUTE"),
        Map.<String,String>entry("CHAIN_SHIRT", "CHEMISE_DE_MAILLES"),
        Map.<String,String>entry("CHAIN_MAIL", "COTTE_DE_MAILLES"),
        Map.<String,String>entry("NONE", "AUCUNE"));
    private static final Map<String,String> EQUIPEMENT = Map.ofEntries(
        Map.<String,String>entry("Spear", "Lance"),
        Map.<String,String>entry("Mace", "Masse d’armes"),
        Map.<String,String>entry("Greatsword", "Épée à deux mains"),
        Map.<String,String>entry("Crowbar", "Pied-de-biche"),
        Map.<String,String>entry("Longbow", "Arc long"),
        Map.<String,String>entry("Parchment (8 sheets)", "Parchemin (8 feuilles)"),
        Map.<String,String>entry("Arrow", "Flèche"),
        Map.<String,String>entry("Pike", "Pique"),
        Map.<String,String>entry("Spellbook", "Grimoire"),
        Map.<String,String>entry("Studded Leather Armor", "Armure de cuir clouté"),
        Map.<String,String>entry("Shortsword", "Épée courte"),
        Map.<String,String>entry("Dart", "Fléchette"),
        Map.<String,String>entry("Arcane Focus (orb)", "Focaliseur arcanique (orbe)"),
        Map.<String,String>entry("Quiver", "Carquois"),
        Map.<String,String>entry("Warhammer", "Marteau de guerre"),
        Map.<String,String>entry("Arcane Focus", "Focaliseur arcanique"),
        Map.<String,String>entry("Whip", "Fouet"),
        Map.<String,String>entry("Calligrapher’s Supplies", "Matériel de calligraphe"),
        Map.<String,String>entry("Arcane Focus (Quarterstaff)", "Focaliseur arcanique (Bâton)"),
        Map.<String,String>entry("Traveler’s Clothes", "Vêtements de voyage"),
        Map.<String,String>entry("Holy Symbol", "Symbole sacré"),
        Map.<String,String>entry("Healer’s Kit", "Trousse de soins"),
        Map.<String,String>entry("Druidic Focus (Quarterstaff)", "Focaliseur druidique (Bâton)"),
        Map.<String,String>entry("Maul", "Maillet"),
        Map.<String,String>entry("Heavy Crossbow", "Arbalète lourde"),
        Map.<String,String>entry("Club", "Gourdin"),
        Map.<String,String>entry("Handaxe", "Hachette"),
        Map.<String,String>entry("Scholar’s Pack", "Sac d’érudit"),
        Map.<String,String>entry("Priest’s Pack", "Sac d’ecclésiastique"),
        Map.<String,String>entry("sprig of mistletoe", "branche de gui"),
        Map.<String,String>entry("Dagger", "Dague"),
        Map.<String,String>entry("crystal", "cristal"),
        Map.<String,String>entry("Leather Armor", "Armure de cuir"),
        Map.<String,String>entry("orb", "orbe"),
        Map.<String,String>entry("Parchment (10 sheets)", "Parchemin (10 feuilles)"),
        Map.<String,String>entry("Hand Crossbow", "Arbalète de poing"),
        Map.<String,String>entry("Shortbow", "Arc court"),
        Map.<String,String>entry("Chain Mail", "Cotte de mailles"),
        Map.<String,String>entry("Javelin", "Javeline"),
        Map.<String,String>entry("Longsword", "Épée longue"),
        Map.<String,String>entry("10 sheets", "10 feuilles"),
        Map.<String,String>entry("Lance", "Lance d’arçon"),
        Map.<String,String>entry("Flail", "Fléau d’armes"),
        Map.<String,String>entry("Book (occult lore)", "Livre (occultisme)"),
        Map.<String,String>entry("Music Instrument", "Instrument de musique"),
        Map.<String,String>entry("Rapier", "Rapière"),
        Map.<String,String>entry("8 sheets", "8 feuilles"),
        Map.<String,String>entry("Entertainer’s Pack", "Sac d’artiste"),
        Map.<String,String>entry("Arcane Focus (crystal)", "Focaliseur arcanique (cristal)"),
        Map.<String,String>entry("Sling", "Fronde"),
        Map.<String,String>entry("Blowgun", "Sarbacane"),
        Map.<String,String>entry("Greatclub", "Massue"),
        Map.<String,String>entry("Morningstar", "Morgenstern"),
        Map.<String,String>entry("Musical Instrument", "Instrument de musique"),
        Map.<String,String>entry("Battleaxe", "Hache d’armes"),
        Map.<String,String>entry("Druidic Focus", "Focaliseur druidique"),
        Map.<String,String>entry("Chain Shirt", "Chemise de mailles"),
        Map.<String,String>entry("Herbalism Kit", "Kit d’herboriste"),
        Map.<String,String>entry("Light Crossbow", "Arbalète légère"),
        Map.<String,String>entry("Light Hammer", "Marteau léger"),
        Map.<String,String>entry("Greataxe", "Hache à deux mains"),
        Map.<String,String>entry("Gaming Set", "Jeu"),
        Map.<String,String>entry("Thieves’ Tools", "Outils de voleur"),
        Map.<String,String>entry("Scimitar", "Cimeterre"),
        Map.<String,String>entry("Parchment", "Parchemin"),
        Map.<String,String>entry("Artisan’s Tools or Musical Instrument", "Outils d’artisan ou instrument de musique"),
        Map.<String,String>entry("Halberd", "Hallebarde"),
        Map.<String,String>entry("Dungeoneer’s Pack", "Sac d’exploration souterraine"),
        Map.<String,String>entry("War Pick", "Pic de guerre"),
        Map.<String,String>entry("Shield", "Bouclier"),
        Map.<String,String>entry("Druidic Focus (sprig of mistletoe)", "Focaliseur druidique (branche de gui)"),
        Map.<String,String>entry("Book (prayers)", "Livre (prières)"),
        Map.<String,String>entry("Book (history)", "Livre (histoire)"),
        Map.<String,String>entry("Glaive", "Coutille"),
        Map.<String,String>entry("Sickle", "Serpe"),
        Map.<String,String>entry("Quarterstaff", "Bâton"),
        Map.<String,String>entry("Pouch", "Bourse"),
        Map.<String,String>entry("Explorer’s Pack", "Sac d’explorateur"),
        Map.<String,String>entry("Burglar’s Pack", "Sac de cambrioleur"),
        Map.<String,String>entry("choice", "au choix"));
    private static final Pattern NOMS_EQUIPEMENT = Pattern.compile(EQUIPEMENT.keySet().stream()
            .sorted(Comparator.comparingInt(String::length).reversed().thenComparing(Comparator.naturalOrder()))
            .map(Pattern::quote).collect(Collectors.joining("|")));
    // Les textes saisis par le joueur et les descriptions de règles restent intacts.
    private static final Set<String> TEXTES = Set.of("nom", "name", "passe", "present", "apparence",
            "personnalite", "alignement", "genre", "conditions", "effet", "duree", "description",
            "characterClass", "species", "listeSorts", "classes");
    private static final Set<String> INVENTAIRES = Set.of("objets", "equipement", "armes");
    private static final Map<String,String> COMPETENCES = Map.ofEntries(
        Map.entry("ACROBATICS", "ACROBATIES"),
        Map.entry("ACROBATIC", "ACROBATIES"),
        Map.entry("ANIMAL_HANDLING", "DRESSAGE"),
        Map.entry("ARCANA", "ARCANES"),
        Map.entry("ATHLETICS", "ATHLETISME"),
        Map.entry("DECEPTION", "TROMPERIE"),
        Map.entry("HISTORY", "HISTOIRE"),
        Map.entry("INSIGHT", "INTUITION"),
        Map.entry("MEDICINE", "MEDECINE"),
        Map.entry("PERFORMANCE", "REPRESENTATION"),
        Map.entry("SLEIGHT_OF_HAND", "ESCAMOTAGE"),
        Map.entry("STEALTH", "DISCRETION"),
        Map.entry("SURVIVAL", "SURVIE"));
    private static final Map<String,String> GROUPES_ARMES = Map.ofEntries(
        Map.entry("SIMPLE", "ARMES_COURANTES"),
        Map.entry("MARTIAL", "ARMES_DE_GUERRE"),
        Map.entry("MARTIAL_LIGHT", "ARMES_DE_GUERRE_LEGERES"),
        Map.entry("MARTIAL_FINESSE_OR_LIGHT", "ARMES_DE_GUERRE_FINESSE_OU_LEGERES"));
    private static final Map<String,String> FORMATIONS_ARMURES = Map.ofEntries(
        Map.entry("LIGHT", "ARMURES_LEGERES"),
        Map.entry("MEDIUM", "ARMURES_INTERMEDIAIRES"),
        Map.entry("HEAVY", "ARMURES_LOURDES"),
        Map.entry("SHIELD", "BOUCLIERS"));
    private static final Map<String,String> BOTTES = Map.ofEntries(
        Map.entry("CLEAVE", "ENCHAINEMENT"),
        Map.entry("GRAZE", "ECORCHURE"),
        Map.entry("NICK", "ENTAILLE"),
        Map.entry("PUSH", "POUSSEE"),
        Map.entry("SAP", "SAPE"),
        Map.entry("SLOW", "RALENTISSEMENT"),
        Map.entry("TOPPLE", "RENVERSEMENT"),
        Map.entry("VEX", "CONTRARIETE"));
    private static final Set<String> CHAMPS_COMPETENCES = Set.of("competencesClasse", "competencesMaitrisees",
            "competencesProposees", "competencesEspece", "competences", "expertises", "maitrises");
    private FormatSauvegardeDD52() { }

    public static String ecrire(ObjectMapper json, Object valeur) throws JsonProcessingException {
        ObjectNode racine = json.valueToTree(valeur);
        racine.put(VERSION, 6);
        return json.writeValueAsString(racine);
    }

    public static <T> T lire(ObjectMapper json, String valeur, Class<T> type) throws JsonProcessingException {
        JsonNode racine = json.readTree(valeur);
        if (racine instanceof ObjectNode objet) {
            JsonNode version = objet.remove(VERSION);
            if (version != null && (!version.isIntegralNumber() || !version.canConvertToInt()
                    || version.intValue() < 2 || version.intValue() > 6))
                throw new IllegalStateException("Version des identifiants D&D non prise en charge : " + version);
            if (version == null) racine = convertir(json, objet, "");
            if (version == null || version.intValue() == 2) racine = convertirMaitrises(json, racine, "");
            if (version == null || version.intValue() < 4) racine = convertirSorts(json, racine, "");
            if (version == null || version.intValue() < 5) racine = convertirOrigines(json, racine, "");
            if (version == null || version.intValue() < 6) racine = convertirRegles(json, racine, "");
        }
        return json.treeToValue(racine, type);
    }

    /** Conversion par rôle du champ : aucune substitution dans un récit, un nom ou un identifiant d'extension. */
    private static JsonNode convertirRegles(ObjectMapper json, JsonNode valeur, String champ) {
        if (TEXTES.contains(champ)) return valeur;
        if (valeur.isObject()) {
            var resultat = json.createObjectNode();
            valeur.properties().forEach(e -> {
                String cle = e.getKey();
                if (champ.equals("reserves")) cle = TraductionsReglesDD52.ressource(cle);
                if (champ.equals("heritages")) cle = TraductionsReglesDD52.ANCIENS_HERITAGES.getOrDefault(cle, cle);
                JsonNode enfant = e.getValue();
                if (e.getKey().equals("identifiant") && enfant.isTextual()) {
                    String id = enfant.textValue();
                    if (Set.of("effets", "magie").contains(champ)) id = sourceOuCapacite(id);
                    if (Set.of("heritage", "optionHeritage").contains(champ)) id = TraductionsReglesDD52.ANCIENS_HERITAGES.getOrDefault(id, id);
                    resultat.put(cle, id);
                } else resultat.set(cle, convertirRegles(json, enfant, champ.equals("heritages") && enfant.isObject() ? "optionHeritage" : e.getKey()));
            });
            return resultat;
        }
        if (valeur.isArray()) {
            var resultat = json.createArrayNode(); valeur.forEach(v -> resultat.add(convertirRegles(json, v, champ))); return resultat;
        }
        if (valeur.isTextual()) {
            String v = valeur.textValue(); Map<String,String> traductions = Map.of();
            if (Set.of("aptitudesClasse", "aptitudesNiveau1", "traits", "traitsEspece", "invocation", "invocations", "invocationsNiveau1").contains(champ)) traductions = TraductionsReglesDD52.ANCIENS_CAPACITES;
            else if ("proprietes".equals(champ)) traductions = TraductionsReglesDD52.ANCIENS_PROPRIETES_ARMES;
            else if (Set.of("resistances", "resistance", "resistancesActives", "typeDegats").contains(champ)) traductions = TraductionsReglesDD52.ANCIENS_TYPES_DEGATS;
            else if (champ.equals("avantagesSauvegarde")) traductions = TraductionsReglesDD52.ANCIENS_ETATS;
            else if (Set.of("taille", "taillesProposees").contains(champ)) traductions = TraductionsReglesDD52.ANCIENS_TAILLES;
            else if (champ.equals("typeCreature")) traductions = TraductionsReglesDD52.ANCIENS_TYPES_CREATURE;
            else if (champ.equals("heritage")) traductions = TraductionsReglesDD52.ANCIENS_HERITAGES;
            else if (Set.of("ressource", "reserveGratuite").contains(champ)) return json.getNodeFactory().textNode(TraductionsReglesDD52.ressource(v));
            else if (champ.equals("action")) return json.getNodeFactory().textNode(java.util.Arrays.stream(v.split(" / "))
                    .map(a -> TraductionsReglesDD52.ANCIENS_ACTIONS.getOrDefault(a, a)).collect(Collectors.joining(" / ")));
            return json.getNodeFactory().textNode(traductions.getOrDefault(v, v));
        }
        return valeur;
    }
    private static String sourceOuCapacite(String id) {
        if (id.startsWith("SPECIES_")) return "MAGIE_ESPECE_" + id.substring("SPECIES_".length());
        return TraductionsReglesDD52.ANCIENS_CAPACITES.getOrDefault(id, id);
    }

    private static JsonNode convertirOrigines(ObjectMapper json, JsonNode valeur, String champ) {
        if (valeur.isObject()) {
            var resultat = json.createObjectNode();
            valeur.properties().forEach(e -> {
                JsonNode v = e.getValue();
                if (champ.equals("effets") && e.getKey().equals("identifiant") && v.isTextual()) {
                    String id = v.textValue();
                    id = TraductionsCreationDD52.ANCIENS_CHOIX.getOrDefault(id, id);
                    if (Set.of("DRUIDIC", "THIEVES_CANT").contains(id)) id = TraductionsCreationDD52.ANCIENNES_LANGUES.get(id);
                    resultat.put(e.getKey(), id);
                } else resultat.set(e.getKey(), convertirOrigines(json, v, e.getKey()));
            });
            return resultat;
        }
        if (valeur.isArray()) {
            var resultat = json.createArrayNode(); valeur.forEach(v -> resultat.add(convertirOrigines(json, v, champ))); return resultat;
        }
        if (valeur.isTextual()) {
            String v = valeur.textValue();
            if (Set.of("langues", "languesChoisies", "languesFixes", "langueRoublard").contains(champ))
                v = TraductionsCreationDD52.ANCIENNES_LANGUES.getOrDefault(v, v);
            else if (champ.equals("alignement")) v = TraductionsCreationDD52.ANCIENS_ALIGNEMENTS.getOrDefault(v, v);
            else if (Set.of("ordre", "ordres", "styleCombat", "stylesCombat", "aptitudesClasse", "aptitudesNiveau1").contains(champ)) {
                v = TraductionsCreationDD52.ANCIENS_CHOIX.getOrDefault(v, v);
                if (Set.of("DRUIDIC", "THIEVES_CANT").contains(v)) v = TraductionsCreationDD52.ANCIENNES_LANGUES.get(v);
            }
            return json.getNodeFactory().textNode(v);
        }
        return valeur;
    }

    private static final Set<String> CHAMPS_SORTS = Set.of("sorts", "toursDeMagie", "prepares", "grimoire",
            "toursDuTome", "rituelsDuTome", "sortNiveau1", "toujoursPrepares", "sortsPrepares");

    private static JsonNode convertirSorts(ObjectMapper json, JsonNode valeur, String champ) {
        if (TEXTES.contains(champ)) return valeur;
        if (valeur.isObject()) {
            var resultat = json.createObjectNode();
            valeur.properties().forEach(e -> {
                String cle = champ.equals("reserves") && e.getKey().equals("HUNTERS_MARK") ? "MARQUE_DU_CHASSEUR" : e.getKey();
                resultat.set(cle, convertirSorts(json, e.getValue(), e.getKey()));
            });
            return resultat;
        }
        if (valeur.isArray()) {
            var resultat = json.createArrayNode(); valeur.forEach(v -> resultat.add(convertirSorts(json, v, champ))); return resultat;
        }
        if (valeur.isTextual() && CHAMPS_SORTS.contains(champ))
            return json.getNodeFactory().textNode(TraductionsSortsDD52.ANCIENS_IDENTIFIANTS.getOrDefault(valeur.textValue(), valeur.textValue()));
        if (valeur.isTextual() && Set.of("ressource", "reserveGratuite").contains(champ) && valeur.textValue().equals("HUNTERS_MARK"))
            return json.getNodeFactory().textNode("MARQUE_DU_CHASSEUR");
        return valeur;
    }

    private static JsonNode convertirMaitrises(ObjectMapper json, JsonNode valeur, String champ) {
        if (TEXTES.contains(champ)) return valeur;
        if (valeur.isObject()) {
            var resultat = json.createObjectNode();
            valeur.properties().forEach(e -> {
                String cle = champ.equals("bonusCompetences") ? COMPETENCES.getOrDefault(e.getKey(), e.getKey()) : e.getKey();
                JsonNode enfant = e.getValue();
                if (enfant.isTextual() && (champ.equals("bottesArmes")
                        || champ.equals("effets") && e.getKey().equals("identifiant"))) {
                    resultat.put(cle, BOTTES.getOrDefault(enfant.textValue(), enfant.textValue()));
                } else resultat.set(cle, convertirMaitrises(json, enfant, e.getKey()));
            });
            return resultat;
        }
        if (valeur.isArray()) {
            var resultat = json.createArrayNode();
            valeur.forEach(v -> resultat.add(convertirMaitrises(json, v, champ)));
            return resultat;
        }
        if (valeur.isTextual()) {
            String texte = valeur.textValue();
            if (CHAMPS_COMPETENCES.contains(champ)) texte = COMPETENCES.getOrDefault(texte, texte);
            if (Set.of("maitrises", "maitrisesArmes", "categorie").contains(champ)) texte = GROUPES_ARMES.getOrDefault(texte, texte);
            if (champ.equals("formationsArmures")) texte = FORMATIONS_ARMURES.getOrDefault(texte, texte);
            if (champ.equals("botte")) texte = BOTTES.getOrDefault(texte, texte);
            return json.getNodeFactory().textNode(texte);
        }
        return valeur;
    }

    private static String identifiant(String valeur) {
        if (valeur.matches("MAGIC_INITIATE_[0-9]+"))
            return "INITIE_A_LA_MAGIE_" + valeur.substring("MAGIC_INITIATE_".length());
        return IDENTIFIANTS.getOrDefault(valeur, valeur);
    }

    private static JsonNode convertir(ObjectMapper json, JsonNode valeur, String champ) {
        if (TEXTES.contains(champ)) return valeur;
        if (valeur.isObject()) {
            var resultat = json.createObjectNode();
            valeur.properties().forEach(e -> {
                JsonNode enfant = e.getValue();
                if (e.getKey().equals("identifiant") && Set.of("classe", "espece").contains(champ)) {
                    resultat.set(e.getKey(), enfant);
                } else if (enfant.isTextual() && (e.getKey().equals("background")
                        || e.getKey().equals("identifiant") && champ.equals("historique"))) {
                    String id = enfant.textValue();
                    resultat.put(e.getKey(), Set.of("CRIMINAL", "SOLDIER", "CHARLATANT").contains(id) ? identifiant(id) : id);
                } else resultat.set(identifiant(e.getKey()), convertir(json, enfant, e.getKey()));
            });
            return resultat;
        }
        if (valeur.isArray()) {
            var resultat = json.createArrayNode();
            valeur.forEach(v -> resultat.add(convertir(json, v, champ)));
            return resultat;
        }
        if (valeur.isTextual()) {
            String texte = valeur.textValue();
            if (INVENTAIRES.contains(champ)) {
                // Les outils choisis sont stockés sous forme d'identifiants dans l'inventaire.
                texte = IDENTIFIANTS.containsKey(texte) ? identifiant(texte) : NOMS_EQUIPEMENT.matcher(texte)
                        .replaceAll(m -> Matcher.quoteReplacement(EQUIPEMENT.get(m.group())));
            } else texte = identifiant(texte);
            return json.getNodeFactory().textNode(texte);
        }
        return valeur;
    }
}
