package fr.gestionpersonnage.adapter.out.persistence.dd52.creation;

import fr.gestionpersonnage.adapter.out.persistence.creation.CodecCreationPersonnage;
import fr.gestionpersonnage.domain.Systeme;
import fr.gestionpersonnage.domain.creation.MetadonneesCreationPersonnage;
import fr.gestionpersonnage.domain.dnd52.FabriqueSystemeDD52e;
import fr.gestionpersonnage.domain.dnd52.creation.ChoixDD52;
import fr.gestionpersonnage.domain.dnd52.creation.CatalogueCreationDD52;
import fr.gestionpersonnage.domain.dnd52.creation.OrigineDD52;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.gestionpersonnage.adapter.out.persistence.dd52.FormatSauvegardeDD52;
import com.fasterxml.jackson.core.JsonProcessingException;
import fr.gestionpersonnage.domain.dnd52.creation.CreationPersonnageDD52;
import org.springframework.stereotype.Component;

@Component
public final class CodecCreationPersonnageDD52 implements CodecCreationPersonnage<CreationPersonnageDD52, ChoixDD52> {
    private final CatalogueCreationDD52 catalogue;
    public CodecCreationPersonnageDD52(CatalogueCreationDD52 catalogue) { this.catalogue = catalogue; }

    @Override public Systeme systeme() { return FabriqueSystemeDD52e.INSTANCE.getSysteme(); }
    @Override public Class<CreationPersonnageDD52> typeCreation() { return CreationPersonnageDD52.class; }
    @Override public Class<ChoixDD52> typeChoix() { return ChoixDD52.class; }
    @Override public ChoixDD52 choix(CreationPersonnageDD52 creation) { return creation.details(); }
    @Override public CreationPersonnageDD52 reconstituer(MetadonneesCreationPersonnage metadonnees, ChoixDD52 choix) {
        return new CreationPersonnageDD52(metadonnees, choix);
    }

    @Override public String encoder(ObjectMapper json, CreationPersonnageDD52 creation) throws JsonProcessingException {
        var origine = creation.details().origin();
        var identifiants = origine == null ? null : new OrigineDD52Persiste(origine.characterClass().identifiant(),
                origine.species() == null ? null : origine.species().identifiant(), origine.background() == null ? null : origine.background().identifiant());
        return FormatSauvegardeDD52.ecrire(json, new ChoixDD52Persiste(identifiants, creation.details().abilities(), creation.donnees()));
    }
    @Override public CreationPersonnageDD52 decoder(ObjectMapper json, MetadonneesCreationPersonnage metadonnees, String valeur) throws JsonProcessingException {
        var choix = FormatSauvegardeDD52.lire(json, valeur, ChoixDD52Persiste.class);
        var o = choix.origin();
        var origine = o == null ? null : new OrigineDD52(catalogue.classe(o.characterClass()),
                o.species() == null ? null : catalogue.espece(o.species()), o.background() == null ? null : catalogue.historique(o.background()));
        var details = choix.donnees() == null ? new ChoixDD52(origine, choix.abilities()) : new ChoixDD52(origine, choix.abilities(), choix.donnees());
        return reconstituer(metadonnees, details);
    }
}
