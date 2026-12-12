package fr.gestionpersonnage.adapter.in.rest.anneauuniquev2.creation;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import fr.gestionpersonnage.domain.anneauunique2.Vocation;
import fr.gestionpersonnage.domain.anneauunique2.creation.CatalogueCulturesCreation;
import fr.gestionpersonnage.domain.anneauunique2.creation.Origine;

public record OrigineAnneauUniqueDto(
        @JsonDeserialize(using = DeserialiseurIdentifiantCulture.class) String culture, Vocation calling) {
    public Origine toDomain(CatalogueCulturesCreation cultures) {
        return new Origine(cultures.pourIdentifiant(culture), calling);
    }
    public static OrigineAnneauUniqueDto from(Origine origin) {
        return origin == null ? null : new OrigineAnneauUniqueDto(origin.culture().identifiant(), origin.calling());
    }
}
