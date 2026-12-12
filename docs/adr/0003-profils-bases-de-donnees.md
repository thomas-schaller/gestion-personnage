# ADR-0003 — H2 en local et PostgreSQL dans Docker et en production

- Statut : Accepté
- Date : 2026-12-11

## Contexte

Le développement local doit fonctionner sans installer PostgreSQL ni exécuter
Docker. L'application doit aussi pouvoir utiliser PostgreSQL en production et
disposer d'un environnement Docker permettant de vérifier ce comportement.

## Décision

Sélectionner la base par les profils Spring, sans changer le code métier :

- `local`, profil par défaut : H2 embarquée dans un fichier sous `data/` pour
  conserver les données après redémarrage.
- `docker` : active le profil partagé `postgres`. Docker Compose lance
  l'application et PostgreSQL, et conserve les données dans un volume nommé.
- `prod` : active également `postgres` et se connecte à une instance PostgreSQL
  fournie par l'environnement de déploiement.

La configuration PostgreSQL utilise `DB_URL`, `DB_USERNAME` et `DB_PASSWORD`, sans
valeur de repli H2. Aucun secret n'est versionné. Le fichier `.env` local à Compose
est ignoré par Git. La console H2 reste désactivée.

Compose attend que PostgreSQL soit sain avant de démarrer l'application. La
configuration fournie expose l'application sur l'interface locale de l'hôte et
n'expose pas le port PostgreSQL.

## Alternatives considérées

- PostgreSQL pour tous les environnements : meilleure homogénéité, mais impose
  une installation ou un conteneur pour travailler localement.
- H2 pour tous les environnements : facilite le démarrage, mais ne répond pas
  au choix d'une base PostgreSQL en production.
- H2 uniquement en mémoire en local : les données disparaîtraient à chaque arrêt.

## Conséquences

- Le démarrage local nécessite seulement Java et Maven.
- Docker permet de vérifier PostgreSQL sans l'installer sur le PC.
- H2 et PostgreSQL ont des différences SQL : les futures migrations et les
  comportements de persistance devront être vérifiés sur les deux bases.
- Le passage d'un profil à l'autre ne transfère pas les données entre les bases.
- La sauvegarde et l'exploitation de PostgreSQL en production restent à prévoir.

## Mise en œuvre

Les [groupes de profils](../../personnage-bootstrap/src/main/resources/application.yml), la
[configuration H2](../../personnage-bootstrap/src/main/resources/application-local.yml), la
[configuration PostgreSQL](../../personnage-bootstrap/src/main/resources/application-postgres.yml) et
[Docker Compose](../../compose.yaml) sont en place.
Les [tests H2](../../personnage-bootstrap/src/test/java/fr/gestionpersonnage/bootstrap/TestBaseLocale.java)
vérifient lecture, écriture et persistance sur disque. Un démarrage Docker avec
connexion PostgreSQL et un endpoint de santé `UP` a été vérifié manuellement.
La migration du schéma des fiches et le stockage JDBC sont maintenant implémentés
selon la décision [ADR-0007](0007-persistance-jdbc-et-concurrence.md). Le
[script HTTP](../../scripts/smoke_api.py) permet de vérifier les parcours sur une
application démarrée avec H2 ou PostgreSQL.

## Références

- [Commandes de démarrage et variables d'environnement](../../README.md).
- [ADR-0001 — Architecture hexagonale](0001-architecture-hexagonale.md).
