package fr.gestionpersonnage.domain.dnd52;

import java.time.Instant;
import java.util.UUID;

public record MecanismeGnomeDD52(UUID id, String nom, String effet, Instant expiration) {
    // Valeur imposée par les règles de niveau 1 ; conserver l’accesseur public.
    @SuppressWarnings("SameReturnValue")
    public int classeArmure() { return 5; }
    // Valeur imposée par les règles de niveau 1 ; conserver l’accesseur public.
    @SuppressWarnings("SameReturnValue")
    public int pointsVie() { return 1; }
}
