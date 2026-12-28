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
pnpm add @thomas-schaller/personnage-core@0.1.0 @thomas-schaller/personnage-ui@0.1.0
```

Configurer les ports dans l'application hôte, selon son authentification et
son mode d'accès au lanceur de dés. Le dépôt ne modifie pas la visibilité des packages.

### Tests de jeu depuis une fiche finalisée

Les boutons des bonus ouvrent un panneau de jet. Le port facultatif `TIRAGE_TEST` (de
`personnage-core`) reçoit des groupes de dés bruts ; l’application hôte fournit son
adaptateur au lanceur de dés. Sans ce port, la fiche reste consultable comme auparavant.

- D&D 2024 : test de caractéristique, test de compétence ou jet de sauvegarde.
  Normal, avantage ou désavantage ; degré de difficulté facultatif. Le résultat
  utilise le bonus déjà affiché sur la fiche (maîtrise et expertise incluses pour
  les compétences). Un 1 ou un 20 naturel ne constitue pas un échec ou une
  réussite automatique de ces tests.
- Anneau Unique : tests de compétences communes, rang et seuil de réussite issus
  de la fiche. Une compétence favorite propose un jet favorisé. Les états
  épuisé/mélancolique sont des options du jet, car la fiche initiale ne suit pas
  encore tous les états en cours de jeu. Aucun point d'Espoir n'est dépensé.

Le calcul est pur (`groupesTest`, `resoudreTest`) ; le jet ne modifie ni la
fiche ni le journal. Les attaques, jets spéciaux, dépense d'Espoir et suivi des
états persistants ne font pas partie de cette évolution.
