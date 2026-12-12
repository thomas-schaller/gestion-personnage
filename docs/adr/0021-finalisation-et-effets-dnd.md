# ADR-0021 — Finalisation et effets D&D de niveau 1

- Statut : Accepté
- Date : 2026-12-12

## Contexte

Le noyau de caractéristiques et les définitions acquises ne suffisaient pas à
produire une fiche. Les dons et capacités de niveau 1 comportent des choix,
formules, ressources et effets conditionnels qu'un simple identifiant ne décrit pas.
Les catalogues de classes, espèces et historiques doivent rester ouverts.

## Décision

Les décisions finales sont représentées par des records distincts dans
`dnd52.creation`, acquis par `ChoixPreparationDD52` dans `DonneesCreationDD52`.
La préparation est validée avant mutation ; la finalisation exige aussi un nom.
`ConfigurationClasseDD52.profilCapacites` décrit les nombres de choix et la magie,
indépendamment du nom ou de l'identifiant de la classe. Les configurations
antérieures sans profil retrouvent les profils SRD à partir de leurs aptitudes.

`FinalisationDD52` assemble une fiche mutable indépendante après contrôle des
choix. La fiche reçoit des valeurs calculées et une mécanique acquise immuable :
magie par source, réserves, résistances et effets conditionnels. Les réserves
courantes, activations et PV restent mutables. Les catalogues d'armes, sorts et
effets partagés avec le jeu résident dans `dnd52`, sans dépendre de la création.
Les nouvelles capacités non reconnues sont refusées explicitement.

Le service applicatif fige les résultats dans `FicheCreeeDD52`, un cliché de
transport et de persistance, distinct de la fiche métier. JDBC enregistre ce
cliché dans `dnd_character_sheets` et clôture la création dans une transaction
avec comparaison de version. Les commandes de création refusent ensuite toute
modification. Chaque reconstitution de fiche crée ses propres ressources mutables.

## Alternatives

Déclarer le noyau finalisé produirait des personnages sans choix obligatoires.
Ajouter les états de brouillon à la fiche mélangerait parcours et résultat.
Appliquer tous les effets comme des bonus permanents serait incorrect pour la
Rage, les styles, les propriétés d'armes ou la Sorcellerie innée.

## Conséquences et limites

La fiche est finalisable pour les douze classes et les origines du catalogue
initial. Les extensions peuvent réutiliser les profils et effets pris en charge ;
un nouvel effet ou une nouvelle liste de sorts demande une implémentation.
L'achat de matériel non magique est désormais pris en charge par un panier
sauvegardé, avec budget calculé côté serveur et solde exact en cuivre.
L'évolution de niveau et l'API de jeu restent ultérieures.
L'appelant gère cibles, distances, composantes, états, concentration et échéances,
et fournit les jets. Les propriétés de botte, familiers et effets des sorts sont
décrits, sans simulateur de combat ou de monde. Les setters historiques ne
recalculent pas toutes les autres données lorsqu'on change la fiche en jeu.

## Mise en œuvre

Les tests couvrent les combinaisons classe/espèce/historique, les règles de choix,
les bonus et ressources, les lancements par source, les repos, les refus sans
mutation, les versions et le rollback de l'enregistrement transactionnel.
Voir [le contrat API](../api.md#dd--finalisation-de-niveau-1) et
[les limites des règles](../rules.md#dd).
