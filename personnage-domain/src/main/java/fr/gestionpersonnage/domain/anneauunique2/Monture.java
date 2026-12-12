package fr.gestionpersonnage.domain.anneauunique2;
import static fr.gestionpersonnage.domain.ViolationRegles.require;
/** Contribution du héros au cheptel partagé de sa compagnie. */
public record Monture(String type,String nom,int vigueur,int capaciteTresor) {
    public Monture { require(type!=null && nom!=null && !nom.isBlank() && vigueur>=1 && vigueur<=3 && capaciteTresor==10,"Monture invalide."); }
}
