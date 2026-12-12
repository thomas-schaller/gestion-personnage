# ADR-0001 — Architecture hexagonale

- Statut : Remplacé par [ADR-0005](0005-modules-maven-hexagonaux.md)
- Date : 2026-12-11

La décision ADR-0005 conserve les principes hexagonaux décrits ici et remplace le choix
initial d'un module Maven unique par cinq modules.

## Contexte

L'application doit créer et modifier des fiches par une API REST et appliquer les
règles de plusieurs jeux. Les règles et calculs doivent pouvoir être testés sans
serveur HTTP ni base de données. Le stockage varie selon l'environnement.

## Décision

Adopter une architecture hexagonale avec les responsabilités suivantes :

- `domain` : modèles, invariants et calculs métier, indépendants de Spring, HTTP et SQL.
- `application` : orchestration des cas d'usage et définition des ports entrants
  et sortants nécessaires, notamment pour la persistance.
- `adapter.in.rest` : traduction des requêtes HTTP en appels aux cas d'usage et
  conversion des résultats et erreurs en réponses HTTP.
- `adapter.out.persistence` : implémentation des ports de persistance.
- `bootstrap` : configuration Spring et assemblage des composants.

Les dépendances vont des adaptateurs vers l'application et le domaine.
Le domaine ne dépend pas des adaptateurs ; l'application accède aux services
externes par ses ports. Les DTO REST et les représentations de stockage restent
dans les adaptateurs, séparés des modèles métier.

Commencer dans un seul module Maven, avec une séparation par packages. Une séparation
en modules Maven pourra faire l'objet d'une décision ultérieure si elle devient utile.

## Alternatives considérées

- Contrôleurs accédant directement au stockage : moins de code initial, mais
  couplage des règles métier à HTTP et à la persistance.
- Plusieurs services déployables : complexité d'exploitation et de communication
  sans besoin établi de déploiement indépendant.

## Conséquences

- Les calculs peuvent être testés indépendamment de l'infrastructure.
- Le changement de stockage ne doit pas modifier les règles métier.
- Les ports et les conversions entre représentations ajoutent du code.
- La séparation par packages exige de contrôler le sens des dépendances lors
  des évolutions ; le module Maven unique ne l'impose pas à la compilation.

## Mise en œuvre

Lors de cette décision initiale, seul le point de démarrage Spring existait.
Il est désormais situé dans le [module bootstrap](../../personnage-bootstrap/src/main/java/fr/gestionpersonnage/bootstrap/ApplicationGestionPersonnages.java).
Le découpage Maven actuel est décrit dans la décision [ADR-0005](0005-modules-maven-hexagonaux.md).
Les ports et le premier parcours métier sont désormais implémentés selon les
[ADR-0006](0006-parcours-guide-initial.md) et [ADR-0007](0007-persistance-jdbc-et-concurrence.md).

## Références

- [ADR-0002 — Stack Java](0002-java-maven-spring-boot.md).
- [ADR-0004 — Création guidée et systèmes de règles](0004-creation-guidee-et-systemes-de-regles.md).
