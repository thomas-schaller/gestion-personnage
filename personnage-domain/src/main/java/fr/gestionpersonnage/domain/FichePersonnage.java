package fr.gestionpersonnage.domain;


/** Fiche mutable du personnage ; le brouillon et les étapes appartiennent à CreationPersonnage. */
public interface FichePersonnage {
    String nom();
    void setNom(String nom);
    Systeme systeme();
    int getAge();
    void setAge(int age);
}
