package fr.gestionpersonnage.domain.creation;

import fr.gestionpersonnage.domain.ViolationRegles;
import fr.gestionpersonnage.domain.anneauunique2.Attributs;
import fr.gestionpersonnage.domain.anneauunique2.SeuilsReussite;
import fr.gestionpersonnage.domain.anneauunique2.Vocation;
import fr.gestionpersonnage.domain.anneauunique2.creation.CatalogueCulturesCreation;
import fr.gestionpersonnage.domain.anneauunique2.creation.Choix;
import fr.gestionpersonnage.domain.anneauunique2.creation.CultureCreation;
import fr.gestionpersonnage.domain.anneauunique2.creation.Origine;
import fr.gestionpersonnage.domain.anneauunique2.creation.ReglesCreation;
import fr.gestionpersonnage.domain.anneauunique2.creation.ValeursCalculees;
import fr.gestionpersonnage.domain.dnd52.CaracteristiqueDD52;
import fr.gestionpersonnage.domain.dnd52.ClassePersonnageDD52;
import fr.gestionpersonnage.domain.dnd52.EspeceDD52;
import fr.gestionpersonnage.domain.dnd52.HistoriqueDD52;
import fr.gestionpersonnage.domain.dnd52.creation.CaracteristiquesDD52;
import fr.gestionpersonnage.domain.dnd52.creation.ChoixDD52;
import fr.gestionpersonnage.domain.dnd52.creation.DonjonsEtDragons;
import fr.gestionpersonnage.domain.dnd52.creation.OrigineDD52;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;

import java.time.Instant;
import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

