# ADR-0017 — Suivi en jeu de la fiche Anneau Unique

- Statut : Accepté
- Date : 2026-12-11
- Complète : [ADR-0015](0015-fiches-mutables.md) et [ADR-0016](0016-culture-et-culture-creation.md)

## Contexte

La revue de la fiche a identifié des compétences non initialisées, des SR toujours
nuls, une compilation rompue et des données de suivi en jeu absentes. L'utilisateur
demande d'ajouter ces éléments et de corriger les problèmes relevés.

## Décision

Conserver la fiche mutable dans `anneauunique2`, séparée des créations. Les objets
de valeur d'équipement et de blessure ont chacun leur fichier. La compagnie est
un objet mutable partagé par les fiches qui lui font référence.

- Les compétences reçues sont copiées dans une `EnumMap`. Les entrées absentes
  sont explicitement au rang zéro. Le rang six est ajouté ; les favorites ne concernent
  que les compétences communes. Les accesseurs ne permettent pas de contourner les validations.
- `SeuilsReussite.depuis` porte le calcul 20 moins l'attribut. La fiche et les
  aperçus de création utilisent cette méthode, sans champ de SR à synchroniser.
- Fatigue, blessure et durée, cicatrices et défauts d'Ombre sont ajoutés. La voie
  d'Ombre est fournie par la vocation. Les valeurs négatives sont refusées.
- Les états épuisé et mélancolique sont calculés avec charge totale et Ombre totale.
  La blessure est explicite et indépendante de l'Endurance courante.
- Les ressources sont bornées entre zéro et leurs maxima. Une opération commune
  permet de modifier maxima et ressources sans état intermédiaire invalide.
- Les points de Compétence et d'Aventure possèdent chacun leur solde et leur opération
  de dépense. Le budget d'expérience initiale existant reste distinct.
- `Arme`, `Armure`, `Casque`, `Bouclier` et `EquipementCombat` portent les statistiques
  numériques. La fiche additionne charge, protection et bonus de Parade déclarés.
  La charge saisie séparément concerne uniquement ce qui n'est pas déjà compté.
- Niveau de vie, trésor, langues et histoire complètent les données individuelles.
  `Compagnie` porte le garant, le refuge, le score et les points de Communauté.
  Le compagnon de Communauté est une référence à une autre fiche, jamais à soi-même.

Les données de compagnie et le compagnon peuvent être absents pour un personnage
qui n'a pas encore rejoint de groupe. L'absence d'armure, de casque, de bouclier
ou de blessure constitue également un état explicite valide.

## Compatibilité et limites

Le constructeur de la fiche reçoit les compétences typées et les nouvelles données
de description, favorites et équipement de combat. Les tests sont adaptés au contrat
commun des fiches, qui n'expose plus d'identifiant. D&D conserve son identifiant propre
et retire seulement l'annotation `Override` devenue incorrecte.

Les routes et sauvegardes des créations sont conservées. Aucune migration n'est
nécessaire : la fiche finale n'est pas encore produite ni persistée par ce parcours.
L'ajout couvre les données de suivi et les calculs indiqués. Il ne constitue pas un
moteur complet d'acquisition des compétences, de soins ou d'application automatique
des effets de chaque vertu et récompense.

## Vérification

Les tests couvrent les copies et modifications des compétences, le rang 6, les
favorites, les recalculs de SR, les états selon les ressources, les dépenses et
changements invalides, les équipements portés et retirés, et une réserve de
Communauté partagée entre plusieurs fiches. La reconstruction vérifie aussi les
parcours REST et la persistance des créations existantes.
