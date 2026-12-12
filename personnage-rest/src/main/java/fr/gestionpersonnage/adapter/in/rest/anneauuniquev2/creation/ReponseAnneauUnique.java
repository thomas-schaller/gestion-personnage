package fr.gestionpersonnage.adapter.in.rest.anneauuniquev2.creation;

import fr.gestionpersonnage.domain.anneauunique2.creation.DonneesCreation;

public record ReponseAnneauUnique(OrigineAnneauUniqueDto origin, Integer attributeSet, ValeursAnneauUniqueDto calculated, DonneesCreation donnees) {
    @com.fasterxml.jackson.annotation.JsonProperty("languesConnues")
    public java.util.Set<String> getLanguesConnues() {
        var langues=new java.util.TreeSet<>(donnees.langues());
        langues.addAll(fr.gestionpersonnage.domain.anneauunique2.creation.CatalogueLangues.noms(donnees.preparation().languesSupplementaires()));
        return java.util.Collections.unmodifiableSet(langues);
    }
    @com.fasterxml.jackson.annotation.JsonProperty("monture")
    public fr.gestionpersonnage.domain.anneauunique2.Monture getMonture() {
        return fr.gestionpersonnage.domain.anneauunique2.creation.CatalogueMontures.resoudre(donnees.preparation().monture(),donnees.niveauDeVie());
    }
}
