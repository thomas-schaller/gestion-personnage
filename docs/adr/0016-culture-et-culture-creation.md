# ADR-0016 — Culture et configuration de création

- Statut : Accepté
- Date : 2026-12-11
- Amende : [ADR-0014](0014-packages-dedies-creation.md) et [ADR-0015](0015-fiches-mutables.md)

## Contexte

Le type énuméré `Culture` regroupait les cultures, leurs bases et les profils
d'attributs proposés pendant la création. L'utilisateur demande une culture avec
seulement un nom et un objet de configuration distinct pour les valeurs de base et
les profils. Ces deux types doivent pouvoir s'étoffer sans être des enums.

## Décision

`Culture` devient une classe avec un unique champ `nom`, validé et
modifiable. Elle reste dans le package métier de l'Anneau Unique, utilisée par la fiche.

`CultureCreation` est une classe du sous-package `creation`. Elle
référence la culture et contient les trois bases, les profils d'attributs et un
identifiant stable utilisé dans les échanges techniques. Elle calcule les
caractéristiques initiales depuis les attributs.

`CatalogueCulturesCreation` reçoit une liste ouverte de configurations
et vérifie l'unicité des identifiants. Bootstrap injecte le catalogue dans le guide,
le contrôleur et le codec JDBC. Le catalogue initial contient les mêmes profils
BARDINGS et HOBBITS qu'auparavant. Les créations utilisent la configuration ; les
fiches utilisent uniquement la culture métier.

## Caractéristiques de la fiche

Une culture contenant seulement un nom ne fournit plus de règles numériques à la
fiche. `CaracteristiquesDerivees` reste un objet de valeur partagé,
sans dépendance au package de création. La fiche reçoit cet objet dans son
constructeur et permet son remplacement via `setCaracteristiquesDerivees`.
Ses maxima sont des données de jeu explicites. Les SR continuent à être calculés
depuis les attributs courants. Un changement d'attributs n'applique pas implicitement
les règles de création pour recalculer les maxima.

## Compatibilité des sauvegardes et de l'API

La culture reste un identifiant texte dans les requêtes, réponses et choix JSON
persistés. Le codec de l'Anneau Unique convertit explicitement ces données en
configurations du catalogue. Les autres codecs conservent leur mapping par défaut.
La forme historique `origin.culture = "HOBBITS"` reste lisible et est conservée à
l'écriture. Aucune migration SQL n'est nécessaire.

Les clés de `culturalAttributes` restent des chaînes. Les identifiants de culture
inconnus et les valeurs JSON non textuelles restent des erreurs `400 INVALID_REQUEST`.
Les indices de profils sont validés contre la taille de la liste de la configuration,
plutôt que contre une limite globale codée en dur.

## Vérification

Les tests couvrent les bases des cultures existantes, l'ajout d'une configuration
supplémentaire, ses profils et calculs, l'exposition par le guide, la conservation
des identifiants en base, la relecture des anciennes données et la persistance
typée d'une culture supplémentaire. Les fiches restent indépendantes de la création.
