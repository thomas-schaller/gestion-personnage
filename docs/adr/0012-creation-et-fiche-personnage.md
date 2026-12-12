# ADR-0012 — Création en cours et fiche personnage complète

- Statut : Accepté
- Date : 2026-12-11
- Amende : [ADR-0006](0006-parcours-guide-initial.md), [ADR-0007](0007-persistance-jdbc-et-concurrence.md) et [ADR-0008](0008-fiches-polymorphes-et-fabriques.md)

## Contexte

Les objets nommés `FichePersonnage` représentaient des choix partiels, un statut de
brouillon et des étapes. Ils confondaient le parcours de création avec son résultat.
L'utilisateur précise qu'une fiche doit être complète et prête à jouer. Un noyau
d'origine et de caractéristiques validé ne suffit pas à produire cette fiche.

## Décision

Le modèle actuellement implémenté représente une `CreationPersonnage`, avec deux
implémentations dans les packages de leurs jeux : `CreationPersonnageDD52` et
`CreationPersonnage`. Les choix partiels, brouillons, étapes et aperçus
des calculs appartiennent à cette création. Les métadonnées, fabriques, registres,
services, ports, codecs et DTO sont nommés en conséquence.

Le noyau peut être validé avec le statut `CORE_VALIDATED`. L'étape suivante devient
`TO_BE_COMPLETED`, en remplacement de `DONE` : les étapes encore nécessaires pour
une fiche prête à jouer restent à développer. Changer les choix du noyau le remet
à l'état `DRAFT` et invalide les choix dépendants comme auparavant.

Une fiche personnage désigne exclusivement le résultat complet prêt à jouer. Le
code actuel ne produit donc aucune fiche finale et ne propose aucune finalisation.
Les anciens types de fiches partielles sont remplacés par des types de création.
Une implémentation de fiche finale sera introduite lorsque ses données et règles
seront couvertes ; elle ne portera ni statut de brouillon ni étapes de création.

Les ressources REST sont exposées sur `/api/v1/character-creations` au lieu de
`/api/v1/characters`, et le code d'absence devient `CREATION_NOT_FOUND`. Le catalogue
des systèmes et les propriétés des choix et calculs restent identiques. Les clients
doivent adapter les chemins, le code d'absence et la valeur de `nextStep`.

Une migration Flyway V2 renomme `character_sheets` en `character_creations` sans
modifier les identifiants, versions, dates, statuts ni choix JSON. La migration V1
reste inchangée. Les anciens enregistrements `CORE_VALIDATED` sont relus comme des
créations inachevées, sans les promouvoir en fiches finales.

## Alternatives considérées

- Ajouter une fiche finale dès validation du noyau : présenterait un résultat
  incomplet comme prêt à jouer, contrairement à la définition métier retenue.
- Conserver les noms de fiche pour les brouillons : maintiendrait la confusion
  entre le processus et son résultat.
- Ajouter un contrat de fiche finale sans données ni implémentation : ne garantirait
  aucune complétude et imposerait des signatures avant de modéliser les règles manquantes.

## Vérification

- Les tests du domaine vérifient que les créations des deux jeux restent à l'étape
  `TO_BE_COMPLETED` après validation du noyau et après renommage.
- Les parcours REST couvrent la sauvegarde, la reprise, les erreurs, les versions
  concurrentes et la relecture des anciennes données comme créations inachevées.
- Un test Flyway H2 vérifie la migration V1 vers V2 avec des données existantes.
- La migration SQL a aussi été exécutée dans une instance temporaire de PostgreSQL 17 en vérifiant
  la conservation des données ; le conteneur de test a ensuite été supprimé.

## Mise en œuvre

- [Contrat de création](../../personnage-domain/src/main/java/fr/gestionpersonnage/domain/creation/CreationPersonnage.java).
- [Création D&D](../../personnage-domain/src/main/java/fr/gestionpersonnage/domain/dnd52/creation/CreationPersonnageDD52.java).
- [Création Anneau Unique](../../personnage-domain/src/main/java/fr/gestionpersonnage/domain/anneauunique2/creation/CreationPersonnageAnneauUnique2.java).
- [Service des créations](../../personnage-application/src/main/java/fr/gestionpersonnage/application/creation/ServiceCreationsPersonnages.java).
- [Contrôleur des créations](../../personnage-rest/src/main/java/fr/gestionpersonnage/adapter/in/rest/creation/ControleurCreationsPersonnages.java).
- [Migration de la table](../../personnage-persistence/src/main/resources/db/migration/V2__rename_character_sheets_to_creations.sql).

La décision [ADR-0013](0013-parcours-propres-aux-systemes.md) remplace les étapes génériques
et `TO_BE_COMPLETED` par les étapes et sous-étapes propres à chaque jeu. La séparation
entre création inachevée et fiche finale reste applicable.

Le contrat `FichePersonnage` et ses implémentations immuables `FichePersonnageDD52`
et `FichePersonnage` sont désormais présents pour représenter les données
finales, fournies explicitement et sans étapes ni brouillon. Le parcours existant
ne les produit pas automatiquement après validation du seul noyau. Voir le
[repère des types dans le README](../../README.md).

La décision [ADR-0015](0015-fiches-mutables.md) remplace ces records de fiche par des classes
mutables, avec une identité fixe et des modifications validées.

La finalisation de l’Anneau Unique est désormais décrite par la décision [ADR-0018](0018-finalisation-anneau-unique.md), qui complète cette séparation sans la remettre en cause.
