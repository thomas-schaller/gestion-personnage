package fr.gestionpersonnage.domain.dnd52;

/** Profil de base ; les bonus conditionnels (Rage, attaque sournoise...) restent distincts. */
public record AttaqueDD52(String arme, CaracteristiqueDD52 caracteristique, int bonusAttaque,
        int bonusDegats, String desDegats, ProfilArmeDD52 profil, String botte) { }
