# ADR-0027 — Systèmes de jeu et règles configurables

- Statut : Proposé — orientation A + C et publication explicite des versions de systèmes validées ; autres détails à valider avant implémentation.
- Date : 2026-12-29
- Ticket : [#21](https://github.com/thomas-schaller/gestion-personnage/issues/21)
- Intégration : [Carnet #44](https://github.com/thomas-schaller/carnet-aventure/issues/44)

## Contexte

Le besoin est d'ajouter un système de jeu depuis une interface, puis de configurer
ses caractéristiques, compétences et règles de création et de tests afin de jouer
une aventure. Le besoin n'est ni un moteur universel de JDR ni une application
supplémentaire. Une fiche reste liée à un seul système.

### État du code

- `Systeme` contient un identifiant et un nom ; `RegistreSystemes` est ouvert mais
  construit une liste immuable au démarrage. Les deux fournisseurs historiques
  exposent `DND_2024` et `THE_ONE_RING_2E`.
- `RegistreGuidesCreation`, les fabriques, codecs JDBC et `DecouverteCreation`
  exigent aujourd'hui des implémentations enregistrées par jeu. `ReponseGuide`
  conserve des champs historiques typés et des champs communs.
- `ServiceTestsPersonnages` charge les fiches et sélectionne les implémentations
  historiques. `TestPrepare` valide les groupes bruts et interprète sans effet
  de bord. Le protocole catalogue/prepare/resolve ne doit pas être dupliqué.
- Les composants Angular, notamment `personnage-core` et `personnage-ui`, suivent
  le contrat publié. Le port de tirage de création est encore spécialisé dans
  les caractéristiques D&D ; celui des tests accepte des groupes génériques.
- Le carnet sélectionne déjà un système distant mais utilise encore des types
  fermés et des correspondances d'identifiants (ticket Carnet #44).

## Décision proposée

### Frontières métier et architecture

Conserver le dépôt, le backend, la base et le déploiement existants. Séparer
logiquement les responsabilités systèmes/règles et créations/fiches au sein des
couches hexagonales existantes ; les packages dédiés suffisent initialement.
Aucun nouveau module Maven obligatoire. Les systèmes et règles ne dépendent
pas des classes de fiches spécifiques ; l'évaluation reçoit des valeurs typées
et le contexte de la création ou du test nécessaires. La création et la fiche
référencent la définition du système ; elles ne peuvent en changer.

```mermaid
flowchart TD
    UI[personnage-app : administration] --> APP[Cas d'utilisation systèmes et règles]
    UI2[personnage-ui : création et tests] --> P[Cas d'utilisation personnages]
    APP --> S[Définitions de systèmes et règles]
    P --> S
    P --> E[Évaluation métier typée]
    E --> S
    APP --> PORT[Ports de persistance]
    P --> PORT
    PORT --> JDBC[JDBC / H2 ou PostgreSQL]
    UI2 --> D[Port de tirage / Dice Roller]
```

Gestion-personnage définit les dés à tirer, exploite les valeurs et décide du
résultat métier. Dice Roller effectue les tirages génériques, sans règle de jeu.
Le carnet possède univers, aventures, narration, oracle et journal ; il n'exécute
pas les règles de personnage. Le générateur de mots reste indépendant.

### Contrat métier commun avec Carnet d'aventure — validé

En cohérence avec l'[ADR 0005 du Carnet d'aventure](https://github.com/thomas-schaller/carnet-aventure/blob/main/documentation/adr/0005-introduire-univers-narratifs.md) :

- L'univers est un agrégat narratif du Carnet, indépendant des systèmes de jeu. Aucun rattachement univers–système ni liste de compatibilité n'est nécessaire dans Gestion-personnage. Plusieurs aventures d'un même univers peuvent choisir des systèmes différents (par exemple D20 et D6/D12 dans la Terre du Milieu).
- Chaque aventure choisit indépendamment zéro ou un univers et exactement un système de jeu via son identifiant stable. Le Carnet contrôle la compatibilité d'une fiche rattachée avec cet identifiant, pas avec la révision active du système.
- L'identité narrative d'univers et le personnage local d'aventure sont distincts de la fiche de jeu. Les historiques, états et relations locales restent propres à l'aventure ; seul un enrichissement narratif explicite alimente le référentiel d'univers. Gestion-personnage n'a pas besoin de connaître les univers ni les aventures.
- Une création ou une fiche reste monosystème ; la conversion entre systèmes est hors périmètre. Les révisions publiées restent immuables conformément aux décisions de versionnement de cet ADR.
- Gestion-personnage demeure la source de vérité des systèmes, des règles, des fiches et de la résolution mécanique des tests. Aucune duplication de ces règles dans le Carnet, qui conserve son propre métier narratif et l'oracle Mythic. Dice Roller ne connaît que les tirages génériques.

Cette clarification ne modifie pas les décisions sur le versionnement ni le statut des autres propositions de cet ADR. Elle ne décide pas non plus de la réutilisation d'une même fiche par plusieurs aventures du même système.

### R01–R12 : représentation

| ID | Choix proposé |
| --- | --- |
| R01 | Règles déclaratives sous forme de données, pas de code utilisateur. |
| R02 | Hybride A + C : familles paramétrables, opérations élémentaires composées dans des structures typées et bornées. |
| R03 | JSON pour la sérialisation des paramètres, dans les adaptateurs seulement. |
| R04 | Objets métier Java fortement typés et immuables pour les définitions ; validation à la construction. |
| R05 | Évaluation métier interne déterministe à partir des entrées et dés bruts ; aucun interpréteur généraliste. |
| R06 | Pas de scripts, réflexion, accès système, réseau ou expressions arbitraires. |
| R07 | Formulaires graphiques guidés par les capacités et paramètres autorisés. |
| R08 | Une même règle peut être référencée par plusieurs systèmes si son contrat d'entrée est compatible. |
| R09 | Validation du domaine à l'enregistrement, à la publication, et avant l'exécution. |
| R10 | Création ; tests de caractéristiques et compétences. |
| R11 | Coexistence avec les implémentations Java historiques. |
| R12 | DSL textuel, workflow arbitraire, tables de décision génériques différés. |

A + C ne signifie pas une liste arbitraire de commandes : en V1, une règle
de génération comporte une source de valeur, une sélection éventuelle et une
agrégation ; une règle de test comporte le plan de dés, un ajustement éventuel,
un seuil et un comparateur. Les combinaisons valides sont exprimées par les types
métier. On n'implémente une nouvelle opération que si un cas concret l'exige.
Une famille paramétrable expose ses paramètres et schémas à l'interface ;
l'utilisateur ne saisit pas le JSON ni les noms de classes Java.

### Modèle métier minimal

Les noms et structures suivants sont conceptuels, pas un contrat Java final.

- **Définition de système** : identifiant stable compatible avec
  `[A-Z][A-Z0-9_]{0,31}`, libellé, description, état brouillon/publié/archivé ;
  révisions publiées immuables. Chaque révision contient les définitions de
  caractéristiques et compétences (identifiants stables, libellés, bornes,
  éventuelle caractéristique associée) et un instantané autonome des règles applicables. La configuration de travail référence les règles du catalogue.
- **Règle** : identifiant stable, libellé, catégorie (création, caractéristique,
  compétence), famille et paramètres typés, modifiables sans version métier individuelle.
  Une référence de travail désigne une règle du catalogue ; une catégorie de test peut être appliquée à plusieurs
  caractéristiques ou compétences. Compatibilité validée à la publication :
  les entrées sont disponibles, les références existent et le résultat a le
  type attendu.
- **Création / fiche configurable** : identifiant de création existant, système
  et révision immuables, choix et valeurs de caractéristiques/compétences indexés
  par identifiant, métadonnées et version de concurrence. Une seule famille
  générique de création, de fiche, de guide et de codec pour tous les systèmes
  configurables ; conserver les familles historiques distinctes. Pas de nouvelle
  fabrique, classe de fiche, route REST ou composant obligatoire par nouveau jeu.

### Cas concrets et exemples de représentation

Les fragments JSON suivants illustrent la sémantique proposée, non des payloads
REST déjà disponibles. Les types des sources de valeur, opérations et
comparateurs sont contrôlés, pas des expressions libres.

1. Création : quatre D6, conserver les trois plus grands, sommer.
   Les groupes de dés sont préparés avant le tirage ; la sélection fonctionne
   sur les valeurs brutes. Avec [2, 6, 4, 5], le résultat est 15.

```json
{
  "schemaVersion": 1,
  "category": "CREATION",
  "type": "GENERATE_VALUE",
  "dice": { "quantity": 4, "faces": 6 },
  "selection": { "type": "HIGHEST", "quantity": 3 },
  "aggregation": "SUM"
}
```

2. Test au D100 : réussite si le résultat est inférieur ou égal à la valeur de
   compétence ; par exemple compétence 55, jet 55 = réussite, 56 = échec.

```json
{
  "schemaVersion": 1,
  "category": "SKILL_TEST",
  "type": "COMPARE_ROLL",
  "dice": { "quantity": 1, "faces": 100 },
  "aggregation": "SUM",
  "threshold": { "type": "SKILL_VALUE" },
  "comparison": "LE"
}
```

3. Test au D20 : résultat + modificateur >= difficulté. Par exemple 12 + 3
   face à 15 = réussite. Le modificateur peut être une valeur obtenue de la
   fiche selon une définition typée ; il n'est pas calculé par le client.
   Dans le système de démonstration, utiliser directement la caractéristique
   comme ajustement ; ne pas prétendre reproduire la formule D&D.

```json
{
  "schemaVersion": 1,
  "category": "ATTRIBUTE_TEST",
  "type": "COMPARE_ROLL",
  "dice": { "quantity": 1, "faces": 20 },
  "aggregation": "SUM",
  "adjustment": { "type": "ATTRIBUTE_VALUE" },
  "threshold": { "type": "TEST_OPTION", "id": "difficulty", "default": 15 },
  "comparison": "GE"
}
```

Ajustement absent = zéro ; sélection absente = tous les résultats ; la somme
n'est effectuée qu'une fois. Les règles de valeur fixe (par exemple initialiser
une compétence à 40) complètent le parcours de démonstration. La répartition
d'un budget de points, le calcul d'un modificateur dérivé, le comptage de succès
et les sélections supplémentaires sont des candidats ultérieurs, pas des
obligations de V1.

**Recette minimale :** créer dans l'IHM un système fictif `DEMO` avec une
caractéristique Force (3–18) initialisée par la règle 4D6/3 meilleurs, et une
compétence Exploration (0–100) initialisée à 40. Associer le test au D20 à Force,
le test au D100 à Exploration, finaliser une fiche, la relire puis effectuer
les deux tests, y compris via le carnet. Le système est volontairement fictif
et ne représente pas D&D.

### Validation et bornes

Le constructeur métier valide la famille, les champs autorisés, les types, les
bornes, les références et la compatibilité des entrées/sorties. Le système ne
peut être publié que si son guide et les règles de création/tests nécessaires
sont exploitables. Vérifier notamment :

- faces parmi 4, 6, 8, 10, 12, 20, 100 ; quantité positive ; sélection comprise
  entre 1 et quantité ; limiter quantité et nombre total des dés selon le
  contrat Dice Roller ; fixer les plafonds explicites avant implémentation ;
- identifiants uniques, bornes cohérentes, arithmétique numérique sans
  débordement ; rejet de champs ou opérations inconnus et de sources de valeur
  incompatibles ; options de test contrôlées côté serveur ;
- validation du nombre, ordre, taille et valeur des groupes bruts, comme
  `TestPrepare`. Aucune mutation pendant la résolution d'un test ; une création
  valide et enregistre ses résultats via ses propres cas d'usage versionnés.

Pas de boucle, récursion, graphe arbitraire, répétition conditionnelle de tirages
ou code utilisateur. Les limites de taille des définitions et des requêtes sont
à fixer avec les tests ; aucune exécution illimitée.

### Persistance et versionnement

Proposition : conserver JDBC, migrations Flyway, H2 et PostgreSQL (ADR 0007).
Stocker les métadonnées communes et les références dans des colonnes SQL
(identifiants, révisions, état, version de concurrence), les définitions typées
dans des colonnes texte JSON avec version de schéma explicite. Les adaptateurs
sérialisent des discriminants métier stables, jamais des classes Java. Définir
les tables exactes et les contraintes de références au cours des tickets
#22/#23 ; garantir les écritures atomiques et la concurrence optimiste.

Distinguer trois versions :
- version de schéma JSON : format de sérialisation et migrations ;
- version métier publiée : instantané immuable du système uniquement ;
- version de concurrence de la fiche/brouillon (et de l'édition administrative) :
  refus des écritures périmées, comme aujourd'hui.

Le catalogue de règles est modifiable sans versionnement métier individuel.
Chaque système possède une configuration de travail modifiable, distincte de
sa dernière version publiée. Créer ou modifier une règle, changer une association
ou sauvegarder le brouillon ne crée aucune version métier. Seule une publication
explicite, validée et atomique incrémente la version du système de 1 (première
publication : version 1). Elle copie les définitions et paramètres des règles
associées dans un instantané autonome et immuable. La publication doit lire un
ensemble cohérent de règles et contrôler la concurrence ; un échec ne crée aucune
version. Les modifications du catalogue sont visibles dans les configurations de
travail qui les référencent, jamais dans les instantanés publiés.

Les nouvelles créations utilisent la version active ; les créations existantes
(même en brouillon) et fiches conservent la leur. Pas de migration automatique
ni conversion entre systèmes. Un changement de libellé ne change pas l'identifiant.
Une règle peut être supprimée du catalogue si aucune configuration de travail
ne la référence ; les instantanés publiés restent autonomes. Archiver un système
le retire de la sélection pour les nouvelles aventures/créations sans casser les
fiches existantes. Aucun effacement physique des systèmes ou versions publiés en V1.
Pour le carnet, une
aventure existante conserve le même identifiant stable, pas une copie de la
définition ; le rattachement exige ce même identifiant, pas la révision active.

Le catalogue de tests publié pour une fiche dépend de sa révision immuable.
Le protocole actuel vérifie la version de fiche à prepare ET resolve ; une
nouvelle publication ne peut donc pas réinterpréter un plan préparé. Si la
fiche a changé, conflit 409 et préparation explicite ; pas de relance implicite.
Les événements historiques du journal ne sont jamais recalculés.

Cette approche permet de garder un contrat de test existant sans jeton de
préparation supplémentaire pour les règles configurables. Les fiches historiques
continuent leurs garanties existantes ; une migration future doit définir
explicitement la correspondance des anciennes données et des révisions.

### Contrats REST et Angular

Conserver la découverte `GET /api/v1`, `links.systems`,
`GET /rule-systems` et `GET /rule-systems/{system}` : valeurs `system` et
`name` inchangées, identifiant opaque et ouvert, pas de nouveaux types spécifiques
au jeu. La sélection distance retourne les systèmes utilisables ; la lecture
par identifiant des systèmes archivés doit rester possible ; ajouter les
métadonnées d'état/révision de manière compatible, ou une vue administrative
distincte. Le carnet adapte ses types et migrations locales dans #44 ; aucune
conversion de fiche. L'identifiant stable est fourni par gestion-personnage.

Prévoir des ressources d'administration dédiées pour les systèmes et règles
(URI définitives et schémas dans #22/#23). La lecture d'administration inclut
brouillons et archives, schémas de paramètres, références et erreurs de
validation ; la modification utilise les versions de concurrence. Les guides
des systèmes publiés fournissent les actions disponibles et des schémas
génériques pour la création, et le lien de lecture de la fiche finalisée ;
ne plus exiger un fournisseur de routes, guide et codec par **instance**
configurée. Conserver les liens et champs historiques pour les clients
existants. Prévoir un codec générique résolu par famille et identifiant, sans
enregistrement de bean à chaque création de système.

Les tests continuent sous `/api/v1/character-creations/{id}/tests` :
catalogue, prepare (version, identifiant opaque de test, options) et resolve
(même demande, groupes bruts). Le formulaire existant exploite les options
publiées. Exemples de séquence :

```mermaid
sequenceDiagram
    participant H as Hôte (Carnet ou gestion-personnage)
    participant G as Gestion-personnage
    participant D as Dice Roller
    H->>G: Consulter tests de la fiche
    H->>G: Prepare (version, test et options)
    G-->>H: Groupes ordonnés
    H->>D: Tirer les groupes
    D-->>H: Valeurs brutes
    H->>G: Resolve (demande et valeurs brutes)
    G-->>H: Résultat interprété
    Note over H: Le carnet journalise une seule fois
```

Pour la création configurable, publier les groupes requis par l'étape de
création et exploiter un port de tirage générique ; prévoir une évolution
compatible du port dédié D&D. Le serveur contrôle les valeurs et la version
du brouillon avant d'enregistrer un choix/une valeur. Pas de règle métier
dans Angular, pas de tirage dans le moteur d'évaluation. Les modalités
d'autorité du tirage et de relance autorisée doivent être précisées en #26 ;
ne pas transformer le protocole actuel de test en système anti-triche.

Dans `personnage-app`, deux vues : Systèmes (liste, détails,
caractéristiques, compétences, association des règles, publication) et
Catalogue de règles (liste, filtre, paramètres, référence des systèmes,
suppression protégée). Utiliser `personnage-core` pour les contrats et ports,
`personnage-ui` pour les composants réutilisables utiles ; aucun nouveau
frontend ni framework. Les écrans d'administration n'ont pas besoin d'être
embarqués dans le carnet. Respecter ADR 0025, accès administratifs contrôlés
selon le contexte de déploiement ; ne pas étendre le relais du carnet à des
opérations d'administration arbitraires.

### Coexistence et migration

Garder les chemins, données, identifiants et implémentations D&D 2024 et Anneau
Unique v2, y compris sauvegardes D&D. Ne migrer une règle historique que si
elle est correctement représentable et si les tests démontrent l'équivalence.
Aucune obligation de rendre tout D&D ou Anneau Unique configurable en V1.
Le catalogue présente les capacités historiques en lecture seule quand
elles ne sont pas représentables par la nouvelle famille.
Faire coexister le registre statique avec les définitions persistées, sans
collision d'identifiant. Les guides, actions et codecs historiques continuent
à fonctionner ; sélectionner une implémentation générique pour les systèmes
configurables, sans dupliquer l'API ni les composants métier. Les migrations
ne modifient pas les JSON historiques sans plan de compatibilité et tests.

## Alternatives considérées

| Alternative | Appréciation |
| --- | --- |
| A — Types prédéfinis uniquement | Simple, mais nouveaux types requis même pour des combinaisons évidentes. |
| B — DSL textuel | Souple ; parseur, typage, sécurité et ergonomie coûteux, besoin non démontré. |
| C — Composition libre d'opérations | Souple graphiquement ; orchestration, cycles, variables et branches non nécessaires en V1. |
| D — Tables de décision | Adaptées à certaines correspondances, insuffisantes seules pour les dés ; à introduire si besoin. |
| A + C bornée (retenue) | Combinaisons réutilisables et fonctions typées ; limite délibérément les mécaniques supportées. |
| Nouveau dépôt/service ou moteur externe | Déploiement supplémentaire, contrats réseau et abstraction prématurés ; rejeté. |

## Conséquences

- L'ajout d'un système dans les capacités disponibles ne demande pas de code
  ni de redéploiement. Une mécanique non représentable peut encore exiger un
  développement : limite voulue par YAGNI.
- Instantanés immuables des systèmes : meilleure reproductibilité, au prix
  d'une duplication limitée des paramètres des règles ; aucun historique individuel
  des règles du catalogue. La mise à niveau volontaire des fiches
  vers une révision ultérieure est hors périmètre.
- Catalogue ouvert, compatibilité avec les clients antérieurs ; industrialiser
  les tests d'intégration et l'évolution des schémas.
- Hors périmètre : moteur universel, combat, voyages, météo, factions,
  progression/inventaire génériques, conversion multisystème, éditeur libre
  de workflows, nouveaux types de dés, partage d'identité mécanique entre jeux.

## Mise en œuvre

Aucune implémentation livrée par cet ADR. Après validation :

1. #22/#23 : premier modèle ciblé, ports, API et persistance ; TDD par un test
   de règle au D100 (seuil inclus), puis validation/invariants et versions.
   Adaptation progressive des registres, découverte et codecs ; publier
   les contrats sans rendre sélectionnable un système incomplet.
2. #24/#25 : formulaires d'administration, création et publication du système,
   protection des références et tests Angular.
3. #26 : génération 4D6, sélection et somme, initialisation fixe, parcours
   générique avec brouillon/finalisation ; tests déterministes (dés contrôlés),
   persistance et non-régression.
4. #27 : test D20 avec ajustement, test D100, intégration au protocole existant ;
   refus des entrées invalides, conflits versions, conservation des sauvegardes.
5. [Carnet #44](https://github.com/thomas-schaller/carnet-aventure/issues/44) :
   adapter les identifiants et coordonner le contrat de catalogue avec #22 ; recette
   complète après #26/#27. Aucun calcul mécanique dans le carnet.
6. #28 : démonstration via les IHM, tests H2/PostgreSQL et E2E, migration
   éventuelle seulement après preuve d'équivalence ; publication des limites.

Le versionnement métier des systèmes par publication explicite et instantanés,
sans versionnement individuel des règles, est validé. Les autres détails,
l'exemple DEMO et le contrat de catalogue restent à confirmer lors de la revue.
Les tests doivent vérifier que dix modifications successives ne créent aucune
version, qu'une publication atomique en crée une seule et que les fiches et
instantanés antérieurs restent inchangés après modification ou suppression d'une règle. Les noms de types/routes, plafonds
et détails de mapping seront affinés par les tickets d'implémentation, sans
élargir le périmètre.

## Références

- [ADR-0005](0005-modules-maven-hexagonaux.md), [ADR-0007](0007-persistance-jdbc-et-concurrence.md).
- Complète les ADR [0008](0008-fiches-polymorphes-et-fabriques.md),
  [0009](0009-systemes-par-implementations.md), [0010](0010-packages-par-systeme.md),
  [0011](0011-fournisseurs-systemes-singletons.md), [0012](0012-creation-et-fiche-personnage.md)
  et [0013](0013-parcours-propres-aux-systemes.md) : les dispositions historiques
  demeurent pour les deux familles existantes ; l'exigence d'une implémentation
  par jeu ne s'applique plus à la famille configurable après livraison.
- [ADR-0023](0023-parcours-origines-publie-et-atomique.md),
  [ADR-0024](0024-parcours-anneau-unique-publie.md),
  [ADR-0025](0025-composants-angular-reutilisables.md),
  [ADR-0026](0026-resolution-centralisee-des-tests.md) : contrats à préserver.
- [API existante](../api.md).
- [Carnet ADR 0004](https://github.com/thomas-schaller/carnet-aventure/blob/main/documentation/adr/0004-deleguer-resolution-tests-personnage.md).
- [Carnet ADR 0005](https://github.com/thomas-schaller/carnet-aventure/blob/main/documentation/adr/0005-introduire-univers-narratifs.md) : univers indépendants des systèmes.
