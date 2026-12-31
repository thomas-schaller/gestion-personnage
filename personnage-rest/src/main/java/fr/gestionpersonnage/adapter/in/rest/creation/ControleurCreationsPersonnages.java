package fr.gestionpersonnage.adapter.in.rest.creation;

import fr.gestionpersonnage.adapter.in.rest.anneauuniquev2.creation.RequeteCultureAnneauUnique;
import fr.gestionpersonnage.adapter.in.rest.anneauuniquev2.creation.RequeteCompetencesAnneauUnique;
import fr.gestionpersonnage.adapter.in.rest.anneauuniquev2.creation.RequeteParticularitesAnneauUnique;
import fr.gestionpersonnage.adapter.in.rest.anneauuniquev2.creation.RequeteAgeAnneauUnique;
import fr.gestionpersonnage.domain.anneauunique2.creation.ChoixCompetencesCulturelles;
import fr.gestionpersonnage.domain.anneauunique2.creation.ChoixParticularites;
import fr.gestionpersonnage.domain.anneauunique2.creation.ChoixAge;
import fr.gestionpersonnage.adapter.in.rest.anneauuniquev2.creation.RequeteVocationAnneauUnique;
import fr.gestionpersonnage.adapter.in.rest.dd52.creation.RequeteClasseDD52;
import fr.gestionpersonnage.adapter.in.rest.dd52.creation.RequeteEspeceDD52;
import fr.gestionpersonnage.adapter.in.rest.dd52.creation.RequeteHistoriqueDD52;
import fr.gestionpersonnage.application.RegistreSystemes;
import fr.gestionpersonnage.application.creation.GestionCreationsPersonnages;
import fr.gestionpersonnage.application.creation.RegistreGuidesCreation;
import fr.gestionpersonnage.domain.anneauunique2.creation.CatalogueCulturesCreation;
import fr.gestionpersonnage.adapter.in.rest.anneauuniquev2.creation.RequetePreparationAnneauUnique;
import fr.gestionpersonnage.application.anneauuniquev2.ServiceFichesAnneauUnique;
import fr.gestionpersonnage.application.anneauuniquev2.FicheCreeeAnneauUnique;
import fr.gestionpersonnage.domain.creation.CreationPersonnage;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import fr.gestionpersonnage.adapter.in.rest.creation.decouverte.DecouverteCreation;
import java.util.List;
import java.util.stream.Stream;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import fr.gestionpersonnage.application.configurable.ServiceCreationsConfigurables;
import fr.gestionpersonnage.domain.configurable.CreationPersonnageConfigurable;
import fr.gestionpersonnage.adapter.in.rest.configurable.DecouverteConfigurable;
import java.util.UUID;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

@RestController
@RequestMapping("/api/v1")
public class ControleurCreationsPersonnages {
    private final DecouverteCreation decouverte;
    private final ServiceCreationsConfigurables configurables;
    private final GestionCreationsPersonnages creations;
    private final RegistreSystemes systemes;
    private final RegistreGuidesCreation guides;
    private final CatalogueCulturesCreation cultures;
    private final fr.gestionpersonnage.domain.dnd52.creation.CatalogueCreationDD52 catalogueDD52;
    private final ServiceFichesAnneauUnique fiches;
    public ControleurCreationsPersonnages(GestionCreationsPersonnages creations, RegistreSystemes systemes, RegistreGuidesCreation guides,
                                          CatalogueCulturesCreation cultures, ServiceFichesAnneauUnique fiches, fr.gestionpersonnage.domain.dnd52.creation.CatalogueCreationDD52 catalogueDD52, DecouverteCreation decouverte, ServiceCreationsConfigurables configurables) {
        this.configurables = configurables;
        this.decouverte=decouverte;
        this.creations = creations;
        this.systemes = systemes;
        this.guides = guides;
        this.cultures = cultures;
        this.catalogueDD52 = catalogueDD52;
        this.fiches = fiches;
    }

    @GetMapping({"", "/"})
    public DecouverteCreation.Accueil accueil() { return decouverte.accueil(); }

    @GetMapping("/rule-systems")
    public List<ReponseGuide> systems() {
        return Stream.concat(systemes.tous().stream().map(systeme -> decouverte.guide(guides.pourSysteme(systeme))),
                configurables.publicationsDisponibles().stream().map(p -> DecouverteConfigurable.guide(p, null))).toList();
    }

    @GetMapping("/rule-systems/{system}")
    public ReponseGuide guide(@PathVariable String system) {
        var configurable = configurables.systeme(system);
        if (configurable.isPresent()) {
            var s = configurable.get();
            require(!s.estArchive() && !s.versions().isEmpty(), "Système configurable non disponible.");
            return DecouverteConfigurable.guide(s.versions().getLast(), null);
        }
        return decouverte.guide(guides.pourSysteme(systemes.pourIdentifiant(system)));
    }

    @PostMapping("/character-creations")
    public ResponseEntity<ReponseCreationPersonnage> create(@RequestBody RequeteCreation request) {
        var sheet = configurables.systeme(request.system()).isPresent()
                ? configurables.creer(request.system(), request.name())
                : creations.create(request.name(), systemes.pourIdentifiant(request.system()));
        var resultat=reponse(sheet);
        return ResponseEntity.created(URI.create(resultat.links().get("self").href())).body(resultat);
    }

