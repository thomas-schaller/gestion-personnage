package fr.gestionpersonnage.domain.dnd52;

import fr.gestionpersonnage.domain.dnd52.creation.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TestFrancisationDD52 {
    @Test void tousLesChoixEtProfilsDeCombatOntUnNomFrancais() {
        var noms = TraductionsReglesDD52.NOMS_CAPACITES;
        var catalogue = CatalogueCreationDD52.manuelJoueur();
        for (var classe : catalogue.classes()) {
            for (var id : classe.configuration().aptitudesNiveau1()) assertTrue(noms.containsKey(id),id);
            for (var id : classe.configuration().profilCapacites().invocations()) assertTrue(noms.containsKey(id),id);
        }
        for (var espece : catalogue.especes()) {
            var config = espece.configuration();
            assertTrue(TraductionsReglesDD52.NOMS_TYPES_CREATURE.containsKey(config.typeCreature()));
            for (var taille : config.taillesProposees()) assertTrue(TraductionsReglesDD52.NOMS_TAILLES.containsKey(taille),taille);
            for (var id : config.traits()) assertTrue(noms.containsKey(id),id);
            for (var id : config.avantagesSauvegarde()) assertTrue(TraductionsReglesDD52.NOMS_ETATS.containsKey(id) || Arrays.stream(CaracteristiqueDD52.values()).anyMatch(car -> car.name().equals(id)),id);
            for (var heritage : config.heritages().values()) {
                for (var id : heritage.traits()) assertTrue(noms.containsKey(id),id);
                for (var id : heritage.resistances()) assertTrue(TraductionsReglesDD52.NOMS_TYPES_DEGATS.containsKey(id),id);
            }
        }
        for (var arme : CatalogueArmesDD52.ARMES.values()) {
            assertTrue(TraductionsReglesDD52.NOMS_TYPES_DEGATS.containsKey(arme.profil().typeDegats()));
            for (var id : arme.profil().proprietes()) assertTrue(TraductionsReglesDD52.NOMS_PROPRIETES_ARMES.containsKey(id),id);
        }
        for (var effet : CatalogueEffetsDD52.EFFETS.values()) {
            assertEquals(noms.get(effet.identifiant()),effet.nom(),effet.identifiant());
            assertFalse(effet.nom().contains("_"));
            for (var action : effet.action().split(" / ")) assertTrue(TraductionsReglesDD52.NOMS_ACTIONS.containsKey(action),action);
            if (effet.ressource()!=null) assertTrue(TraductionsReglesDD52.nomsRessources().containsKey(effet.ressource()),effet.ressource());
        }
    }
    @Test void lesSourcesDeMagieAffichentUnNomEtGardentLesCalculsEtRessources() {
        var f = ExemplesCreationDD52.complete("WARLOCK").finaliser();
        assertEquals("Occultiste",f.mecanique().magie().getFirst().nom());
        assertTrue(f.mecanique().reserves().containsKey("EMPLACEMENTS_DE_PACTE"));
        assertEquals("Magie d’espèce : Elfe",TraductionsReglesDD52.nomSource("MAGIE_ESPECE_ELF"));
        assertEquals("Armure d’ombres",TraductionsReglesDD52.nomSource("ARMURE_D_OMBRES"));
        assertEquals("Initié à la magie (Clerc)",TraductionsReglesDD52.nomSource("INITIE_A_LA_MAGIE_CLERC"));
        assertEquals("Polyvalente",TraductionsReglesDD52.NOMS_PROPRIETES_ARMES.get("POLYVALENTE"));
        assertEquals("Polyvalent",CatalogueEffetsDD52.effet("POLYVALENT").nom());
    }
}
