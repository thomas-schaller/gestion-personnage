# Création générique de personnages — premier lot (#26)

Le modèle ne dépend d'aucune instance particulière de système. Une création
est épinglée à la dernière publication disponible au démarrage ; un système
non publié ou archivé ne permet pas de démarrer. Les créations existantes
continuent à utiliser leur publication, même après archivage ou republication.

## Valeurs initiales

- Une valeur fixe est calculée automatiquement et ne demande aucun dé.
- Une règle de génération fournit un plan par champ (catégorie, identifiant,
  libellé, faces, quantité). Le client exécutera ce groupe via Dice Roller,
  puis transmettra les résultats bruts. Le domaine vérifie taille, faces,
  valeurs et bornes, sélectionne les meilleurs dés et calcule la somme.
- Une décision ne concerne qu'un champ. Caractéristiques et compétences ont
  des espaces d'identifiants distincts. Un tirage valide peut être remplacé
  explicitement pendant le brouillon, mais pas après finalisation. Aucun
  tirage automatique ou implicite, aucune preuve anti-triche.
- Les valeurs fixes et les tirages déjà saisis sont relus sans changer de
  publication. Une fiche est finalisable lorsque le nom et tous les champs
  sont renseignés. Le noyau et la fiche dérivent des règles publiées, jamais
  du catalogue modifiable. L'âge n'est pas exigé dans ce parcours minimal
  (0 = non renseigné pour respecter le contrat commun de fiche).

## Persistance

La migration V7 ajoute à `character_creations` une référence nullable
`system_version` vers `configurable_system_versions(system_id, version)`.
Les créations historiques la laissent nulle. Le JSON configurable, schéma 1,
conserve les groupes bruts séparés par catégorie ; les valeurs sont calculées
à partir de la publication immuable. L'écriture compare la révision technique,
le système et sa publication. Le numéro de publication ne change jamais.

Le cas d'utilisation de création lit la dernière version et insère la ligne
dans la transaction d'administration afin de ne pas courir contre l'archivage
ou la publication. La finalisation clôture atomiquement cette même ligne :
dans cette V1 sans progression ni édition après clôture, la fiche configurable
est une projection du brouillon finalisé, sans table de fiche redondante.
Les familles D&D et Anneau Unique gardent leurs propres codecs et tables.

## À venir

Le parcours REST, les guides/découverte et les composants Angular réutilisables
seront raccordés au lot suivant. Ce lot n'active pas les systèmes configurables
dans le catalogue public et n'ajoute pas encore de tests de jeu pour la fiche.
