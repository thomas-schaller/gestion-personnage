package fr.gestionpersonnage.adapter.out.persistence.anneauuniquev2.creation;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.gestionpersonnage.adapter.out.persistence.anneauuniquev2.FormatSauvegardeAnneauUnique;

import fr.gestionpersonnage.adapter.out.persistence.creation.CodecCreationPersonnage;
import fr.gestionpersonnage.domain.Systeme;
import fr.gestionpersonnage.domain.anneauunique2.FabriqueSysteme;
import fr.gestionpersonnage.domain.anneauunique2.creation.CatalogueCulturesCreation;
import fr.gestionpersonnage.domain.anneauunique2.creation.Choix;
import fr.gestionpersonnage.domain.anneauunique2.creation.CreationPersonnageAnneauUnique2;
import fr.gestionpersonnage.domain.anneauunique2.creation.Origine;
import fr.gestionpersonnage.domain.creation.MetadonneesCreationPersonnage;

import org.springframework.stereotype.Component;

@Component
public final class CodecCreationPersonnageAnneauUniqueV2 implements CodecCreationPersonnage<CreationPersonnageAnneauUnique2, Choix> {
    private final CatalogueCulturesCreation cultures;

    public CodecCreationPersonnageAnneauUniqueV2(CatalogueCulturesCreation cultures) {
        this.cultures = cultures;
    }

    @Override public Systeme systeme() { return FabriqueSysteme.INSTANCE.getSysteme(); }
    @Override public Class<CreationPersonnageAnneauUnique2> typeCreation() { return CreationPersonnageAnneauUnique2.class; }
    @Override public Class<Choix> typeChoix() { return Choix.class; }
    @Override public Choix choix(CreationPersonnageAnneauUnique2 creation) { return creation.details(); }
    @Override public CreationPersonnageAnneauUnique2 reconstituer(MetadonneesCreationPersonnage metadonnees, Choix choix) {
        return new CreationPersonnageAnneauUnique2(metadonnees, choix);
    }

    @Override public String encoder(ObjectMapper json, CreationPersonnageAnneauUnique2 creation) throws JsonProcessingException {
        var origine = creation.details().origin();
        var donneesOrigine = origine == null ? null
                : new OrigineAnneauUniquePersiste(origine.culture().identifiant(), origine.calling());
        return FormatSauvegardeAnneauUnique.ecrire(json,new ChoixAnneauUniquePersiste(donneesOrigine, creation.details().attributeSet(), creation.donnees()));
    }

    @Override public CreationPersonnageAnneauUnique2 decoder(ObjectMapper json, MetadonneesCreationPersonnage metadonnees,
                                                           String valeur) throws JsonProcessingException {
        var donnees = FormatSauvegardeAnneauUnique.lire(json,valeur, ChoixAnneauUniquePersiste.class);
        var origine = donnees.origin() == null ? null : new Origine(
                cultures.pourIdentifiant(donnees.origin().culture()), donnees.origin().calling());
        var choix = donnees.donnees() == null
                ? new Choix(origine, donnees.attributeSet())
                : new Choix(origine, donnees.attributeSet(), donnees.donnees());
        return reconstituer(metadonnees, choix);
    }
}
