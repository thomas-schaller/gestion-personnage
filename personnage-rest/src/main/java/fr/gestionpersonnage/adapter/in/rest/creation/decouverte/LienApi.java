package fr.gestionpersonnage.adapter.in.rest.creation.decouverte;
/** URL relative à l'origine de l'API ; seuls les modèles non liés contiennent {id}. */
public record LienApi(String href, String method, boolean templated) { }
