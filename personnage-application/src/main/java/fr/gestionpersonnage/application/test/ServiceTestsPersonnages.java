package fr.gestionpersonnage.application.test;

import fr.gestionpersonnage.application.anneauuniquev2.ServiceFichesAnneauUnique;
import fr.gestionpersonnage.application.dd52.ServiceFichesDD52;
import fr.gestionpersonnage.application.creation.*;
import fr.gestionpersonnage.domain.FichePersonnage;
import fr.gestionpersonnage.domain.anneauunique2.*;
import fr.gestionpersonnage.domain.dnd52.*;
import fr.gestionpersonnage.domain.creation.StatutCreationPersonnage;
import fr.gestionpersonnage.domain.configurable.CreationPersonnageConfigurable;
import fr.gestionpersonnage.domain.configurable.FichePersonnageConfigurable;
import fr.gestionpersonnage.domain.configurable.TestsConfigurables;
import fr.gestionpersonnage.domain.test.*;
import java.util.*;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** Résolution sans effet de bord, à partir de la fiche finalisée et de sa version. */
public final class ServiceTestsPersonnages {
    private final GestionCreationsPersonnages creations;
    private final ServiceFichesDD52 dnd;
    private final ServiceFichesAnneauUnique anneau;

    public ServiceTestsPersonnages(GestionCreationsPersonnages creations, ServiceFichesDD52 dnd, ServiceFichesAnneauUnique anneau) {
        this.creations = creations; this.dnd = dnd; this.anneau = anneau;
    }
    public record Catalogue(long version, List<DefinitionTest> tests) {}
    public record Demande(Long version, String test, Map<String,String> options) {}
    public record Preparation(long version, String test, List<TestPrepare.Groupe> groupes) {}
    public record Resolution(Demande demande, List<List<Integer>> des) {}
    private record FicheVersionnee(long version, FichePersonnage fiche) {}
    private FicheVersionnee charger(UUID id) {
        var creation = creations.get(id);
        require(creation.status() == StatutCreationPersonnage.FINALIZED, "Finalisez la fiche avant de préparer un test.");
        if (creation instanceof CreationPersonnageConfigurable configurable) {
            return new FicheVersionnee(creation.version(), configurable.finaliser());
        }
        FichePersonnage fiche = switch (creation.system().identifiant()) {
            case "DND_2024" -> dnd.trouver(id).orElseThrow(() -> new fr.gestionpersonnage.domain.ViolationRegles("Fiche finalisée introuvable.")).fiche();
            case "THE_ONE_RING_2E" -> anneau.trouver(id).orElseThrow(() -> new fr.gestionpersonnage.domain.ViolationRegles("Fiche finalisée introuvable.")).fiche();
            default -> throw new fr.gestionpersonnage.domain.ViolationRegles("Système non pris en charge.");
        };
        return new FicheVersionnee(creation.version(), fiche);
    }
    public Catalogue consulter(UUID id) {
        var f = charger(id);
        var tests = switch (f.fiche()) {
            case FichePersonnageConfigurable fiche -> TestsConfigurables.disponibles(fiche);
            case FichePersonnageDD52 fiche -> TestsDD52.disponibles(fiche);
            case FichePersonnageAnneauUnique2 fiche -> TestsAnneauUnique.disponibles(fiche);
            default -> throw new fr.gestionpersonnage.domain.ViolationRegles("Système non pris en charge.");
        };
        return new Catalogue(f.version(), tests);
    }
    public Preparation preparer(UUID id, Demande demande) {
        var plan = plan(id, demande);
        return new Preparation(demande.version(), demande.test(), plan.groupes());
    }
    public TestPrepare.Resultat resoudre(UUID id, Resolution resolution) {
        require(resolution != null, "Résolution obligatoire.");
        return plan(id, resolution.demande()).resoudre(resolution.des());
    }
    private TestPrepare plan(UUID id, Demande demande) {
        require(demande != null && demande.version() != null && demande.test() != null && demande.options() != null, "Demande de test incomplète.");
        var f = charger(id);
        if (f.version() != demande.version()) throw new ConflitVersion();
        return switch (f.fiche()) {
            case FichePersonnageConfigurable fiche -> TestsConfigurables.preparer(fiche, demande.test(), demande.options());
            case FichePersonnageDD52 fiche -> TestsDD52.preparer(fiche, demande.test(), demande.options());
            case FichePersonnageAnneauUnique2 fiche -> TestsAnneauUnique.preparer(fiche, demande.test(), demande.options());
            default -> throw new fr.gestionpersonnage.domain.ViolationRegles("Système non pris en charge.");
        };
    }
}
