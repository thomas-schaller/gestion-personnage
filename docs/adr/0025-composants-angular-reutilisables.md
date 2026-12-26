# ADR-0025 — Composants Angular réutilisables de gestion des personnages

- Statut : Accepté (T01 à T20 validées le 26 décembre 2026)
- Date : 2026-12-26
- Complète les ADR-0012, ADR-0013, ADR-0015, ADR-0023 et ADR-0024.

## Contexte

Le backend de gestion-personnage possède déjà le domaine, la persistance et
l'API REST de création guidée et de consultation pour D&D 2024 et L'Anneau
Unique V2. Il ne contient pas encore de frontend Angular sur main.

Le frontend de carnet-aventure héberge ces interfaces dans
`aventure-ui/src/app/personnages` : FicheExterne combine création, reprise,
rattachement et affichage ; ChampFiche et ValeurFiche interprètent les schémas
et valeurs ; EtapierCreation et les fonctions de présentation, choix et
validation complètent le parcours. GestionPersonnageApi dépend actuellement
de l'URL de l'API du carnet et DesApi des identifiants d'aventure/personnage.
Les styles s'appuient notamment sur Tailwind et des variables de thème Material.

Le carnet possède déjà ReferenceFiche (identifiant de création, système,
URL du service), un relais serveur et une opération de rattachement. Il
conserve aussi des fiches locales historiques. La création guidée est
persistée dans gestion-personnage ; le support de modification des fiches
finalisées n'est pas encore exposé par son API.

## Décision

Gestion-personnage devient propriétaire des interfaces de création guidée,
reprise, finalisation et consultation de la fiche complète. Ces interfaces
sont distribuées sous forme de bibliothèque Angular réutilisable sans
dépendance vers carnet-aventure. Les règles et la validation métier restent
dans le domaine Java ; les formulaires suivent les guides, liens, schémas
contextualisés et versions publiés par l'API. Une application autonome
pourra aussi consommer ces mêmes composants, sans en dupliquer le code.

### Organisation technique retenue

Un workspace Angular dans gestion-personnage héberge `personnage-core`,
`personnage-ui` et `personnage-app`, ainsi que leurs tests. La surface publique
exporte les composants standalone de création guidée, de consultation et
leurs contrats ; les détails des systèmes de jeu restent internes.

Un port TypeScript injectable décrit les opérations de découverte, lecture,
actions de création et lecture de fiche. Il n'expose ni AventureStore,
ni modèle Personnage du carnet, ni identifiant d'aventure. Un adaptateur
HTTP configurable est fourni par gestion-personnage pour son API directe.
Carnet-aventure fournit un adaptateur vers son relais actuel pour préserver
la configuration de service, la résolution de l'URL d'une référence déjà
rattachée et les contrôles côté serveur. Les liens ne doivent jamais
permettre au client de choisir arbitrairement un serveur à contacter.
L'authentification, les intercepteurs, l'origine de l'API et les autorisations
sont configurés au niveau de l'application hôte et de son serveur.

Le tirage des caractéristiques dépend d'un port dédié, adaptable à
dice-app ou au mécanisme existant, sans référence au carnet dans la bibliothèque.
Les dépendances Angular sont des peerDependencies compatibles ; le paquet
embarque ses styles (SCSS/CSS isolés, variables CSS documentées) et ne
suppose pas la configuration Tailwind ou le thème Material de l'hôte.
### Socle technique validé le 26 décembre 2026

Reprendre les décisions de dice-app, adaptées au gestionnaire :

- T01 : Angular dernière stable compatible avec les consommateurs.
- T02 : pnpm.
- T03 : workspace Angular multi-projets.
- T04 : composants standalone.
- T05 : Angular CDK et HTML natif, sans imposer Material.
- T06 : séparation des responsabilités, ports et adaptateurs.
- T07 : Signals et RxJS.
- T08 : zoneless ; bibliothèques compatibles avec les hôtes Zone.js.
- T09 : aucune bibliothèque externe de gestion d'état.
- T10 : Signal Forms si stable, sinon Typed Reactive Forms.
- T11 : SCSS interne et variables CSS natives publiques.
- T12 : ESLint, Prettier, Stylelint, Dependency Cruiser, configurations IDE versionnées, corrections à l'enregistrement et contrôles CI.
- T13 : CSR pour l'application ; compatibilité SSR des bibliothèques lorsque pertinente.
- T14 : français et anglais ; les libellés métier publiés par le serveur nécessitent également une stratégie de traduction.

Le serveur Java reste l'autorité métier. Aucun mode Android ou hors ligne n'est imposé par cette reprise.

### Décisions complémentaires validées le 26 décembre 2026

- T15 : découpage en personnage-core (contrats, ports, services et état applicatif sans UI), personnage-ui (composants réutilisables dépendant de core) et personnage-app (application autonome consommant les bibliothèques).
- T16 : ports injectables et adaptateurs HTTP ; adaptateur direct fourni par gestion-personnage et adaptateur de relais fourni par le carnet.
- T17 : distribution des bibliothèques sous forme de paquets npm versionnés via GitHub Packages.
- T18 : réutilisation de dice-app via un port de tirage dédié.
- T19 : fonctionnement hors connexion non requis en V1.
- T20 : backend Java comme unique source de vérité pour les règles métier.

Les bibliothèques ne dépendent ni de l'application autonome ni du carnet.
Les noms npm qualifiés, les modalités d'authentification au registre et les versions exactes seront précisés à l'initialisation.

