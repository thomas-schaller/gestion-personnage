package fr.gestionpersonnage.adapter.in.rest.test;

import fr.gestionpersonnage.application.test.ServiceTestsPersonnages;
import fr.gestionpersonnage.domain.test.TestPrepare;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/character-creations/{id}/tests")
public class ControleurTestsPersonnages {
    private final ServiceTestsPersonnages tests;
    public ControleurTestsPersonnages(ServiceTestsPersonnages tests) { this.tests = tests; }
    @GetMapping
    public ServiceTestsPersonnages.Catalogue consulter(@PathVariable UUID id) { return tests.consulter(id); }
    @PostMapping("/prepare")
    public ServiceTestsPersonnages.Preparation preparer(@PathVariable UUID id, @RequestBody ServiceTestsPersonnages.Demande demande) {
        return tests.preparer(id, demande);
    }
    @PostMapping("/resolve")
    public TestPrepare.Resultat resoudre(@PathVariable UUID id, @RequestBody ServiceTestsPersonnages.Resolution resolution) {
        return tests.resoudre(id, resolution);
    }
}
