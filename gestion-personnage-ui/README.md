# Frontend de gestion-personnage

Workspace Angular de l'ADR-0025 : `personnage-core` (contrats et ports), `personnage-ui` (composants standalone) et `personnage-app` (hôte de démonstration et future application autonome).

## Démarrage

Node 24.24.0, pnpm 11.25.0, Angular 22.3.4 (version alignée sur carnet-aventure).
Depuis ce répertoire :

```sh
pnpm install --frozen-lockfile
pnpm check
pnpm start
```

Démarrer le backend Java sur localhost:8080 ; le serveur Angular sur localhost:4200 relaie /api via proxy.conf.json. En production, configurer un reverse proxy de même origine ou fournir une autre origine avec `providePersonnageHttp`.

## Contrats

- `@thomas-schaller/personnage-core` expose les modèles de l'API, `PERSONNAGE_API`, `TIRAGE_CARACTERISTIQUES` et l'adaptateur HTTP direct. Le port de tirage est facultatif jusqu'à l'intégration de dice-app.
- `@thomas-schaller/personnage-ui` expose FicheExterne, ChampFiche, ValeurFiche et EtapierCreation. FicheExterne reçoit `nom`, `systeme` (identifiant du serveur) et `referenceId` facultatif. Monter une nouvelle instance pour changer de personnage. `referenceChange` émet id et système dès création ou ouverture ; l'hôte est responsable du rattachement. `finalized` signale la finalisation. `saved` / `cancelled` signalent la fermeture.
- Les règles serveur et la version des actions publiées restent l'autorité ; la validation UI ne fait que guider la saisie.
- Aucun import vers carnet-aventure. Les styles SCSS locaux ne requièrent pas Tailwind ni Material. Le thème peut être adapté via `--personnage-text`, `--personnage-surface`, `--personnage-subtle`, `--personnage-border`, `--personnage-muted`, `--personnage-primary`, `--personnage-selected`, `--personnage-selected-text`, `--personnage-error`, `--personnage-error-bg` et `--personnage-error-text`.
- Les composants et leurs tests sont extraits de carnet-aventure (commit ded0559762d9c3fa3c774055e7b2a45f18f62b1f) ; Angular Forms typés pour les champs dynamiques. Les libellés historiques sont français ; traduction anglaise des composants et des catalogues serveur à compléter (T14).
- GitHub Packages est configuré en métadonnées uniquement : aucune publication ni intégration dans carnet-aventure à ce stade.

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
