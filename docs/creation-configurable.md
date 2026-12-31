# Création générique de personnages (#26)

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

## API et interface

Les routes historiques et les identifiants restent inchangés. Le catalogue
`GET /api/v1/rule-systems` inclut les systèmes configurables ayant au moins une
publication et non archivés ; le nom vient de la dernière publication, jamais
du brouillon administratif. La création, la liste filtrée, la relecture et
le renommage utilisent les routes communes. Une référence existante reste
consultable après archivage (y compris son guide lié à sa publication).

La représentation `data.family = CONFIGURABLE` contient `publication`,
`attributes` et `skills` (listes ordonnées de champs avec `id`, `label`,
`value`, `roll` et `dice`). Le plan `roll` est nul pour une valeur fixe
ou après finalisation ; sinon il contient `faces` et `quantity`.
Une valeur encore non calculée est nulle. Les identifiants peuvent être
identiques entre les deux groupes.

Les actions liées contiennent les routes, les schémas, et la version technique :

- `set-identity` : PUT sur le lien historique `/identity`, nom et version.
- `roll-field` : PUT `/configurable/roll`, corps
  `{"version":0,"group":"CARACTERISTIQUES","field":"FORCE","dice":[1,4,5,6]}`.
  Le groupe est CARACTERISTIQUES ou COMPETENCES. Le serveur rejette les dés
  non entiers, les champs inconnus et les valeurs non conformes.
- `finalize` : POST `/configurable/finalize`, corps `{"version":1}`.
  Réponse 201 et lien de la fiche en Location. Le GET du lien
  `/configurable/sheet` renvoie les valeurs et libellés de la publication.
  Les actions disparaissent de la création finalisée.

Le composant réutilisable FicheExterne détecte la famille depuis la réponse
de création, et présente les champs par groupe. Il utilise le port existant
TIRAGE_TEST pour lancer un groupe générique (adaptateur Dice Roller dans
l'application autonome), puis enregistre les dés bruts. En cas d'échec de
l'enregistrement les dés sont conservés sans relance automatique ; un conflit
409 exige la relecture explicite. Le calcul du score n'est jamais dupliqué
en TypeScript. Le catalogue de l'application autonome vient du serveur.

L'archivage retire le système du catalogue de nouvelles créations ; la
reprise reste possible par identifiant de création. Les tests de jeu pour
les fiches configurables (#27) et le raccordement du carnet restent à faire.
