package fr.gestionpersonnage.domain.anneauunique2;

/** Les voies d’Ombre sont exposées en français. */
public enum Vocation {
    CAPTAIN("Attrait du pouvoir"),
    CHAMPION("Malédiction de la vengeance"),
    MESSENGER("Folie vagabonde"),
    SCHOLAR("Attrait des secrets"),
    TREASURE_HUNTER("Mal du dragon"),
    WARDEN("Voie du désespoir");

    private final String voieOmbre;

    Vocation(String voieOmbre) { this.voieOmbre = voieOmbre; }

    public String getNom() { return TraductionsAnneauUnique.VOCATIONS.get(this); }

    public String getVoieOmbre() { return voieOmbre; }
}
