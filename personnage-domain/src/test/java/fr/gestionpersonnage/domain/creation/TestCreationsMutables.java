package fr.gestionpersonnage.domain.creation;

import fr.gestionpersonnage.domain.ViolationRegles;
import fr.gestionpersonnage.domain.anneauunique2.FabriqueSysteme;
import fr.gestionpersonnage.domain.anneauunique2.Vocation;
import fr.gestionpersonnage.domain.anneauunique2.creation.CatalogueCulturesCreation;
import fr.gestionpersonnage.domain.anneauunique2.creation.ChoixCulture;
import fr.gestionpersonnage.domain.anneauunique2.creation.ChoixProfilAttributs;
import fr.gestionpersonnage.domain.anneauunique2.creation.ChoixVocation;
import fr.gestionpersonnage.domain.anneauunique2.creation.EtapeCreation;
import fr.gestionpersonnage.domain.dnd52.ClassePersonnageDD52;
import fr.gestionpersonnage.domain.dnd52.FabriqueSystemeDD52e;
import fr.gestionpersonnage.domain.dnd52.creation.ChoixClasse;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class TestCreationsMutables {
    private static final Instant INSTANT = Instant.parse("2026-12-11T00:00:00Z");

    @Test
    void lesDecisionsEnrichissentLaMemeInstanceSansProduireUneFicheIncomplete() {
        var creation = FabriqueSysteme.INSTANCE.commencerCreation();
        var culture = CatalogueCulturesCreation.livreDeBase().pourIdentifiant("HOBBITS");
        creation.appliquerChoix(new ChoixCulture(culture), INSTANT);
        creation.appliquerChoix(new ChoixProfilAttributs(1), INSTANT);
        creation.appliquerChoix(new ChoixVocation(Vocation.WARDEN), INSTANT);
        assertSame(culture, creation.details().origin().culture());
        assertEquals(21, creation.calculerValeurs().endurance());
        assertEquals(3, creation.version());
        assertSame(creation, creation.validateCore(INSTANT));
        assertFalse(creation.estTerminee());
        assertThrows(ViolationRegles.class, creation::finaliser);
    }

    @Test
    void uneDecisionInvalideNeChangeNiLesDonneesNiLaVersion() {
        var creation = FabriqueSysteme.INSTANCE.commencerCreation();
        creation.appliquerChoix(new ChoixCulture(
                CatalogueCulturesCreation.livreDeBase().pourIdentifiant("HOBBITS")), INSTANT);
        var avant = creation.details();
        var metadonneesAvant = creation.metadonnees();
        assertThrows(ViolationRegles.class,
                () -> creation.appliquerChoix(new ChoixProfilAttributs(7), INSTANT));
        assertThrows(ViolationRegles.class,
                () -> creation.appliquerChoix(new ChoixClasse(ClassePersonnageDD52.FIGHTER), INSTANT));
        assertThrows(ViolationRegles.class,
                () -> creation.complete(EtapeCreation.CULTURE, new ChoixProfilAttributs(1)));
        assertThrows(ViolationRegles.class,
                () -> creation.appliquerChoix(new ChoixProfilAttributs(1), null));
        assertSame(avant, creation.details());
        assertSame(metadonneesAvant, creation.metadonnees());
    }

    @Test
    void lesFabriquesSingletonsNePartagentPasLesCreationsMutables() {
        for (var fabrique : new fr.gestionpersonnage.domain.FabriqueFamilleSysteme[]{
                FabriqueSysteme.INSTANCE, FabriqueSystemeDD52e.INSTANCE}) {
            var premiere = fabrique.commencerCreation();
            var seconde = fabrique.commencerCreation();
            assertNotSame(premiere, seconde);
            assertNotEquals(premiere.id(), seconde.id());
            premiere.rename("Premier personnage", INSTANT);
            assertEquals("", seconde.name());
            assertEquals(0, seconde.version());
        }
        var dnd = FabriqueSystemeDD52e.INSTANCE.commencerCreation();
        dnd.appliquerChoix(new ChoixClasse(ClassePersonnageDD52.FIGHTER), INSTANT);
        assertEquals(ClassePersonnageDD52.FIGHTER, dnd.details().origin().characterClass());
        assertEquals(1, dnd.version());
        assertThrows(ViolationRegles.class,
                () -> dnd.appliquerChoix(new ChoixProfilAttributs(1), INSTANT));
        assertFalse(dnd.estTerminee());
        assertThrows(ViolationRegles.class, dnd::finaliser);
    }
}
