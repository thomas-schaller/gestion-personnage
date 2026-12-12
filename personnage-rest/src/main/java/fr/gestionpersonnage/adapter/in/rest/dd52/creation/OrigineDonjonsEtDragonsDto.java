package fr.gestionpersonnage.adapter.in.rest.dd52.creation;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import fr.gestionpersonnage.adapter.in.rest.creation.DeserialiseurIdentifiantCatalogue;
import fr.gestionpersonnage.domain.dnd52.creation.CatalogueCreationDD52;
import fr.gestionpersonnage.domain.dnd52.creation.OrigineDD52;

public record OrigineDonjonsEtDragonsDto(
        @JsonDeserialize(using = DeserialiseurIdentifiantCatalogue.class) String characterClass,
        @JsonDeserialize(using = DeserialiseurIdentifiantCatalogue.class) String species,
        @JsonDeserialize(using = DeserialiseurIdentifiantCatalogue.class) String background) {
    public OrigineDD52 toDomain(CatalogueCreationDD52 catalogue) {
        return new OrigineDD52(catalogue.classe(characterClass), species == null ? null : catalogue.espece(species),
                background == null ? null : catalogue.historique(background));
    }
    public static OrigineDonjonsEtDragonsDto from(OrigineDD52 origine) {
        return origine == null ? null : new OrigineDonjonsEtDragonsDto(origine.characterClass().identifiant(),
                origine.species() == null ? null : origine.species().identifiant(), origine.background() == null ? null : origine.background().identifiant());
    }
}
