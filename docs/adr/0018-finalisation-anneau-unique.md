# ADR-0018 — Finalisation et effets culturels de l’Anneau Unique

Statut : Accepté.

## Contexte

La création mutable conserve les données acquises, mais le noyau historique ne
suffit pas à construire une fiche complète. Les avantages culturels ne doivent
pas se limiter à des libellés, ni être appliqués plusieurs fois lors de corrections.
Une finalisation exposée par l’API doit produire une fiche persistante avec
contrôle de concurrence.

## Décision

Les décisions restantes sont conservées dans `PreparationFiche`, un instantané
immuable composé dans les données de la création mutable. `ReglesFinalisation`
valide la complétude, les choix de vocation, les dix points d’expérience,
l’équipement et les six vertus et récompenses communes. `finaliser()` crée une
nouvelle `FichePersonnageAnneauUnique2` mutable à partir de ces données. Deux appels
au domaine produisent deux objets indépendants, sans cumuler les récompenses.

Le bonus d’attribut des Rôdeurs est conservé comme choix et remplaçable. Les autres
effets culturels sont des calculs ou opérations explicites sur la fiche. Les
conditions de jets et de phases sont exposées sans introduire de moteur de dés,
de suivi de phase ni de mutation implicite de la compagnie.

Le service applicatif de finalisation contrôle le système et la version. Le dépôt
JDBC enregistre l’instantané initial de fiche et passe le parcours à `FINALIZED`
dans une même transaction. Une mise à jour SQL conditionnelle sur la version
arbitre les accès concurrents. Un échec d’insertion annule la clôture du parcours.
Le parcours finalisé refuse les mutations ; D&D conserve son périmètre antérieur.

`FicheCreeeAnneauUnique` est un instantané de transport et de persistance, pas la
fiche métier mutable. Sa méthode `fiche()` reconstruit cette dernière. La ressource
initiale utilise l’identifiant du parcours ; son API de modification en jeu est
un travail distinct.

## Compromis

La finalisation ne crée aucune valeur de substitution pour masquer un choix
manquant. La constitution de compagnie, les montures, les langues optionnelles
et les vertus culturelles restent hors de ce périmètre. Les valeurs d’équipement
sont fournies explicitement : le contrôle exhaustif d’un catalogue officiel et
des conditions de richesse reste à compléter. Les restrictions culturelles sont
vérifiées à partir des noms normalisés des pièces ; un futur catalogue devra
remplacer cette reconnaissance par des identifiants et propriétés stables.

## Validation

Les tests couvrent les six cultures, les bonus non cumulatifs, chaque vertu et
récompense commune, l’ordre récompense/réduction naine, les refus sans mutation,
le parcours REST complet, les conflits et le retour arrière transactionnel.
