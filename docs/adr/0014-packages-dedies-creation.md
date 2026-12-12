# ADR-0014 — Packages dédiés à la création

- Statut : Accepté
- Date : 2026-12-11
- Amende : [ADR-0010](0010-packages-par-systeme.md) et [ADR-0012](0012-creation-et-fiche-personnage.md)

## Contexte

Les fiches personnage et leurs données partagent encore leurs packages avec les
parcours, choix partiels, étapes et fabriques de création. L'utilisateur demande
d'isoler tout ce qui concerne la création dans des packages dédiés.

## Décision

Ajouter le sous-package `creation` à chaque package concerné, en conservant les
modules hexagonaux et le regroupement par système :

- `domain.creation` : contrats, statut, étapes et métadonnées communs de création.
- `domain.dnd52.creation` et `domain.anneauunique2.creation` : créations, choix,
  origines partielles, fabriques, parcours, options et calculs d'aperçu par jeu.
- `application.creation` et les sous-packages `creation` des packages de jeux :
  cas d'usage, ports, guides, registres et exceptions propres à la création.
- `adapter.in.rest.creation` et les sous-packages `creation` des packages de jeux :
  contrôleur, requêtes et réponses des créations et de leurs guides.
- `adapter.out.persistence.creation` et les sous-packages `creation` des packages
  de jeux : dépôt JDBC et codecs des créations.
- `bootstrap.creation` : assemblage Spring des fabriques, guides, registres et
  service de création. Les systèmes et leur registre restent dans la configuration commune.

Les tests de création suivent les mêmes sous-packages. Les fiches restent dans
leurs packages existants, avec les données qu'elles partagent avec la création :
classes, caractéristiques, espèces, historiques, cultures, attributs et vocations.
Les fiches ne dépendent pas des packages `creation`.

Les adaptateurs communs de traduction des erreurs et de désérialisation des
identifiants de systèmes restent dans le package REST parent. Les systèmes,
leur registre et les violations de règles restent également partagés.

## Conséquences

- La structure distingue les données de fiche du parcours de création.
- Un fichier Java continue de déclarer un seul type, sans types imbriqués.
- Les imports et liens documentaires suivent les nouveaux chemins.
- Les routes, propriétés JSON, identifiants de systèmes et données SQL sont conservés.
  Aucun nom de classe n'est enregistré en base ; aucune migration n'est nécessaire.

## Vérification

Une reconstruction complète vérifie les imports, l'assemblage Spring, les parcours
HTTP, la persistance et la relecture des créations. Les tests de fiches vérifient
toujours leurs données et leur indépendance des états de création.
