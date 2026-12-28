# ADR-0026 — Centraliser les règles de résolution des tests de personnage

- Statut : Accepté (validation utilisateur)
- Date : 2026-12-28
- Liens : [Carnet #27](https://github.com/thomas-schaller/carnet-aventure/issues/27), [Gestion-personnage #11](https://github.com/thomas-schaller/gestion-personnage/issues/11), [Carnet PR #43](https://github.com/thomas-schaller/carnet-aventure/pull/43)

## Contexte et audit initial

Sur les révisions `bfe9eb0` du carnet et `b9c8e51` de gestion-personnage, ainsi que la PR carnet #43 (`c7ea81a`), la séparation de la création des personnages est déjà engagée ; la résolution ne l'est pas.

| Emplacement | Constat | Destination |
|---|---|---|
| Carnet, domaine `ResolutionAction` | D&D : bonus, d20, avantage/désavantage, difficulté. Anneau Unique : rangs, d12/d6, symboles, fatigue, mélancolie, tengwars. | Règles du domaine gestion-personnage. |
| Carnet, application `JournalUseCase` | Résolution locale et tirages, enregistrement. | Orchestration des services, enregistrement uniquement pour les tests de jeu. |
| Carnet, infrastructure `GestionPersonnageClient` | Normalisation des bonus, des sauvegardes, rangs et seuils pour le moteur local. | Relais du contrat générique ; suppression de la projection mécanique. |
| Carnet, UI `journal.ts` | Choix selon le système, groupes d'attributs et seuils Anneau Unique, dés et mode favori. | Descriptions et options dynamiques fournies par le service ; composant réutilisable. |
| Carnet, `SystemeJeu`, `FichePersonnage`, `creation/CatalogueCreation`, `ReglesCreation`, `ChoixCreation` et leurs tests | Catalogues, validations, calculs de création et progression hérités ; API `FichePersonnageController` publie des listes locales. | Identifier les chemins encore utilisés ; retirer les règles après migration, conserver les identifiants persistés et les données de lecture nécessaires. |
| Carnet, `JetDes` | Tirage générique historique ; panneau partagé déjà connecté au Dice Roller. | Rechercher les usages actifs et retirer les doublons hors oracle lors du nettoyage. |
| Gestion-personnage, `personnage-core/tests-personnage.ts` | Deux moteurs TypeScript (préparer/résoudre). | Remplacer par contrats et port ; présentation dans personnage-ui. |
| Gestion-personnage, domaine `FichePersonnageDD52`, `FichePersonnageAnneauUnique2` et finalisation | Valeurs calculées, maîtrise/expertise, seuils, rangs, états. | Source de vérité Java. |
| Carnet, oracle Mythic et test de début de scène | Règles de structure narrative, chaos, événements. | Restent dans carnet-aventure ; hors périmètre des tests de personnage. |

## Décision

- Gestion-personnage possède toutes les règles des systèmes des personnages, y compris les tests, et expose une API sans tirage aléatoire.
- Dice Roller reçoit des groupes génériques, renvoie les valeurs brutes. Ni connaissance D&D/Anneau Unique, ni événement narratif.
- Carnet possède les scènes, personnages narratifs (PJ/PNJ), oracle, journal et choix de lancer manuel/automatique. Il ne calcule aucun bonus, nombre de dés, difficulté ou interprétation des tests de personnage.
- Les packages Angular contiennent les contrats et composants de présentation, pas un deuxième moteur. Le backend de gestion-personnage est autoritaire.

## Contrat REST initial

Les routes sous `/api/v1/character-creations/{id}/tests` sont indépendantes du système, sur la référence de création finalisée existante.

- GET : version et catalogue de tests (identifiant opaque, libellé, catégorie, options avec types, valeurs par défaut, bornes et choix).
- POST `/prepare` : `{"version":7,"test":"sauvegarde:FORCE","options":{"mode":"avantage","difficulte":"15"}}`. Renvoie version, test, groupes ordonnés `[{ "faces":20,"quantity":2 }]`. Les valeurs des options sont des chaînes pour faciliter la présentation générique ; absence = défaut publié.
- POST `/resolve` : `{"demande":{...},"des":[[7,14]]}`. Recharge la fiche, contrôle la même version et reconstruit le plan ; valide strictement le nombre, l'ordre et les valeurs des groupes, interprète et renvoie total éventuellement nul, réussite éventuellement nulle, description et détails. Aucun tirage supplémentaire ni mutation.
- Une fiche brouillon est refusée ; version obsolète = 409. Les erreurs ne créent aucun événement. À terme une version de fiche modifiable distincte de celle de création devra protéger la préparation.
- Le carnet garde la demande et les dés déjà tirés ; l'identifiant de commande journal assure l'idempotence. Un conflit de version nécessite une nouvelle préparation explicite. Une erreur de sauvegarde ne relance pas les dés.

```mermaid
sequenceDiagram
    participant C as Carnet
    participant G as Gestion-personnage
    participant D as Dice Roller
    C->>G: Consulter les tests
    G-->>C: Catalogue + version
    C->>G: Préparer (test + options)
    G-->>C: Groupes de dés
    Note over C: PJ : clic du joueur, PNJ : tirage automatique
    C->>D: Lancer les groupes
    D-->>C: Valeurs brutes
    C->>G: Résoudre (même demande + valeurs)
    G-->>C: Résultat interprété
    Note over C: Sauvegarder un seul événement dans le journal
```

## Périmètre initial et limites

D&D : caractéristiques, compétences et sauvegardes, mode, DD facultatif et modificateur circonstanciel. Anneau Unique : compétences communes (pas de combat), rang, seuil lié à la compétence, mode favorisé par défaut si favori, dés de maîtrise circonstanciels, état épuisé/mélancolique (défaut tiré de la fiche et ajustable pour la situation). Un 12 sur le dé d'exploit réussit sans total numérique ; 11 vaut zéro et provoque un échec si mélancolique. Les effets spéciaux et dépenses de ressources en jeu ne sont pas ajoutés par cette migration. Les fiches persistées sont pour l'instant des instantanés initiaux.

## Alternatives

Conserver le moteur dans le carnet : rejeté (duplication et divergence). Partager seulement le moteur TypeScript : rejeté (le serveur doit vérifier et interpréter). Faire tirer les dés par gestion-personnage : rejeté (mélange des responsabilités et impossibilité d'intégrer proprement le choix de lancer du joueur).

## Mise en œuvre progressive

1. Audit et décision documentés ; PR #43 carnet mise en brouillon.
2. Implémenter domaine Java, API générique et tests de contrat dans gestion-personnage. Les anciens clients restent compatibles pendant la transition.
3. Rebrancher personnage-core et personnage-ui sur le contrat ; publier les packages (nouvelle version, tests et CI).
4. Adapter la PR carnet #43 : catalogue et formulaire génériques, jet préparé, PNJ automatique, PJ manuel, résultat distant et journal idempotent.
5. Nettoyer les règles historiques du carnet ; vérifier références et compatibilité des journaux existants (pas de réinterprétation historique), puis tests intégrés et Docker.
6. Retirer le statut brouillon du carnet une fois la dépendance livrée et les contrôles verts.

Aucun changement de schéma du journal n'est requis pour les événements historiques. Le moteur TypeScript a été remplacé par le contrat REST et le formulaire générique dans la livraison Angular 0.1.6. Sa publication est déclenchée après fusion de la PR de cette livraison. Les étapes 4 à 6 restent à réaliser.
