# ADR-0002 — Java 21, Maven et Spring Boot

- Statut : Accepté
- Date : 2026-12-11

## Contexte

Le projet doit être développé en Java et fournir des webservices REST. Il faut
configurer les environnements H2 et PostgreSQL et construire une application
exécutable localement ou dans Docker.

## Décision

Utiliser Java 21 comme version cible, Maven pour la construction et Spring Boot
pour le démarrage, l'adaptateur HTTP et l'intégration de l'infrastructure.
Spring Boot apporte les profils de configuration et un endpoint de santé.
Le domaine et les cas d'usage restent indépendants de Spring conformément à
la décision [ADR-0001](0001-architecture-hexagonale.md).

Produire un JAR exécutable et une image Docker construite en deux étapes :
compilation et tests avec un JDK, puis exécution avec un JRE Java 21.

## Alternatives considérées

- Quarkus : option pertinente pour des contraintes fortes de démarrage ou de
  mémoire ; aucune contrainte de cette nature ne motive ce choix pour le moment.
- Assemblage manuel d'une stack Java : davantage de configuration à maintenir
  pour le démarrage, HTTP et l'accès aux bases de données.

## Conséquences

- Une seule chaîne Maven sert aux tests et à la construction du livrable.
- L'infrastructure bénéficie des conventions Spring Boot.
- La configuration automatique de Spring nécessite de comprendre les conditions
  d'activation de ses composants.
- Les dépendances doivent être entretenues ; cet ADR ne fige pas leurs versions
  correctives et ne décide pas d'une compilation native.

## Mise en œuvre

Le [parent Maven](../../pom.xml) cible Java 21 et utilise actuellement Spring Boot 4.2.0.
Cette mise à jour apporte les correctifs de sécurité de Spring Framework 7.1.
Le module de compatibilité `spring-boot-jackson2` conserve les contrats JSON
et le format des sauvegardes ; le convertisseur HTTP utilise explicitement
Jackson 2 via `spring.http.converters.preferred-json-mapper=jackson2`.
Les starters Web, JDBC, Actuator et Test sont déclarés dans les modules techniques
concernés, selon la décision [ADR-0005](0005-modules-maven-hexagonaux.md). Le [Dockerfile](../../Dockerfile)
construit et teste le JAR puis l'exécute avec un utilisateur non privilégié.
Le choix JDBC et Flyway est précisé dans la décision [ADR-0007](0007-persistance-jdbc-et-concurrence.md).

## Références

- [ADR-0001 — Architecture hexagonale](0001-architecture-hexagonale.md).
- [ADR-0003 — Profils de bases de données](0003-profils-bases-de-donnees.md).