import static fr.gestionpersonnage.domain.dnd52.CaracteristiqueDD52.CHARISME;
import static fr.gestionpersonnage.domain.dnd52.CaracteristiqueDD52.CONSTITUTION;
import static fr.gestionpersonnage.domain.dnd52.CaracteristiqueDD52.DEXTERITE;
import static fr.gestionpersonnage.domain.dnd52.CaracteristiqueDD52.INTELLIGENCE;
import static fr.gestionpersonnage.domain.dnd52.CaracteristiqueDD52.FORCE;
import static fr.gestionpersonnage.domain.dnd52.CaracteristiqueDD52.SAGESSE;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TestReglesPersonnages {
    private static final CatalogueCulturesCreation CULTURES = CatalogueCulturesCreation.livreDeBase();
    private static final Instant NOW = Instant.parse("2026-12-11T00:00:00Z");

    private static Map<CaracteristiqueDD52, Integer> scores() {
        return Map.of(FORCE, 15, DEXTERITE, 14, CONSTITUTION, 13,
                INTELLIGENCE, 12, SAGESSE, 10, CHARISME, 8);
    }

    @ParameterizedTest
    @org.junit.jupiter.params.provider.MethodSource("classesDD52")
    void levelOneHitPointsUseClassDieAndConstitution(ClassePersonnageDD52 characterClass) {
        var details = new ChoixDD52(new OrigineDD52(characterClass, EspeceDD52.HUMAN, HistoriqueDD52.SOLDAT),
                new CaracteristiquesDD52(scores(), Map.of(FORCE, 2, CONSTITUTION, 1)));
        var stats = DonjonsEtDragons.calculate(details);
        assertEquals(17, stats.scores().get(FORCE));
        assertEquals(3, stats.modifiers().get(FORCE));
        assertEquals(-1, stats.modifiers().get(CHARISME));
        assertEquals(characterClass.hitDie() + 2, stats.baseHitPoints());
        assertEquals(2, stats.proficiencyBonus());
        assertEquals(12, stats.baseUnarmoredArmorClass());
    }

    @Test
    void dwarfAddsOneHitPointAndThreeBonusesAreSupported() {
        var details = new ChoixDD52(new OrigineDD52(ClassePersonnageDD52.FIGHTER, EspeceDD52.DWARF, HistoriqueDD52.SOLDAT),
                new CaracteristiquesDD52(scores(), Map.of(FORCE, 1, DEXTERITE, 1, CONSTITUTION, 1)));
        assertEquals(13, DonjonsEtDragons.calculate(details).baseHitPoints());
        assertEquals(15, DonjonsEtDragons.calculate(details).scores().get(DEXTERITE));
    }

    @Test
    void rejectsDuplicateArrayValuesAndBonusesOutsideBackground() {
        var duplicate = new EnumMap<>(scores());
        duplicate.put(CHARISME, 15);
        assertThrows(ViolationRegles.class, () -> new CaracteristiquesDD52(duplicate, Map.of(FORCE, 2, CONSTITUTION, 1)));
        var abilities = new CaracteristiquesDD52(scores(), Map.of(INTELLIGENCE, 2, CONSTITUTION, 1));
        assertThrows(ViolationRegles.class, () -> new ChoixDD52(
                new OrigineDD52(ClassePersonnageDD52.FIGHTER, EspeceDD52.HUMAN, HistoriqueDD52.SOLDAT), abilities));
    }

    @Test
    void rejectsInvalidBonusTotalsAndIncompleteInputs() {
        assertThrows(ViolationRegles.class, () -> new CaracteristiquesDD52(scores(), Map.of(FORCE, 2)));
        assertThrows(ViolationRegles.class, () -> new CaracteristiquesDD52(scores(), Map.of(FORCE, 3)));
        assertThrows(ViolationRegles.class, () -> new CaracteristiquesDD52(null, null));
        assertThrows(ViolationRegles.class, () -> new OrigineDD52(null, null, null));
    }

    static java.util.stream.Stream<ClassePersonnageDD52> classesDD52() { return fr.gestionpersonnage.domain.dnd52.creation.CatalogueCreationDD52.srd().classes().stream(); }

    static java.util.stream.Stream<CultureCreation> cultures() { return CULTURES.toutes().stream(); }

    @ParameterizedTest
    @org.junit.jupiter.params.provider.MethodSource("cultures")
    void calculatesEveryCulturalAttributeSet(CultureCreation culture) {
        for (int set = 1; set <= 6; set++) {
            var stats = ReglesCreation.calculate(new Choix(new Origine(culture, Vocation.WARDEN), set));
            assertNotNull(stats);
            assertNotNull(stats.attributes());
            assertNotNull(stats.targetNumbers());
            assertEquals(20 - stats.attributes().corps(), stats.targetNumbers().corps());
            assertEquals(20 - stats.attributes().coeur(), stats.targetNumbers().coeur());
            assertEquals(20 - stats.attributes().esprit(), stats.targetNumbers().esprit());
            assertEquals(1, stats.valour());
            assertEquals(1, stats.wisdom());
        }
    }

    @Test
    void culturalDerivedStatsDifferAndProfilesAreBounded() {
        var barding = new Origine(CULTURES.pourIdentifiant("BARDINGS"), Vocation.CAPTAIN);
        var hobbit = new Origine(CULTURES.pourIdentifiant("HOBBITS"), Vocation.TREASURE_HUNTER);
        assertEquals(new ValeursCalculees(new Attributs(5, 7, 2), new SeuilsReussite(15, 13, 18),
                25, 15, 14, 1, 1), ReglesCreation.calculate(new Choix(barding, 1)));
        var valeursHobbit = ReglesCreation.calculate(new Choix(hobbit, 1));
        assertNotNull(valeursHobbit);
        assertEquals(21, valeursHobbit.endurance());
        assertEquals(16, valeursHobbit.hope());
        assertThrows(ViolationRegles.class, () -> new Choix(barding, 0));
        assertThrows(ViolationRegles.class, () -> new Choix(hobbit, 7));
        assertThrows(ViolationRegles.class, () -> new Choix(null, 1));
    }

    @Test
    void draftCannotBeValidatedBeforeSupportedStepsAreComplete() {
        var sheet = new fr.gestionpersonnage.domain.anneauunique2.creation.FabriqueCreationPersonnageAnneauUnique2().creer(UUID.randomUUID(), " Bilbo ", NOW);
        assertEquals("Bilbo", sheet.name());
        assertEquals(fr.gestionpersonnage.domain.anneauunique2.creation.EtapeCreation.CULTURE, sheet.nextStep());
        assertThrows(ViolationRegles.class, () -> sheet.validateCore(NOW));
        assertThrows(ViolationRegles.class, () -> sheet.choisirAttributs(1, NOW));
        assertThrows(ViolationRegles.class, () -> sheet.rename(" ", NOW));
        assertThrows(ViolationRegles.class, () -> sheet.rename("x".repeat(121), NOW));
    }
}
