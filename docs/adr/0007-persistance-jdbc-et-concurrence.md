# ADR-0007 — Persistance JDBC, migrations et concurrence

- Statut : Accepté
- Date : 2026-12-11
- Complète : [ADR-0003](0003-profils-bases-de-donnees.md) et [ADR-0005](0005-modules-maven-hexagonaux.md)

## Contexte

Les brouillons et les fiches doivent survivre au redémarrage avec H2 et PostgreSQL.
Les deux jeux ont des choix différents. Deux clients peuvent modifier la même fiche.

## Décision

Implémenter le port de persistance avec Spring JDBC et faire évoluer le schéma avec
Flyway. Stocker les métadonnées communes dans des colonnes SQL et les choix typés
de chaque jeu dans une colonne texte sérialisée en JSON. Le domaine reste sans
annotation de persistance ou de sérialisation ; l'adaptateur choisit le type à relire
à partir du système de règles stocké.

Ne pas persister les valeurs calculées : le domaine les recalcule depuis les choix
validés lors de la lecture de la fiche. Une évolution des calculs peut donc changer
les valeurs dérivées des fiches existantes ; elle devra être documentée et testée.
Les évolutions des formats JSON nécessiteront une migration des données existantes.

Chaque modification exige une version. L'écriture effectue un `UPDATE` conditionné
par l'identifiant et la version précédente, et incrémente cette version. Si aucune
ligne n'est modifiée, retourner un conflit. Une sauvegarde porte sur une seule ligne
et constitue une opération SQL atomique ; les validations précèdent l'écriture.

Les horodatages sont des instants UTC à la microseconde pour un aller-retour stable
sur H2 et PostgreSQL. Les listes sont paginées et triées par date puis identifiant.

## Alternatives considérées

- JPA : apporte un modèle de mapping plus riche, inutile pour cette première
  sauvegarde d'agrégat sur une ligne ; reste envisageable via le même port.
- Une colonne SQL par choix de chaque jeu : multiplie les champs spécifiques
  alors que les recherches actuelles portent sur les métadonnées communes.
- Sauvegarde sans version : risque d'écraser silencieusement les modifications
  d'un autre client.
- JSONB PostgreSQL : exclurait un schéma identique sous H2.

## Conséquences

- Le domaine et les cas d'usage ne dépendent pas du moteur SQL ou de Jackson.
- Les deux bases partagent la première migration et les requêtes JDBC.
- Les choix JSON ne sont pas directement indexés pour des recherches métier fines.
- Les conflits imposent au client de relire et réconcilier la fiche.
- Des écritures futures sur plusieurs tables devront définir une transaction adaptée.

## Mise en œuvre

L'[adaptateur JDBC](../../personnage-persistence/src/main/java/fr/gestionpersonnage/adapter/out/persistence/creation/DepotCreationsPersonnagesJdbc.java)
et la [migration V1](../../personnage-persistence/src/main/resources/db/migration/V1__create_character_sheets.sql)
sont en place. Les tests REST et de persistance vérifient les allers-retours et le
refus atomique d'une seconde écriture utilisant une version périmée.

Depuis la décision [ADR-0008](0008-fiches-polymorphes-et-fabriques.md), l'adaptateur reconstitue
`FichePersonnageDD52` ou `FichePersonnageAnneauUniqueV2` à partir des mêmes colonnes
et du même JSON. La reconstitution préserve les versions et les statuts historiques.

## Références

- [Port de persistance](../../personnage-application/src/main/java/fr/gestionpersonnage/application/creation/DepotCreationsPersonnages.java).
- [Script de vérification HTTP](../../scripts/smoke_api.py).
