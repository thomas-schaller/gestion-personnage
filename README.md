# Gestion de personnages

Projet Java 21 / Maven / Spring Boot destiné à la création guidée et à la modification
de personnages pour l'Anneau Unique v2 et D&D 2024 (SRD 5.2).

Ce premier socle configure le démarrage et les bases de données. Les endpoints métier,
le schéma des fiches et les moteurs de règles ne sont pas encore implémentés.

## Décisions d'architecture

Les décisions, leurs motivations, les alternatives et leurs conséquences sont
consignées dans les [ADR du projet](docs/adr/README.md).

## Démarrage local avec H2

Prérequis : JDK 21 ou supérieur et Maven 3.6.3 ou supérieur.

```bash
mvn clean verify
java -jar personnage-bootstrap/target/personnage-bootstrap-0.0.1-SNAPSHOT.jar
```

Sans profil explicite, le profil `local` est sélectionné. La base H2 est enregistrée
dans `data/gestion-personnage.mv.db` et conservée après redémarrage. Aucun serveur
de base de données ni Docker n'est nécessaire. La console H2 est désactivée.

Vérifier l'application : `http://localhost:8080/actuator/health`.

Pour lancer avec le plugin Maven depuis la racine, installer d'abord les modules
dans le dépôt Maven local, puis cibler uniquement le module exécutable :

```bash
mvn clean install
mvn -pl personnage-bootstrap spring-boot:run
```

Le plugin conserve la racine du projet comme répertoire de travail : la base H2
reste dans `data/`, comme avec la commande `java -jar` lancée depuis la racine.

## Application et PostgreSQL dans Docker

Prérequis : Docker et Docker Compose. Java et Maven ne sont pas nécessaires sur l'hôte.

```bash
cp .env.example .env
# Remplacer DB_PASSWORD dans .env avant le lancement.
docker compose up --build -d
docker compose logs -f app
```

Le profil `docker` active la configuration PostgreSQL. Compose démarre PostgreSQL
et attend qu'il soit disponible avant de lancer l'application. L'API est accessible
sur `http://localhost:8080`, uniquement depuis l'hôte. PostgreSQL n'expose aucun port
sur l'hôte. Les données sont conservées dans le volume `postgres-data`.

```bash
docker compose down
```

Cette commande conserve les données. `docker compose down -v` supprime également
le volume et toutes ses données.

## Production avec PostgreSQL

Le même JAR ou la même image Docker peuvent être utilisés. Fournir ces variables
via l'environnement de déploiement ou son gestionnaire de secrets :

- `SPRING_PROFILES_ACTIVE=prod`
- `DB_URL=jdbc:postgresql://serveur:5432/gestion_personnage`
- `DB_USERNAME=gestion_personnage`
- `DB_PASSWORD` : mot de passe de la base
- `PORT` : facultatif, `8080` par défaut

```bash
mvn clean verify
java -jar personnage-bootstrap/target/personnage-bootstrap-0.0.1-SNAPSHOT.jar
```

Le profil `prod` active PostgreSQL, sans repli automatique sur H2. Le fichier `.env`
est lu par Docker Compose ; il n'est pas chargé automatiquement par `java -jar` ou Maven.
La configuration Compose fournie sert à l'exécution locale avec PostgreSQL ; le
déploiement public, l'authentification et HTTPS restent à configurer.

## Modules Maven

- `personnage-domain` : modèles, invariants et calculs propres à chaque système,
  sans dépendance Spring, HTTP ou SQL.
- `personnage-application` : cas d'usage et ports pour la création guidée,
  les calculs et la modification.
- `personnage-rest` : contrôleurs REST, DTO et traduction des erreurs en réponses HTTP.
- `personnage-persistence` : implémentation des ports de sauvegarde pour H2 et PostgreSQL.
- `personnage-bootstrap` : démarrage Spring, configuration et assemblage des composants ;
  seul module produisant le JAR exécutable.

Le [parent Maven](pom.xml), de type `pom`, regroupe les cinq modules et centralise
les versions des dépendances internes et la configuration de construction.
Le [détail des responsabilités et dépendances](docs/adr/0005-modules-maven-hexagonaux.md)
est documenté dans l'ADR-0005. Le domaine n'a aucune dépendance technique ;
l'application dépend du domaine ; REST et persistance dépendent de l'application ;
bootstrap assemble les composants. Les dépendances Spring sont déclarées uniquement
dans les modules techniques.

Les modules et leurs packages sont créés. Le point d'entrée, les profils et les
tests de démarrage résident dans `personnage-bootstrap`. Les cas d'usage et les
implémentations métier restent à développer.

Le choix H2/PostgreSQL concerne les adaptateurs
de persistance et doit rester sans effet sur les calculs métier. Les migrations seront
ajoutées avec le modèle des fiches et devront être vérifiées sur les deux bases : H2
ne reproduit pas entièrement le comportement de PostgreSQL. Les données locales H2
ne sont pas transférées automatiquement vers PostgreSQL.

## Vérification

```bash
mvn verify
```

Les tests vérifient le profil local par défaut, la lecture/écriture et la persistance
H2 sur disque. La validation PostgreSQL nécessite de lancer l'environnement Docker.
