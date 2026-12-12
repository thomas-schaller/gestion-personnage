# ADR-0015 — Fiches personnage mutables

- Statut : Accepté
- Date : 2026-12-11
- Amende : [ADR-0012](0012-creation-et-fiche-personnage.md)

## Contexte

Les fiches étaient représentées par des records. L'utilisateur précise qu'une
fiche doit pouvoir évoluer au cours du jeu : nom, caractéristiques, ressources,
expérience et équipement peuvent changer.

## Décision

`FichePersonnageDD52` et `FichePersonnageAnneauUnique2` deviennent des classes
mutables implémentant toujours `FichePersonnage`. Chaque fichier contient un seul type.

- L'identifiant est un champ privé final, sans setter. Le système reste fourni par
  le singleton du jeu.
- Les méthodes de lecture et signatures des constructeurs sont conservées.
- Les autres données disposent de setters validant leurs entrées avant modification.
  Le contrat commun expose `setNom`.
- Les collections reçues sont copiées et ne sont pas modifiables depuis leurs
  accesseurs. Leur remplacement passe par les setters.
- Les PV D&D, l'Endurance et l'Espoir peuvent descendre jusqu'à zéro. L'inventaire peut être vide.
- Les modificateurs D&D, les SR et les caractéristiques dérivées de l'Anneau Unique
  sont calculés depuis l'état courant, sans cache à invalider.
- L'expérience acquise et ses dépenses peuvent être mises à jour ensemble avec
  `modifierExperience`. Les setters isolés conservent aussi la contrainte de dépenses
  inférieures ou égales au total acquis.

Les objets de valeur tels que les attributs ou les caractéristiques dérivées
restent des records. Une fiche peut remplacer ces valeurs sans les rendre elles-mêmes
mutables. Les créations, leurs étapes et leur persistance restent dans les packages dédiés.

## Conséquences

Une fiche peut être modifiée sur la même instance sans repasser par un parcours de
création. Les contrôles portent sur les données du modèle ; il reste à développer l'application exhaustive
des règles de progression, des vertus et des équipements.
Le parcours actuel ne produit toujours pas automatiquement une fiche finale.

## Vérification

Les tests vérifient les mutations via le contrat commun, la stabilité des identifiants,
le refus des changements invalides sans perte de l'état précédent, les copies de
collections, les calculs dérivés après changement d'attributs et les mises à jour
cohérentes du budget d'expérience.

La décision [ADR-0016](0016-culture-et-culture-creation.md) sépare la culture de ses données
de création. Les SR restent calculés depuis les attributs ; les caractéristiques
dérivées sont désormais reçues et conservées explicitement sur la fiche, sans
appliquer automatiquement une configuration de création lors d'un changement d'attributs.