    @GetMapping("/character-creations/{id}")
    public ReponseCreationPersonnage get(@PathVariable UUID id) { return reponse(creations.get(id)); }

    @GetMapping("/character-creations")
    public PageCreationsPersonnages list(@RequestParam(required = false) String system,
                              @RequestParam(defaultValue = "0") int offset,
                              @RequestParam(defaultValue = "20") int limit) {
        return new PageCreationsPersonnages(creations.list(system == null ? null : configurables.systeme(system)
                        .map(s -> s.travail().systeme()).orElseGet(() -> systemes.pourIdentifiant(system)), offset, limit)
                .stream().map(this::reponse).toList(), offset, limit);
    }

    @GetMapping("/character-creations/{id}/guide")
    public ReponseGuide characterGuide(@PathVariable UUID id) {
        var creation=creations.get(id);
        if (creation instanceof CreationPersonnageConfigurable c) return DecouverteConfigurable.guide(c.publication(), c);
        return decouverte.guide(guides.pourSysteme(creation.system()),creation);
    }

    @PutMapping("/character-creations/{id}/identity")
    public ReponseCreationPersonnage rename(@PathVariable UUID id, @RequestBody RequeteRenommage request) {
        if (creations.get(id) instanceof CreationPersonnageConfigurable) {
            return reponse(configurables.renommer(id, version(request.version()), request.name()));
        }
        return reponse(creations.rename(id, version(request.version()), request.name()));
    }

    @PutMapping("/character-creations/{id}/dnd/choices")
    public ReponseCreationPersonnage choixDD52(@PathVariable UUID id, @RequestBody fr.gestionpersonnage.adapter.in.rest.dd52.creation.RequeteChoixDD52 request) {
        return reponse(creations.applyDndChoice(id, version(request.version()), request.choix()));
    }

    @PutMapping("/character-creations/{id}/dnd/class")
    public ReponseCreationPersonnage classeDD52(@PathVariable UUID id, @RequestBody RequeteClasseDD52 request) {
        return reponse(creations.chooseDndClass(id, version(request.version()), catalogueDD52.classe(request.characterClass())));
    }

    @PutMapping("/character-creations/{id}/dnd/background")
    public ReponseCreationPersonnage historiqueDD52(@PathVariable UUID id, @RequestBody RequeteHistoriqueDD52 request) {
        return reponse(creations.chooseDndBackground(id, version(request.version()), catalogueDD52.historique(request.background())));
    }

    @PutMapping("/character-creations/{id}/dnd/species")
    public ReponseCreationPersonnage especeDD52(@PathVariable UUID id, @RequestBody RequeteEspeceDD52 request) {
        return reponse(creations.chooseDndSpecies(id, version(request.version()), catalogueDD52.espece(request.species())));
    }

    @PutMapping("/character-creations/{id}/one-ring/culture")
    public ReponseCreationPersonnage cultureAnneauUnique(@PathVariable UUID id, @RequestBody RequeteCultureAnneauUnique request) {
        return reponse(creations.chooseOneRingCulture(id, version(request.version()), cultures.pourIdentifiant(request.culture())));
    }

    @PutMapping("/character-creations/{id}/one-ring/calling")
    public ReponseCreationPersonnage vocationAnneauUnique(@PathVariable UUID id, @RequestBody RequeteVocationAnneauUnique request) {
        return reponse(creations.chooseOneRingCalling(id, version(request.version()), request.calling()));
    }

    @PutMapping("/character-creations/{id}/one-ring/skills")
    public ReponseCreationPersonnage competencesAnneauUnique(@PathVariable UUID id, @RequestBody RequeteCompetencesAnneauUnique request) {
        return reponse(creations.applyOneRingChoice(id, version(request.version()),
                new ChoixCompetencesCulturelles(request.favorite(), request.primaryCombat(), request.secondaryCombat())));
    }

    @PutMapping("/character-creations/{id}/one-ring/distinctive-features")
    public ReponseCreationPersonnage particularitesAnneauUnique(@PathVariable UUID id, @RequestBody RequeteParticularitesAnneauUnique request) {
        return reponse(creations.applyOneRingChoice(id, version(request.version()), new ChoixParticularites(request.features())));
    }

    @PutMapping("/character-creations/{id}/one-ring/age")
    public ReponseCreationPersonnage ageAnneauUnique(@PathVariable UUID id, @RequestBody RequeteAgeAnneauUnique request) {
        return reponse(creations.applyOneRingChoice(id, version(request.version()), new ChoixAge(request.age())));
    }

    @PutMapping("/character-creations/{id}/origin")
    public ReponseCreationPersonnage origin(@PathVariable UUID id, @RequestBody RequeteOrigine request) {
        long version = version(request.version());
        require((request.dnd() != null) ^ (request.oneRing() != null), "Renseigner une seule origine : dnd ou oneRing.");
        return reponse(request.dnd() != null
                ? creations.chooseDndOrigin(id, version, request.dnd().toDomain(catalogueDD52))
                : creations.chooseOneRingOrigin(id, version, request.oneRing().toDomain(cultures)));
    }