### Responsabilités

| Gestion-personnage | Application hôte (dont carnet-aventure) |
| --- | --- |
| Création, reprise, finalisation et fiche complète | Contexte de navigation, ouverture/fermeture du composant |
| Identité et données de fiche, état serveur, règles | Association à une aventure, scènes, rôle PJ/PNJ, pondération |
| Composants de formulaire et affichage, messages de validation | Adaptateur du port, configuration d'intégration et rattachement |
| Persistance des créations et fiches | Référence stable et données propres à l'aventure |

Le carnet peut avoir des personnages narratifs sans fiche et garder ses
informations spécifiques à l'aventure, sans stocker une seconde fiche
métier. Identifier les éventuels doublons (nom, inventaire, portrait,
historique) avant migration et distinguer les données contextuelles
des données de la fiche. Détacher une référence ne supprime pas la fiche.

### Séquence d'intégration

```mermaid
sequenceDiagram
    actor U as Utilisateur
    participant H as Application hôte
    participant UI as personnage-ui
    participant A as Adaptateur du port
    participant G as API gestion-personnage
    U->>H: Créer une fiche
    H->>UI: Ouvrir (système facultatif)
    UI->>A: Découvrir systèmes et guide
    A->>G: Suivre les liens publiés
    G-->>UI: Guide et actions via adaptateur
    UI->>A: Créer le brouillon
    A->>G: Action create
    G-->>UI: Identifiant, état, version via adaptateur
    UI-->>H: Création enregistrée (référence)
    H->>H: Rattacher la référence si souhaité
    loop Étapes du guide
      U->>UI: Renseigner les choix
      UI->>A: Action et version courantes
      A->>G: Valider et sauvegarder
      G-->>UI: Nouvel état via adaptateur
    end
    U->>UI: Finaliser
    UI->>A: Action finalize
    A->>G: Finaliser
    G-->>UI: Fiche et lien de lecture via adaptateur
    UI-->>H: Finalisation (même référence de création)
    U->>H: Consulter ultérieurement
    H->>UI: Référence existante
    UI->>A: Lire création puis lien de fiche
    A->>G: Lire fiche
    G-->>UI: Fiche complète via adaptateur
```

La référence du brouillon doit être disponible dès sa sauvegarde afin de
permettre la reprise, y compris si le rattachement échoue. Le composant
n'effectue aucun rattachement spécifique à un hôte. Un conflit HTTP 409
propose de relire l'état courant sans écraser silencieusement les saisies.
L'indisponibilité du service ne doit pas rendre le carnet inutilisable.
La consultation est distincte de l'édition après finalisation : celle-ci
nécessite de nouvelles capacités API et ne fait pas partie de cette
première extraction.

## Alternatives considérées

- Conserver les formulaires dans chaque application : duplication, risque
  de divergence, ajout de jeux plus coûteux.
- Rediriger vers un site autonome : sépare le code mais oblige à changer
  d'application ; peut compléter, pas remplacer, les composants intégrables.
- Micro-frontend chargé à l'exécution : déploiement indépendant possible,
  mais complexité prématurée pour des consommateurs Angular compatibles.
- Bibliothèque Angular : intégration native, tests et versionnage communs,
  au prix d'une mise à jour des consommateurs lors d'une nouvelle version.

## Conséquences

- Une seule implémentation des écrans de fiche, consommable par d'autres
  clients Angular que le carnet.
- Nécessité d'une API publique stable, de vérifier la compatibilité des
  dépendances et d'avoir des tests de bibliothèque indépendants de l'hôte.
- Les adaptateurs propres à l'hôte évitent de généraliser son contexte.
- Aucun retrait de données ni de code historique avant vérification de
  la couverture fonctionnelle et de la migration.

## Mise en œuvre

1. Inventorier les formulaires, helpers, styles, tests, dépendances et
   données historiques du carnet.
2. Initialiser le workspace Angular dans gestion-personnage. Définir les
   ports d'accès REST et de tirage et les contrats publics.
3. Extraire les composants existants et leurs tests (D&D et Anneau Unique).
   Vérifier création, reprise, validation, finalisation, erreurs et rendu
   complet dans un hôte minimal indépendant. Préserver les comportements.
4. Publier les bibliothèques npm versionnées via GitHub Packages.
5. Intégrer le paquet dans carnet-aventure avec son adaptateur de relais.
   Le carnet gère uniquement la référence et les données de son contexte.
6. Traiter les fiches locales anciennes : sauvegarde, inventaire, import
   si l'API le permet, correspondance d'identifiants, vérification des
   données puis retrait. Ne pas supprimer les champs avant preuve de
   migration ; prévoir une stratégie de retour arrière.
7. Supprimer les anciennes implémentations du carnet après tests de
   non-régression. Compléter ensuite les fonctionnalités de l'application autonome.

Aucune modification de code fonctionnel n'est livrée par cet ADR.

## Références

- [API REST](../api.md)
- [ADR-0012](0012-creation-et-fiche-personnage.md)
- [ADR-0023](0023-parcours-origines-publie-et-atomique.md)
- [ADR-0024](0024-parcours-anneau-unique-publie.md)
- [Composants actuels du carnet](https://github.com/thomas-schaller/carnet-aventure/tree/main/aventure-ui/src/app/personnages)
- [Relais et rattachement du carnet](https://github.com/thomas-schaller/carnet-aventure/blob/main/api-aventure/src/main/java/aventure/solo/personnage/GestionPersonnageService.java)
