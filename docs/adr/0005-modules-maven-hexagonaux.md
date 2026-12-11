# ADR-0005 — Modules Maven hexagonaux

- Statut : Accepté
- Date : 2026-12-11
- Remplace : [ADR-0001 — Architecture hexagonale](0001-architecture-hexagonale.md)

## Contexte

La séparation initiale par packages doit évoluer vers des modules Maven explicites
pour rendre les frontières et le sens des dépendances visibles dans la construction.
Le domaine comprend les comportements et calculs métier, au-delà des structures
de données : le nom retenu est donc `personnage-domain`, plutôt que `personnage-model`.

## Décision

Conserver l'architecture hexagonale et ses principes : dépendances dirigées vers
le domaine, accès aux services externes par des ports, séparation des objets métier,
des DTO HTTP et des représentations SQL. L'application reste un seul déploiement.

Créer un parent Maven de type `pom` et cinq modules de type `jar`.
Le parent agrège les modules, centralise les versions avec `dependencyManagement`
et les configurations de plugins avec `pluginManagement`. Chaque module déclare
uniquement ses dépendances utiles ; les dépendances Spring des adaptateurs ne
doivent pas être imposées au domaine ou à l'application par le parent.

### `personnage-domain`

Contient les modèles de personnages, objets-valeurs, invariants et calculs propres
aux deux jeux. Les règles D&D et Anneau Unique sont séparées par packages ; les
concepts sont partagés lorsqu'ils ont le même sens métier.

Aucune dépendance vers les autres modules du projet, Spring, HTTP ou SQL.
Les tests métier s'exécutent sans démarrer d'infrastructure.

### `personnage-application`

Contient les ports entrants, les services de cas d'usage et les ports sortants,
notamment le contrat de sauvegarde et de recherche des personnages.
Orchestre la création guidée, l'application des choix, la modification et la sauvegarde.
Les règles et calculs restent dans le domaine. Les contrats d'entrée et de sortie
des cas d'usage ne dépendent pas de DTO REST ou de représentations de stockage.

Dépend de `personnage-domain`. Reste indépendant de Spring, HTTP et SQL.

### `personnage-rest`

Contient les contrôleurs, DTO HTTP, conversions et traductions des erreurs en
réponses HTTP. Valide la forme des requêtes et appelle les ports entrants.
Les contraintes de jeu sont évaluées par le domaine, via les cas d'usage.

Dépend de `personnage-application` et de `personnage-domain` si les conversions
utilisent directement ses types. Ne dépend pas de la persistance.

### `personnage-persistence`

Implémente les ports sortants de sauvegarde et de recherche. Contient les
représentations de stockage, requêtes, conversions et futures migrations SQL.
Un même module dessert H2 et PostgreSQL ; les différences SQL éventuelles y sont isolées.
Le choix entre JDBC et JPA reste ouvert.

Dépend de `personnage-application` et de `personnage-domain`. Ne dépend pas de REST.

### `personnage-bootstrap`

Contient le point d'entrée, la configuration Spring, les profils d'environnement
et l'assemblage des ports avec leurs implémentations. Assemble les services
d'application sans leur imposer d'annotations Spring.

Dépend de `personnage-application`, `personnage-rest` et `personnage-persistence`,
ainsi que de `personnage-domain` si son code utilise directement ses types.
Seul ce module active le reconditionnement Spring Boot en JAR exécutable.
Les autres modules produisent des JAR de bibliothèque ordinaires.

## Alternatives considérées

- Conserver un module unique : configuration Maven plus courte, mais les
  dépendances techniques restent accessibles à toutes les classes.
- Fusionner REST avec bootstrap : possible, mais mêle le transport HTTP et
  l'assemblage des composants.
- Créer des modules distincts pour chaque jeu dès maintenant : multiplie les
  modules sans besoin établi ; une séparation par packages suffit initialement.
- Créer un module H2 et un module PostgreSQL : les deux bases implémentent les
  mêmes ports ; leur sélection relève de la configuration d'infrastructure.

## Conséquences

- Maven empêche les dépendances vers les modules qui ne sont pas déclarés,
  renforçant l'isolation du domaine et de l'application.
- Les adaptateurs peuvent évoluer séparément en conservant les contrats des ports.
- Les POM, le Dockerfile, les chemins des tests et les commandes de démarrage
  devront être adaptés lors de la migration.
- Le découpage ajoute de la configuration Maven, mais ne crée ni microservices
  ni besoin de déploiements séparés.

## Mise en œuvre

Découpage et noms retenus ; les cinq modules ne sont pas encore créés.
Le [POM actuel](../../pom.xml) et le [point de démarrage](../../src/main/java/fr/gestionpersonnage/bootstrap/GestionPersonnageApplication.java)
restent dans le projet à module unique. Les commandes du README décrivent cet
état exécutable et devront être actualisées avec la migration.

## Références

- [ADR-0002 — Stack Java](0002-java-maven-spring-boot.md).
- [ADR-0003 — Profils de bases de données](0003-profils-bases-de-donnees.md).
- [ADR-0004 — Création guidée et systèmes de règles](0004-creation-guidee-et-systemes-de-regles.md).
