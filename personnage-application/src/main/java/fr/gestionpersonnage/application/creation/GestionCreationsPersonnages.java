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
import fr.gestionpersonnage.domain.dnd52.creation.OrigineDD52;

import java.util.List;
import java.util.UUID;

/** Port entrant des créations en cours, de leurs étapes et de leurs choix. */
public interface GestionCreationsPersonnages {
    CreationPersonnage create(String name, Systeme system);
    CreationPersonnage get(UUID id);
    List<CreationPersonnage> list(Systeme system, int offset, int limit);
    CreationPersonnage rename(UUID id, long version, String name);
    CreationPersonnage chooseDndClass(UUID id, long version, ClassePersonnageDD52 characterClass);
    CreationPersonnage chooseDndBackground(UUID id, long version, HistoriqueDD52 background);
    CreationPersonnage chooseDndSpecies(UUID id, long version, EspeceDD52 species);
    CreationPersonnage chooseOneRingCulture(UUID id, long version, CultureCreation culture);
    CreationPersonnage chooseOneRingCalling(UUID id, long version, Vocation calling);
    CreationPersonnage chooseDndOrigin(UUID id, long version, OrigineDD52 origin);
    CreationPersonnage chooseOneRingOrigin(UUID id, long version, Origine origin);
    CreationPersonnage generateDndAbilityRolls(UUID id, long version);
    CreationPersonnage chooseDndAbilities(UUID id, long version, CaracteristiquesDD52 abilities);
    CreationPersonnage chooseOneRingAttributes(UUID id, long version, Integer attributeSet);
    CreationPersonnage applyDndChoice(UUID id, long version, ChoixPersonnage choix);
    CreationPersonnage applyOneRingChoice(UUID id, long version, ChoixPersonnage choix);
    CreationPersonnage validateCore(UUID id, long version);
}
