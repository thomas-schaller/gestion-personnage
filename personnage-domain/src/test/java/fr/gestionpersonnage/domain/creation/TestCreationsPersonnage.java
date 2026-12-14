package fr.gestionpersonnage.domain.creation;

import fr.gestionpersonnage.domain.ViolationRegles;
import fr.gestionpersonnage.domain.anneauunique2.FabriqueSysteme;
import fr.gestionpersonnage.domain.anneauunique2.Vocation;
import fr.gestionpersonnage.domain.anneauunique2.creation.CatalogueCulturesCreation;
import fr.gestionpersonnage.domain.anneauunique2.creation.Choix;
import fr.gestionpersonnage.domain.anneauunique2.creation.Origine;
import fr.gestionpersonnage.domain.dnd52.ClassePersonnageDD52;
import fr.gestionpersonnage.domain.dnd52.EspeceDD52;
import fr.gestionpersonnage.domain.dnd52.FabriqueSystemeDD52e;
import fr.gestionpersonnage.domain.dnd52.HistoriqueDD52;
import fr.gestionpersonnage.domain.dnd52.creation.CaracteristiquesDD52;
import fr.gestionpersonnage.domain.dnd52.creation.ChoixDD52;
import fr.gestionpersonnage.domain.dnd52.creation.CreationPersonnageDD52;
import fr.gestionpersonnage.domain.dnd52.creation.EtapeCreationDD52;
import fr.gestionpersonnage.domain.dnd52.creation.FabriqueCreationPersonnageDD52;
import fr.gestionpersonnage.domain.dnd52.creation.OrigineDD52;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import static fr.gestionpersonnage.domain.dnd52.CaracteristiqueDD52.CHARISME;
import static fr.gestionpersonnage.domain.dnd52.CaracteristiqueDD52.CONSTITUTION;
import static fr.gestionpersonnage.domain.dnd52.CaracteristiqueDD52.DEXTERITE;
import static fr.gestionpersonnage.domain.dnd52.CaracteristiqueDD52.INTELLIGENCE;
import static fr.gestionpersonnage.domain.dnd52.CaracteristiqueDD52.FORCE;
import static fr.gestionpersonnage.domain.dnd52.CaracteristiqueDD52.SAGESSE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TestCreationsPersonnage {
    private static final CatalogueCulturesCreation CULTURES = CatalogueCulturesCreation.livreDeBase();
    private static final Instant INSTANT = Instant.parse("2026-12-11T00:00:00Z");

    private static OrigineDD52 origineDD52() {
        return new OrigineDD52(ClassePersonnageDD52.FIGHTER,
                EspeceDD52.DWARF, HistoriqueDD52.SOLDAT);
    }

    private static CaracteristiquesDD52 caracteristiquesDD52() {
        return new CaracteristiquesDD52(Map.of(FORCE, 15, DEXTERITE, 14,
                CONSTITUTION, 13, INTELLIGENCE, 12, SAGESSE, 10, CHARISME, 8), Map.of(FORCE, 2, CONSTITUTION, 1));
    }

    @Test
    void lesFabriquesDemarrentDesCreationsDuBonJeuSansChoixInitiaux() {
        CreationPersonnage dd52 = new FabriqueCreationPersonnageDD52().creer(UUID.randomUUID(), "Aria", INSTANT);
        CreationPersonnage anneauUnique = new fr.gestionpersonnage.domain.anneauunique2.creation.FabriqueCreationPersonnageAnneauUnique2().creer(UUID.randomUUID(), "Bilbo", INSTANT);
        assertInstanceOf(CreationPersonnageDD52.class, dd52);
        assertInstanceOf(fr.gestionpersonnage.domain.anneauunique2.creation.CreationPersonnageAnneauUnique2.class, anneauUnique);
        assertSame(FabriqueSystemeDD52e.INSTANCE.getSysteme(), dd52.system());
        assertSame(FabriqueSysteme.INSTANCE.getSysteme(), anneauUnique.system());
        assertEquals(EtapeCreationDD52.CLASSE, dd52.nextStep());
        assertEquals(fr.gestionpersonnage.domain.anneauunique2.creation.EtapeCreation.CULTURE, anneauUnique.nextStep());
        for (var creation : new CreationPersonnage[]{dd52, anneauUnique}) {
            assertEquals(0, creation.version());
            assertEquals(StatutCreationPersonnage.DRAFT, creation.status());
            assertFalse(creation.noyauComplet());
        }
    }

    @Test
    void laCreationDD52ConserveLesCaracteristiquesLorsDUnChoixOrigineCompatible() {
        var brouillon = new FabriqueCreationPersonnageDD52().creer(UUID.randomUUID(), "Aria", INSTANT);
        assertThrows(ViolationRegles.class, () -> brouillon.choisirCaracteristiques(caracteristiquesDD52(), INSTANT));
        var origine = brouillon.choisirOrigine(origineDD52(), INSTANT.plusSeconds(1));
        var complete = origine.choisirCaracteristiques(caracteristiquesDD52(), INSTANT.plusSeconds(2));
        CreationPersonnage validee = complete.validateCore(INSTANT.plusSeconds(3));
        assertEquals(13, complete.calculerValeurs().baseHitPoints());
        assertEquals(EtapeCreationDD52.MAITRISES_HISTORIQUE, validee.nextStep());
        assertEquals(3, validee.version());
        var modifiee = assertInstanceOf(CreationPersonnageDD52.class, validee).choisirOrigine(origineDD52(), INSTANT.plusSeconds(4));
        assertEquals(EtapeCreationDD52.MAITRISES_HISTORIQUE, modifiee.nextStep());
        assertEquals(StatutCreationPersonnage.DRAFT, modifiee.status());
        org.junit.jupiter.api.Assertions.assertNotNull(modifiee.details().abilities());
        assertEquals(13, modifiee.calculerValeurs().baseHitPoints());
        org.junit.jupiter.api.Assertions.assertTrue(brouillon.noyauComplet());
        assertSame(brouillon, modifiee);
        assertEquals(4, brouillon.version());
    }

    @Test
    void lesOperationsCommunesPreserventLeTypeEtLesChoixDeChaqueJeu() {
        var dd52 = new FabriqueCreationPersonnageDD52().creer(UUID.randomUUID(), "Aria", INSTANT)
                .choisirOrigine(origineDD52(), INSTANT).choisirCaracteristiques(caracteristiquesDD52(), INSTANT);
        var anneauUnique = new fr.gestionpersonnage.domain.anneauunique2.creation.FabriqueCreationPersonnageAnneauUnique2().creer(UUID.randomUUID(), "Bilbo", INSTANT)
                .choisirOrigine(new Origine(CULTURES.pourIdentifiant("HOBBITS"), Vocation.TREASURE_HUNTER), INSTANT)
                .choisirAttributs(1, INSTANT);
        for (CreationPersonnage creation : new CreationPersonnage[]{dd52, anneauUnique}) {
            long versionInitiale = creation.version();
            CreationPersonnage validee = creation.validateCore(INSTANT.plusSeconds(1));
            CreationPersonnage renommee = validee.rename("Nouveau nom", INSTANT.plusSeconds(2));
            assertEquals(creation.getClass(), renommee.getClass());
            assertEquals(creation.id(), renommee.id());
            assertEquals(creation.createdAt(), renommee.createdAt());
            assertEquals(StatutCreationPersonnage.CORE_VALIDATED, renommee.status());
            assertEquals(creation instanceof CreationPersonnageDD52 ? EtapeCreationDD52.MAITRISES_HISTORIQUE
                    : fr.gestionpersonnage.domain.anneauunique2.creation.EtapeCreation.RANGS_COMPETENCES, renommee.nextStep());
            assertSame(creation, renommee);
            assertEquals(versionInitiale + 2, renommee.version());
        }
        assertEquals(21, anneauUnique.calculerValeurs().endurance());
        assertEquals(dd52.details(), assertInstanceOf(CreationPersonnageDD52.class, dd52.rename("Autre", INSTANT)).details());
    }

    @Test
    void laReconstitutionNePermetPasDeValiderUnNoyauIncomplet() {
        var metadonnees = MetadonneesCreationPersonnage.brouillon(UUID.randomUUID(), "Test", INSTANT).valider(INSTANT);
        assertThrows(ViolationRegles.class, () -> new CreationPersonnageDD52(metadonnees, new ChoixDD52(null, null)));
        assertThrows(ViolationRegles.class, () -> new fr.gestionpersonnage.domain.anneauunique2.creation.CreationPersonnageAnneauUnique2(metadonnees, new Choix(null, null)));
    }
}
