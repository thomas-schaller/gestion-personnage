package fr.gestionpersonnage.adapter.in.rest.dd52;

import fr.gestionpersonnage.application.dd52.*;
import fr.gestionpersonnage.adapter.in.rest.creation.decouverte.DecouverteCreation;
import fr.gestionpersonnage.adapter.in.rest.creation.RequeteVersion;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.UUID;
import static fr.gestionpersonnage.domain.ViolationRegles.require;

@RestController
@RequestMapping("/api/v1")
public class ControleurFichesDD52 {
    private final ServiceFichesDD52 fiches;
    private final DecouverteCreation decouverte;
    public ControleurFichesDD52(ServiceFichesDD52 fiches,DecouverteCreation decouverte) { this.fiches = fiches; this.decouverte=decouverte; }
    @PostMapping("/character-creations/{id}/dnd/finalize")
    public ResponseEntity<FicheCreeeDD52> finaliser(@PathVariable UUID id, @RequestBody RequeteVersion requete) {
        require(requete.version() != null && requete.version() >= 0, "La version courante est obligatoire.");
        var fiche = fiches.finaliser(id,requete.version());
        return ResponseEntity.created(URI.create(decouverte.fiche(fr.gestionpersonnage.domain.dnd52.FabriqueSystemeDD52e.INSTANCE.getSysteme(),id).href())).body(fiche);
    }
    @GetMapping("/dnd/character-sheets/{id}")
    public ResponseEntity<FicheCreeeDD52> trouver(@PathVariable UUID id) { return ResponseEntity.of(fiches.trouver(id)); }
}
