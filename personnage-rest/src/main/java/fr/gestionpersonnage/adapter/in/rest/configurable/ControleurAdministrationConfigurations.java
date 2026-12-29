package fr.gestionpersonnage.adapter.in.rest.configurable;

import fr.gestionpersonnage.adapter.in.rest.creation.RequeteVersion;
import fr.gestionpersonnage.application.RegistreSystemes;
import fr.gestionpersonnage.application.configurable.ConfigurationIntrouvable;
import fr.gestionpersonnage.application.configurable.GestionConfigurations;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import static fr.gestionpersonnage.domain.ViolationRegles.require;

/** API d'administration distincte de la découverte des parcours de création jouables. */
@RestController
@RequestMapping("/api/v1/admin")
public class ControleurAdministrationConfigurations {
    private final GestionConfigurations gestion;
    private final RegistreSystemes historiques;

    public ControleurAdministrationConfigurations(GestionConfigurations gestion, RegistreSystemes historiques) {
        this.gestion = gestion;
        this.historiques = historiques;
    }

    @GetMapping("/rule-types")
    public List<ReglesDto.Capacite> types() { return ReglesDto.capacites(); }

    @GetMapping("/rules")
    public List<ReglesDto.Reponse> regles() {
        return gestion.regles().stream().map(r -> ReglesDto.Reponse.de(r.regle(), r.versionTechnique())).toList();
    }

    @GetMapping("/rules/{id}")
    public ReglesDto.Reponse regle(@PathVariable String id) {
        var regle = gestion.regle(id);
        return ReglesDto.Reponse.de(regle.regle(), regle.versionTechnique());
    }

    @GetMapping("/rules/{id}/references")
    public List<String> references(@PathVariable String id) { return gestion.referencesRegle(id); }

    @PostMapping("/rules")
    public ResponseEntity<ReglesDto.Reponse> creerRegle(@RequestBody ReglesDto.Creation requete, HttpServletRequest http) {
        var regle = requete.domaine();
        gestion.creerRegle(regle);
        return ResponseEntity.created(location(http, "/rules/" + regle.identifiant()))
                .body(ReglesDto.Reponse.de(regle, 0L));
    }

    @PutMapping("/rules/{id}")
    public ReglesDto.Reponse modifierRegle(@PathVariable String id, @RequestBody ReglesDto.Modification requete) {
        long version = version(requete.version());
        var regle = requete.domaine(id);
        gestion.modifierRegle(regle, version);
        return ReglesDto.Reponse.de(regle, version + 1);
    }

    @DeleteMapping("/rules/{id}")
    public ResponseEntity<Void> supprimerRegle(@PathVariable String id, @RequestParam(required = false) Long version) {
        gestion.supprimerRegle(id, version(version));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/rule-systems")
    public List<SystemesDto.Reponse> systemes() {
        var resultat = new ArrayList<>(historiques.tous().stream().map(SystemesDto.Reponse::historique).toList());
        gestion.systemes().stream().map(SystemesDto.Reponse::de).forEach(resultat::add);
        return List.copyOf(resultat);
    }

    @GetMapping("/rule-systems/{id}")
    public SystemesDto.Reponse systeme(@PathVariable String id) {
        return historiques.tous().stream().filter(s -> s.identifiant().equals(id)).findFirst()
                .map(SystemesDto.Reponse::historique).orElseGet(() -> SystemesDto.Reponse.de(gestion.systeme(id)));
    }

    @PostMapping("/rule-systems")
    public ResponseEntity<SystemesDto.Reponse> creerSysteme(@RequestBody SystemesDto.Creation requete, HttpServletRequest http) {
        var resultat = SystemesDto.Reponse.de(gestion.creerSysteme(requete.domaine()));
        return ResponseEntity.created(location(http, "/rule-systems/" + resultat.id())).body(resultat);
    }

    @PutMapping("/rule-systems/{id}")
    public SystemesDto.Reponse modifierSysteme(@PathVariable String id, @RequestBody SystemesDto.Modification requete) {
        verifierEditable(id);
        return SystemesDto.Reponse.de(gestion.modifierSysteme(requete.domaine(id), version(requete.version())));
    }

    @PostMapping("/rule-systems/{id}/publish")
    public ResponseEntity<SystemesDto.Publication> publier(@PathVariable String id, @RequestBody RequeteVersion requete,
                                                          HttpServletRequest http) {
        verifierEditable(id);
        var publication = SystemesDto.Publication.de(gestion.publier(id, version(requete.version())));
        return ResponseEntity.created(location(http, "/rule-systems/" + id + "/versions/" + publication.number()))
                .body(publication);
    }

    @GetMapping("/rule-systems/{id}/versions/{numero}")
    public SystemesDto.Publication publication(@PathVariable String id, @PathVariable long numero) {
        return gestion.systeme(id).systeme().versions().stream().filter(v -> v.numero() == numero)
                .findFirst().map(SystemesDto.Publication::de)
                .orElseThrow(() -> new ConfigurationIntrouvable(id + " / " + numero));
    }

    @PostMapping("/rule-systems/{id}/archive")
    public SystemesDto.Reponse archiver(@PathVariable String id, @RequestBody RequeteVersion requete) {
        verifierEditable(id);
        return SystemesDto.Reponse.de(gestion.archiver(id, version(requete.version())));
    }

    private void verifierEditable(String id) {
        require(historiques.tous().stream().noneMatch(s -> s.identifiant().equals(id)), "Système historique en lecture seule.");
    }

    private static long version(Long version) {
        require(version != null && version >= 0, "La version technique est obligatoire et positive ou nulle.");
        return version;
    }

    private static URI location(HttpServletRequest http, String chemin) {
        return URI.create(http.getContextPath() + "/api/v1/admin" + chemin);
    }
}
