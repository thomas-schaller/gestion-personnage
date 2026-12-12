package fr.gestionpersonnage.application.creation;

import fr.gestionpersonnage.domain.Systeme;
import fr.gestionpersonnage.domain.anneauunique2.Vocation;
import fr.gestionpersonnage.domain.anneauunique2.creation.CultureCreation;
import fr.gestionpersonnage.domain.anneauunique2.creation.Origine;
import fr.gestionpersonnage.domain.creation.CreationPersonnage;
import fr.gestionpersonnage.domain.creation.ChoixPersonnage;
import fr.gestionpersonnage.domain.dnd52.ClassePersonnageDD52;
import fr.gestionpersonnage.domain.dnd52.EspeceDD52;
import fr.gestionpersonnage.domain.dnd52.HistoriqueDD52;
import fr.gestionpersonnage.domain.dnd52.creation.CaracteristiquesDD52;
import fr.gestionpersonnage.domain.dnd52.creation.CreationPersonnageDD52;
import fr.gestionpersonnage.domain.dnd52.creation.OrigineDD52;

import java.time.Clock;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

public final class ServiceCreationsPersonnages implements GestionCreationsPersonnages {
    private final DepotCreationsPersonnages repository;
    private final Clock clock;
    private final RegistreFabriquesCreations fabriques;

    public ServiceCreationsPersonnages(DepotCreationsPersonnages repository, Clock clock, RegistreFabriquesCreations fabriques) {
        this.repository = repository;
        this.clock = clock;
        this.fabriques = fabriques;
    }

    @Override public CreationPersonnage create(String name, Systeme system) {
        var sheet = fabriques.pourSysteme(system).creer(UUID.randomUUID(), name, now());
        repository.insert(sheet);
        return sheet;
    }

    @Override public CreationPersonnage get(UUID id) {
        return repository.findById(id).orElseThrow(() -> new CreationPersonnageIntrouvable(id));
    }

    @Override public List<CreationPersonnage> list(Systeme system, int offset, int limit) {
        require(offset >= 0 && limit >= 1 && limit <= 100, "offset doit être positif ou nul ; limit doit être compris entre 1 et 100.");
        return repository.findAll(system, offset, limit);
    }

    @Override public CreationPersonnage rename(UUID id, long version, String name) {
        return change(id, version, CreationPersonnage.class, sheet -> sheet.rename(name, now()));
    }

    @Override public CreationPersonnage chooseDndClass(UUID id, long version, ClassePersonnageDD52 characterClass) {
        return change(id, version, CreationPersonnageDD52.class, creation -> creation.appliquerChoix(new fr.gestionpersonnage.domain.dnd52.creation.ChoixClasse(characterClass), now()));
    }

    @Override public CreationPersonnage chooseDndBackground(UUID id, long version, HistoriqueDD52 background) {
        return change(id, version, CreationPersonnageDD52.class, creation -> creation.appliquerChoix(new fr.gestionpersonnage.domain.dnd52.creation.ChoixHistorique(background), now()));
    }

    @Override public CreationPersonnage chooseDndSpecies(UUID id, long version, EspeceDD52 species) {
        return change(id, version, CreationPersonnageDD52.class, creation -> creation.appliquerChoix(new fr.gestionpersonnage.domain.dnd52.creation.ChoixEspece(species), now()));
    }

    @Override public CreationPersonnage chooseOneRingCulture(UUID id, long version, CultureCreation culture) {
        return change(id, version, fr.gestionpersonnage.domain.anneauunique2.creation.CreationPersonnageAnneauUnique2.class, creation -> creation.appliquerChoix(new fr.gestionpersonnage.domain.anneauunique2.creation.ChoixCulture(culture), now()));
    }

    @Override public CreationPersonnage chooseOneRingCalling(UUID id, long version, Vocation calling) {
        return change(id, version, fr.gestionpersonnage.domain.anneauunique2.creation.CreationPersonnageAnneauUnique2.class, creation -> creation.appliquerChoix(new fr.gestionpersonnage.domain.anneauunique2.creation.ChoixVocation(calling), now()));
    }

    @Override public CreationPersonnage chooseDndOrigin(UUID id, long version, OrigineDD52 origin) {
        return change(id, version, CreationPersonnageDD52.class, sheet -> sheet.choisirOrigine(origin, now()));
    }

    @Override public CreationPersonnage chooseOneRingOrigin(UUID id, long version, Origine origin) {
        return change(id, version, fr.gestionpersonnage.domain.anneauunique2.creation.CreationPersonnageAnneauUnique2.class, sheet -> sheet.choisirOrigine(origin, now()));
    }

    @Override public CreationPersonnage generateDndAbilityRolls(UUID id, long version) {
        return change(id, version, CreationPersonnageDD52.class, sheet -> sheet.tirerCaracteristiques(
                fr.gestionpersonnage.domain.dnd52.creation.TiragesCaracteristiquesDD52.generer(java.util.random.RandomGenerator.getDefault()), now()));
    }

    @Override public CreationPersonnage chooseDndAbilities(UUID id, long version, CaracteristiquesDD52 abilities) {
        return change(id, version, CreationPersonnageDD52.class, sheet -> sheet.appliquerChoix(new fr.gestionpersonnage.domain.dnd52.creation.ChoixCaracteristiques(abilities), now()));
    }

    @Override public CreationPersonnage chooseOneRingAttributes(UUID id, long version, Integer attributeSet) {
        return change(id, version, fr.gestionpersonnage.domain.anneauunique2.creation.CreationPersonnageAnneauUnique2.class, sheet -> sheet.appliquerChoix(new fr.gestionpersonnage.domain.anneauunique2.creation.ChoixProfilAttributs(attributeSet), now()));
    }

    @Override public CreationPersonnage applyDndChoice(UUID id, long version, ChoixPersonnage choix) {
        return change(id, version, CreationPersonnageDD52.class, creation -> creation.appliquerChoix(choix, now()));
    }

    @Override public CreationPersonnage applyOneRingChoice(UUID id, long version, ChoixPersonnage choix) {
        return change(id, version, fr.gestionpersonnage.domain.anneauunique2.creation.CreationPersonnageAnneauUnique2.class,
                creation -> creation.appliquerChoix(choix, now()));
    }

    @Override public CreationPersonnage validateCore(UUID id, long version) {
        return change(id, version, CreationPersonnage.class, sheet -> sheet.validateCore(now()));
    }

    private java.time.Instant now() {
        return clock.instant().truncatedTo(java.time.temporal.ChronoUnit.MICROS);
    }

    private <F extends CreationPersonnage> F change(UUID id, long expectedVersion, Class<F> type, Consumer<F> operation) {
        require(expectedVersion >= 0, "La version doit être positive ou nulle.");
        var current = get(id);
        if (current.version() != expectedVersion) throw new ConflitVersion();
        require(type.isInstance(current), "Cette opération ne correspond pas au système de règles de la création.");
        var creation = type.cast(current);
        operation.accept(creation);
        if (!repository.update(creation, expectedVersion)) throw new ConflitVersion();
        return creation;
    }
}
