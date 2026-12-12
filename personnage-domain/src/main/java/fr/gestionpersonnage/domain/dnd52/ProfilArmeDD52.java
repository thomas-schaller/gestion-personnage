package fr.gestionpersonnage.domain.dnd52;

import java.util.Set;

public record ProfilArmeDD52(String desDegats, String typeDegats, String desPolyvalents,
        Set<String> proprietes, int allongePieds, int porteeNormalePieds, int porteeLonguePieds) {
    public ProfilArmeDD52 { proprietes = Set.copyOf(proprietes); }
}
