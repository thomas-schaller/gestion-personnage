# ADR-0019 — Classes, espèces et historiques D&D extensibles

Statut : Accepté.

## Contexte

Les classes, espèces et historiques étaient des enums. Cette représentation
fermait les catalogues aux seules options déclarées dans les types Java, alors
que des suppléments et configurations peuvent en proposer d'autres.

## Décision

Les trois types deviennent des records de définition immuables, avec un
identifiant stable, un nom et les paramètres déjà pris en charge. La fiche et
la création continuent d'être des classes mutables. `CatalogueCreationDD52`
indexe les définitions reçues en configuration et refuse les doublons par catégorie.
Les constantes des types désignent les entrées initiales du SRD ; elles ne sont
pas la liste de toutes les valeurs autorisées.

Le même catalogue est injecté dans le guide, le contrôleur et le codec de
persistance. Les requêtes et réponses conservent leurs identifiants textuels.
Les identifiants inconnus et valeurs JSON non textuelles sont refusés. Les
sauvegardes conservent leur ancienne forme ; des structures de persistance
spécifiques séparent ces identifiants des définitions Java.

Le bonus de PV d'espèce est porté par la configuration au lieu d'un test
`species == DWARF`. Les règles et choix non encore implémentés ne changent pas.

## Compromis

Le catalogue initial conserve ses douze classes, deux espèces et quatre
historiques. Enregistrer une extension ne nécessite pas de modifier une enum,
mais demande de fournir les définitions au catalogue injecté. Une administration
REST et un chargement depuis des fichiers sont des évolutions distinctes.
Les identifiants référencés par les sauvegardes doivent rester résolubles.

## Validation

Les tests ajoutent une classe, une espèce et un historique supplémentaires,
vérifient leur exposition et utilisation par l'API, leurs calculs et leur
sauvegarde/relecture. Ils couvrent les doublons, les identifiants inconnus,
la protection des collections et la compatibilité des anciens JSON.
