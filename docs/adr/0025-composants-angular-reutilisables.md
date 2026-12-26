# ADR-0025 — Composants Angular réutilisables de gestion des personnages

- Statut : Proposé (principe de l'extraction et de la réutilisation validé le 26 décembre 2026 ; modalités techniques ci-dessous à valider)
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

### Organisation technique proposée

Un workspace Angular dans gestion-personnage héberge initialement une
bibliothèque `personnage-ui` (nom proposé), ses tests et, ultérieurement,
une application autonome de gestion/démonstration. La surface publique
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
On conserve initialement les outils et versions compatibles avec le carnet ;
les choix définitifs de gestion de paquets, nom de paquet et publication
seront validés avant implémentation.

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
4. Distribuer un paquet versionné ; définir le mode de distribution
   (artefact de release, registre ou paquet local, à valider).
5. Intégrer le paquet dans carnet-aventure avec son adaptateur de relais.
   Le carnet gère uniquement la référence et les données de son contexte.
6. Traiter les fiches locales anciennes : sauvegarde, inventaire, import
   si l'API le permet, correspondance d'identifiants, vérification des
   données puis retrait. Ne pas supprimer les champs avant preuve de
   migration ; prévoir une stratégie de retour arrière.
7. Supprimer les anciennes implémentations du carnet après tests de
   non-régression. Développer ensuite l'application autonome si souhaité.

Aucune modification de code fonctionnel n'est livrée par cet ADR.

## Références

- [API REST](../api.md)
- [ADR-0012](0012-creation-et-fiche-personnage.md)
- [ADR-0023](0023-parcours-origines-publie-et-atomique.md)
- [ADR-0024](0024-parcours-anneau-unique-publie.md)
- [Composants actuels du carnet](https://github.com/thomas-schaller/carnet-aventure/tree/main/aventure-ui/src/app/personnages)
- [Relais et rattachement du carnet](https://github.com/thomas-schaller/carnet-aventure/blob/main/api-aventure/src/main/java/aventure/solo/personnage/GestionPersonnageService.java)
