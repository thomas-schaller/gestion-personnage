package fr.gestionpersonnage.domain.anneauunique2.creation;
import fr.gestionpersonnage.domain.anneauunique2.*;
/** Une seule valeur d'objet est renseignée selon la catégorie. */
public record ArticleEquipement(String identifiant, String nom, String categorie, NiveauDeVie niveauDeVieMinimum,
        Arme arme, Armure armure, Casque casque, Bouclier bouclier) { }
