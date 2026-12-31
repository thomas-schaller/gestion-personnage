package fr.gestionpersonnage.adapter.in.rest.test;

import fr.gestionpersonnage.application.test.ServiceTestsPersonnages;
import fr.gestionpersonnage.domain.test.TestPrepare;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;
import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import com.fasterxml.jackson.databind.JsonNode;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

@RestController
@RequestMapping("/api/v1/character-creations/{id}/tests")
public class ControleurTestsPersonnages {
    private final ServiceTestsPersonnages tests;
    public ControleurTestsPersonnages(ServiceTestsPersonnages tests) { this.tests = tests; }
    @GetMapping
    public ServiceTestsPersonnages.Catalogue consulter(@PathVariable UUID id) { return tests.consulter(id); }
    /** Même contrat JSON ; types vérifiés avant toute conversion par l'application. */
    public record DemandeHttp(JsonNode version, JsonNode test, Map<String, JsonNode> options) {
        ServiceTestsPersonnages.Demande domaine() {
            require(version != null && version.isIntegralNumber() && version.canConvertToLong()
                    && version.longValue() >= 0, "Version de test invalide.");
            require(test != null && test.isTextual() && options != null, "Demande de test incomplète.");
            var valeurs = new LinkedHashMap<String, String>();
            options.forEach((id, valeur) -> {
                require(valeur != null && valeur.isTextual(), "Option de test invalide : " + id);
                valeurs.put(id, valeur.textValue());
            });
            return new ServiceTestsPersonnages.Demande(version.longValue(), test.textValue(), valeurs);
        }
    }

    @PostMapping("/prepare")
    public ServiceTestsPersonnages.Preparation preparer(@PathVariable UUID id, @RequestBody DemandeHttp demande) {
        require(demande != null, "Demande de test obligatoire.");
        return tests.preparer(id, demande.domaine());
    }

    public record ResolutionHttp(DemandeHttp demande, JsonNode des) { }

    @PostMapping("/resolve")
    public TestPrepare.Resultat resoudre(@PathVariable UUID id, @RequestBody ResolutionHttp resolution) {
        // Ne pas laisser Jackson convertir silencieusement les décimales ou chaînes en dés entiers.
        require(resolution != null && resolution.demande() != null && resolution.des() != null && resolution.des().isArray(), "Demande et groupes de dés obligatoires.");
        var groupes = new ArrayList<List<Integer>>();
        for (var groupe : resolution.des()) {
            require(groupe.isArray(), "Groupe de dés invalide.");
            var des = new ArrayList<Integer>();
            for (var de : groupe) {
                require(de.isIntegralNumber() && de.canConvertToInt(), "Chaque dé doit être un entier.");
                des.add(de.intValue());
            }
            groupes.add(des);
        }
        return tests.resoudre(id, new ServiceTestsPersonnages.Resolution(resolution.demande().domaine(), groupes));
    }
}
