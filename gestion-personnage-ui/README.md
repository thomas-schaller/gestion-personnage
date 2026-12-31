# Frontend de gestion-personnage

Workspace Angular de l'ADR-0025 : `personnage-core` (contrats et ports), `personnage-ui` (composants standalone) et `personnage-app` (hôte de démonstration et future application autonome).

## Démarrage

Pour démarrer l'application complète sans installer Node sur l'hôte, suivre
[le guide Docker Compose](../README.md#application-complète-dans-docker).
L'interface Docker est disponible par défaut sur <http://localhost:8088>.

Node 24.24.0, pnpm 11.25.0, Angular 22.3.4 (version alignée sur carnet-aventure).
Configurer `NODE_AUTH_TOKEN` avec un jeton de lecture GitHub Packages (PAT classique
avec `read:packages` et les droits sur ces packages) dans l’environnement, sans
le versionner. Ajouter la ligne suivante dans le fichier utilisateur `~/.npmrc`
(pnpm n’expanse pas les jetons d’un fichier de projet) :

```ini
//npm.pkg.github.com/:_authToken=${NODE_AUTH_TOKEN}
```

En CI, le dépôt doit être autorisé à lire les packages dice dans
leurs paramètres Actions, ou le secret `PACKAGES_READ_TOKEN` doit être fourni.
La configuration pnpm exempte uniquement les quatre versions internes 0.1.0
(de l’âge minimal des releases), dont la publication et les empreintes ont été
vérifiées par la CI dice-roller. Les autres dépendances gardent la politique normale.
Depuis ce répertoire :

```sh
pnpm install --frozen-lockfile
pnpm check
pnpm start
```

Démarrer le backend gestion-personnage sur localhost:8080 et le backend dice-roller
sur localhost:8081 (par exemple avec `SERVER_PORT=8081`). Le serveur Angular sur
localhost:4200 relaie `/api/v1/rolls` vers dice-roller et les autres routes
`/api/**` vers gestion-personnage. En production, reproduire ce routage dans un reverse
proxy de même origine ou configurer les adaptateurs avec une autre origine.

## Contrats

- `@thomas-schaller/personnage-core` expose les modèles de l'API, `PERSONNAGE_API`, `TIRAGE_CARACTERISTIQUES` et l'adaptateur HTTP direct. Le port de tirage reste facultatif pour les hôtes ; personnage-app le fournit via l’adaptateur HTTP de dice-app.
- `@thomas-schaller/personnage-ui` expose FicheExterne, ChampFiche, ValeurFiche et EtapierCreation. FicheExterne reçoit `nom`, `systeme` (identifiant du serveur) et `referenceId` facultatif. Monter une nouvelle instance pour changer de personnage. `referenceChange` émet id et système dès création ou ouverture ; l'hôte est responsable du rattachement. `finalized` signale la finalisation. `saved` / `cancelled` signalent la fermeture.
- Les règles serveur et la version des actions publiées restent l'autorité ; la validation UI ne fait que guider la saisie.
- Aucun import vers carnet-aventure. Les styles SCSS locaux ne requièrent pas Tailwind ni Material. Le thème peut être adapté via `--personnage-text`, `--personnage-surface`, `--personnage-subtle`, `--personnage-border`, `--personnage-muted`, `--personnage-primary`, `--personnage-selected`, `--personnage-selected-text`, `--personnage-error`, `--personnage-error-bg` et `--personnage-error-text`.
- Les composants et leurs tests sont extraits de carnet-aventure (commit ded0559762d9c3fa3c774055e7b2a45f18f62b1f) ; Angular Forms typés pour les champs dynamiques. Les libellés historiques sont français ; traduction anglaise des composants et des catalogues serveur à compléter (T14).
- L’adaptateur HTTP de dice-app est réutilisé uniquement dans personnage-app. Il demande six groupes de 4d6, vérifie le contrat de réponse et transmet les valeurs brutes à personnage-ui. Les dépendances npm dice sont fixées à 0.1.0 et téléchargées depuis GitHub Packages. Aucune dépendance dice n’est imposée aux packages publiés.
- L’intégration des packages publiés dans carnet-aventure reste une étape distincte.

## Dépendances autorisées

```mermaid
flowchart TD
  APP[personnage-app] --> UI[personnage-ui]
  APP --> CORE[personnage-core]
  UI --> CORE
  CORE --> PORT[Port API et port de tirage]
  HTTP[Adaptateur HTTP] -. implémente .-> PORT
  HTTP --> API[Backend Java]
```

Les tests de régression sont exécutés avec Vitest et le TestBed Angular ; les contrôles de frontières sont effectués par Dependency Cruiser.

## Publication GitHub Packages

Les deux bibliothèques sont distribuées au format Angular Package Format (APF).
Le workflow `personnage-packages.yml` publie depuis `main` uniquement après
`pnpm check`, sur modification de `release.json` ou déclenchement manuel.
Il publie core puis UI avec le jeton éphémère GitHub Actions et vérifie
l'intégrité de chaque version dans le registre. Il refuse de remplacer une version
déjà publiée avec un contenu différent. Pour vérifier les artefacts sans publier :

```sh
pnpm build:libs
node tools/publish-packages.mjs --dry-run
```

Pour une nouvelle release, modifier les versions des deux manifests et
`release.json`, ainsi que la peer dependency de core dans UI.

Pour installer depuis un autre projet, configurer le registre dans son `.npmrc` :

```ini
@thomas-schaller:registry=https://npm.pkg.github.com
//npm.pkg.github.com/:_authToken=${NODE_AUTH_TOKEN}
```

Puis, avec un token autorisé à lire ces packages (ne jamais le versionner) :

```sh
pnpm add @thomas-schaller/personnage-core@0.1.6 @thomas-schaller/personnage-ui@0.1.6
```

Configurer les ports dans l'application hôte, selon son authentification et
son mode d'accès au lanceur de dés. Le dépôt ne modifie pas la visibilité des packages.

### Tests de jeu depuis une fiche finalisée (ADR-0026)

Les boutons de la fiche de l'application autonome ouvrent un panneau lorsque le
catalogue de tests publié par le serveur contient le test correspondant. Sans le
port facultatif `TIRAGE_TEST`, la fiche reste consultable sans lancer de dés.

- `TestsPersonnageApi` (core) consulte le catalogue et prépare le test avec la
  version de la fiche et les options choisies.
- `FormulaireTestPersonnage` (UI) affiche les choix génériques du catalogue et
  émet une demande ; il ne connaît ni le système de règles ni le lanceur.
- L'hôte fournit `TIRAGE_TEST`, qui lance les groupes préparés par l'API.
  Les valeurs brutes sont transmises à `TestsPersonnageApi.resoudre`.
- Le serveur fournit le résultat interprété ; le client affiche sa description,
  son total et sa réussite. En cas d'échec de résolution, les dés sont conservés
  dans le panneau pour réessayer la même demande. Fermer le panneau annule le test.

Les anciens calculs TypeScript `groupesTest` et `resoudreTest` ont été retirés.
Aucune mutation de fiche ni d'entrée de journal n'est effectuée par ces composants.
Le Carnet utilisera le formulaire et le contrat dans son journal pour choisir
l'orchestration selon qu'il s'agit d'un PJ ou PNJ.

Le périmètre métier reste celui de l'ADR-0026 : caractéristiques, compétences et
sauvegardes D&D ; compétences communes de l'Anneau Unique. Les effets spéciaux,
la dépense de ressources et le suivi persistant des états restent hors périmètre.

### Catalogue de règles configurables (ADR-0027)

Dans l’application autonome, ouvrir **Catalogue de règles** pour consulter,
filtrer, créer et modifier les règles du serveur. L’éditeur utilise les
capacités de `GET /api/v1/admin/rule-types` : les paramètres sont générés
selon la mécanique sélectionnée, sans saisie de code ou de JSON.

Les versions techniques sont transmises lors des modifications et suppressions.
Un conflit interdit toute nouvelle sauvegarde de la saisie périmée jusqu’à
relecture explicite du catalogue. La suppression nécessite une confirmation et
des références de travail vérifiées ; le serveur contrôle à nouveau ces
références au moment de la suppression. Les publications antérieures restent
autonomes. Une règle supprimée ne peut pas réutiliser son ancien identifiant.

Le contrat `AdministrationRegles` de core utilise le port HTTP existant ;
l’écran reste dans personnage-app et n’est pas embarqué dans carnet-aventure.
Les règles Java historiques ne sont pas modifiables depuis ce catalogue.
Les systèmes configurables ne sont pas encore proposés pour créer une fiche :
leur écran de configuration et leur parcours de création sont des lots distincts.
L’API d’administration doit rester dans un déploiement local ou protégé.

### Configuration des systèmes de jeu (ADR-0027)

L’onglet **Systèmes de jeu** utilise le client `AdministrationSystemes` dans
personnage-core et le catalogue des règles. Les systèmes historiques sont
consultables en lecture seule. Un système configurable possède un brouillon
éditable avec caractéristiques, compétences, bornes et associations aux règles
de création et de test. L'interface filtre les règles par catégorie ; le serveur
reste responsable de la validation des combinaisons et des bornes.

Une sauvegarde modifie seulement la révision technique. Une publication,
confirmée séparément sur une configuration enregistrée, crée un instantané
métier immuable. Le numéro publié et la révision technique sont distincts.
L'écran relit le système après publication et interdit de republier tant
qu'une relecture ayant échoué n'a pas été rétablie. Les instantanés anciens
restent consultables, y compris après archivage du système.

Ce lot ne rend pas les systèmes configurables sélectionnables lors de la
création des personnages : le parcours générique et son intégration au
catalogue public restent à implémenter.