    @PostMapping("/character-creations/{id}/dnd/ability-rolls")
    public ReponseCreationPersonnage tirerCaracteristiquesDD52(@PathVariable UUID id, @RequestBody RequeteVersion request) {
        return reponse(creations.generateDndAbilityRolls(id, version(request.version())));
    }

    @PutMapping("/character-creations/{id}/attributes")
    public ReponseCreationPersonnage attributes(@PathVariable UUID id, @RequestBody RequeteAttributs request) {
        long version = version(request.version());
        require((request.dnd() != null) ^ (request.oneRingAttributeSet() != null),
                "Renseigner uniquement dnd ou oneRingAttributeSet.");
        return reponse(request.dnd() != null
                ? creations.chooseDndAbilities(id, version, request.dnd().toDomain())
                : creations.chooseOneRingAttributes(id, version, request.oneRingAttributeSet()));
    }

    @PutMapping("/character-creations/{id}/one-ring/preparation")
    public ReponseCreationPersonnage preparationAnneauUnique(@PathVariable UUID id, @RequestBody RequetePreparationAnneauUnique request) {
        return reponse(creations.applyOneRingChoice(id, version(request.version()), request.choix()));
    }

    @PostMapping("/character-creations/{id}/one-ring/finalize")
    public ResponseEntity<FicheCreeeAnneauUnique> finaliserAnneauUnique(@PathVariable UUID id, @RequestBody RequeteVersion request) {
        var reponse = fiches.finaliser(id, version(request.version()));
        return ResponseEntity.created(URI.create(decouverte.fiche(fr.gestionpersonnage.domain.anneauunique2.FabriqueSysteme.INSTANCE.getSysteme(),id).href())).body(reponse);
    }

    @GetMapping("/one-ring/character-sheets/{id}")
    public ResponseEntity<FicheCreeeAnneauUnique> ficheAnneauUnique(@PathVariable UUID id) {
        return ResponseEntity.of(fiches.trouver(id));
    }

    @PostMapping("/character-creations/{id}/validate-core")
    public ReponseCreationPersonnage validateCore(@PathVariable UUID id, @RequestBody RequeteVersion request) {
        return reponse(creations.validateCore(id, version(request.version())));
    }

    public record RequeteTirage(JsonNode version, JsonNode group, JsonNode field, JsonNode dice) { }

    @PutMapping("/character-creations/{id}/configurable/roll")
    public ReponseCreationPersonnage tirageConfigurable(@PathVariable UUID id, @RequestBody RequeteTirage request) {
        require(request.version() != null && request.version().isIntegralNumber() && request.version().canConvertToLong(),
                "La version doit être un entier.");
        require(request.group() != null && request.group().isTextual(), "Le groupe doit être une chaîne.");
        var groupe = switch (request.group().textValue()) {
            case "CARACTERISTIQUES" -> CreationPersonnageConfigurable.Groupe.CARACTERISTIQUES;
            case "COMPETENCES" -> CreationPersonnageConfigurable.Groupe.COMPETENCES;
            default -> throw new fr.gestionpersonnage.domain.ViolationRegles("Groupe de tirage inconnu.");
        };
        require(request.field() != null && request.field().isTextual(), "Le champ doit être une chaîne.");
        require(request.dice() != null && request.dice().isArray(), "Les dés doivent être un tableau.");
        var des = new ArrayList<Integer>();
        for (var de : request.dice()) {
            require(de.isIntegralNumber() && de.canConvertToInt(), "Chaque dé doit être un entier.");
            des.add(de.intValue());
        }
        return reponse(configurables.enregistrerTirage(id, version(request.version().longValue()),
                new CreationPersonnageConfigurable.ChoixTirage(groupe, request.field().textValue(), des)));
    }

    @PostMapping("/character-creations/{id}/configurable/finalize")
    public ResponseEntity<ReponseCreationPersonnage> finaliserConfigurable(@PathVariable UUID id, @RequestBody RequeteVersion request) {
        configurables.finaliser(id, version(request.version()));
        var resultat = reponse(configurables.consulter(id));
        return ResponseEntity.created(URI.create(resultat.links().get("sheet").href())).body(resultat);
    }

    @GetMapping("/character-creations/{id}/configurable/sheet")
    public DecouverteConfigurable.Donnees ficheConfigurable(@PathVariable UUID id) {
        var creation = configurables.consulter(id);
        require(creation.status() == fr.gestionpersonnage.domain.creation.StatutCreationPersonnage.FINALIZED,
                "La création n'est pas finalisée.");
        return DecouverteConfigurable.donnees(creation);
    }

    private ReponseCreationPersonnage reponse(CreationPersonnage creation) {
        if (creation instanceof CreationPersonnageConfigurable c) return DecouverteConfigurable.creation(c);
        return decouverte.creation(creation, guides.pourSysteme(creation.system()));
    }

    private static long version(Long version) {
        require(version != null && version >= 0, "La version courante de la création est obligatoire et positive ou nulle.");
        return version;
    }
}

