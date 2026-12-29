# Décisions d'architecture (ADR)

Un ADR (*Architecture Decision Record*) décrit une décision durable, son contexte,
les alternatives étudiées et ses conséquences. Les ADR sont versionnés avec le code.
Le statut « Accepté » décrit une décision retenue ; la rubrique « Mise en œuvre »
précise ce qui existe effectivement dans le projet.

## Index

- [0001 — Architecture hexagonale](0001-architecture-hexagonale.md) — Remplacé par ADR-0005.
- [0002 — Java 21, Maven et Spring Boot](0002-java-maven-spring-boot.md) — Accepté.
- [0003 — H2 en local et PostgreSQL dans Docker et en production](0003-profils-bases-de-donnees.md) — Accepté.
- [0004 — Création guidée et règles propres à chaque système](0004-creation-guidee-et-systemes-de-regles.md) — Accepté.
- [0005 — Modules Maven hexagonaux](0005-modules-maven-hexagonaux.md) — Accepté.
- [0006 — Parcours guidé initial et validation du noyau](0006-parcours-guide-initial.md) — Accepté.
- [0007 — Persistance JDBC, migrations et concurrence](0007-persistance-jdbc-et-concurrence.md) — Accepté.
- [0008 — Fiches polymorphes et fabriques](0008-fiches-polymorphes-et-fabriques.md) — Accepté.
- [0009 — Systèmes par implémentations](0009-systemes-par-implementations.md) — Accepté.
- [0010 — Packages par système](0010-packages-par-systeme.md) — Accepté.
- [0011 — Fournisseurs de systèmes singletons](0011-fournisseurs-systemes-singletons.md) — Accepté.
- [0012 — Création en cours et fiche personnage complète](0012-creation-et-fiche-personnage.md) — Accepté.
- [0013 — Parcours de création propres aux systèmes](0013-parcours-propres-aux-systemes.md) — Accepté.
- [0014 — Packages dédiés à la création](0014-packages-dedies-creation.md) — Accepté.
- [0015 — Fiches personnage mutables](0015-fiches-mutables.md) — Accepté.
- [0016 — Culture et configuration de création](0016-culture-et-culture-creation.md) — Accepté.
- [0017 — Suivi en jeu de la fiche Anneau Unique](0017-suivi-fiche-anneau-unique.md) — Accepté.

- [0018 — Finalisation et effets culturels de l’Anneau Unique](0018-finalisation-anneau-unique.md) — Accepté.

- [0019 — Catalogues D&D extensibles](0019-catalogues-dnd-extensibles.md) — Accepté.

- [0020 — Configurations enrichies et données cumulées D&D](0020-configurations-et-donnees-cumulees-dnd.md) — Accepté.

- [0021 — Finalisation et effets D&D de niveau 1](0021-finalisation-et-effets-dnd.md) — Accepté.

- [0022 — Origines du SRD complètes au niveau 1](0022-origines-srd-completes-au-niveau-un.md) — Accepté.

- [0023 — Parcours des origines publié et écritures atomiques](0023-parcours-origines-publie-et-atomique.md) — Accepté.

- [0025 — Composants Angular réutilisables de gestion des personnages](0025-composants-angular-reutilisables.md) — Proposé.

- [0026 — Centraliser la résolution des tests de personnage](0026-resolution-centralisee-des-tests.md) — Accepté.

- [0027 — Systèmes de jeu et règles configurables](0027-systemes-et-regles-configurables.md) — Proposé.

## Rédiger un ADR

1. Copier le [modèle](template.md) dans un fichier `NNNN-titre-court.md`, avec le
   prochain numéro disponible. Ne pas renuméroter les ADR existants.
2. Décrire le problème, la décision, les alternatives et les compromis concrets.
3. Utiliser le statut « Proposé » tant qu'une décision reste à prendre, puis
   « Accepté » ou « Rejeté ». Ajouter le document à cet index.
4. Si une décision acceptée change, créer un nouvel ADR et marquer le précédent
   « Remplacé par ADR-NNNN », avec un lien vers son successeur. Conserver les
   motivations historiques ; ne pas réécrire l'ancienne décision comme si elle
   avait toujours été différente.

Actualiser la rubrique « Mise en œuvre » lorsque le code évolue. Un changement de
version technique ne nécessite un nouvel ADR que s'il modifie un choix ou un
compromis d'architecture. Les commandes d'exploitation restent dans le README principal.

- [ADR-0024 — Parcours de l’Anneau Unique publié](0024-parcours-anneau-unique-publie.md)
