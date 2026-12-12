package fr.gestionpersonnage.domain.dnd52;

public enum CaracteristiqueDD52 {
    FORCE("Force"), DEXTERITE("Dextérité"), CONSTITUTION("Constitution"),
    INTELLIGENCE("Intelligence"), SAGESSE("Sagesse"), CHARISME("Charisme");

    private final String nom;

    CaracteristiqueDD52(String nom) { this.nom = nom; }

    public String nom() { return nom; }
}
