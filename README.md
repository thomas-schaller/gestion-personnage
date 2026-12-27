# Gestion de personnages

Projet Java 21 / Maven / Spring Boot destiné à la création guidée et à la modification
de personnages pour l'Anneau Unique v2 et D&D 2024 (SRD 5.2).

Cette première version expose une API de création guidée, de sauvegarde et de
modification des créations en cours, avec calculs automatiques du noyau de caractéristiques.

- D&D 2024 : niveau 1, catalogue des douze classes et neuf espèces du SRD, seize historiques du SRD et du Manuel du Joueur 2024, tableau
  standard, achat de points ou tirage aux dés et bonus d'historique ; dons, capacités et sorts initiaux, calcul de la fiche et finalisation persistante.
  Les dés de caractéristiques peuvent être produits par le carnet d’aventure : l’action
  `set-attributes` reçoit `dnd.tirages` avec les six scores, valide les trois meilleurs
  dés de chaque jet et sauvegarde l’ensemble sans lancer de dés dans le gestionnaire.
- Anneau Unique v2, livre de base : six cultures, avantages culturels, choix de
  vocation, expérience initiale, équipement, vertus et récompenses communes ;
  catalogue d’équipement contrôlé côté serveur, montures, langues optionnelles ;
  finalisation et sauvegarde d’une fiche indépendante.

Le statut `CORE_VALIDATED` valide le noyau uniquement. Pour chacun des deux jeux,
une finalisation distincte contrôle les derniers choix, produit une fiche indépendante
et clôture le parcours avec le statut `FINALIZED`. Le [contrat REST avec exemples](docs/api.md) et les
[références des règles](docs/rules.md) détaillent le périmètre et ses limites.

Les classes, espèces et historiques D&D sont des objets de définition immuables,
identifiés par une chaîne stable, et non des enums. Le
[`CatalogueCreationDD52`](personnage-domain/src/main/java/fr/gestionpersonnage/domain/dnd52/creation/CatalogueCreationDD52.java)
reçoit leurs listes : des extensions peuvent ajouter des définitions sans changer
les types métier. Le catalogue injecté est partagé par le guide, le contrôleur et
le codec JDBC. Les constantes existantes (`FIGHTER`, `DWARF`, `SOLDAT`, etc.)
désignent les définitions initiales et ne limitent pas les entrées possibles.

Les définitions D&D portent maintenant des configurations de création dédiées :
`ConfigurationClasseDD52` (formations, sauvegardes, maîtrises, aptitudes et lots de
départ), `ConfigurationHistoriqueDD52` (don, maîtrises et lots) et
`ConfigurationEspeceDD52` (type, tailles, vitesse, vision, traits et héritages). Les douze
classes, quatre historiques et neuf espèces sont renseignés depuis le SRD.
Les neuf espèces sont le Drakéide, le Nain, l'Elfe, le Gnome, le Goliath, le
Halfelin, l'Humain, l'Orc et le Tieffelin. Les douze historiques supplémentaires
sont définis dans `ConfigurationsManuelJoueur`. `ConfigurationsSRDDD52.historique`
retrouve ces historiques en complément de ses quatre entrées. `CatalogueCreationDD52.manuelJoueur()`
réunit les seize historiques et constitue le catalogue injecté par défaut ;
`CatalogueCreationDD52.srd()` conserve les quatre du SRD. Le choix de lignée ou d'ascendance, sa caractéristique de
magie et ses effets sont conservés dans les données de création puis sur la fiche.
Les constructeurs simplifiés restent disponibles pour les extensions minimales ; ils
ne leur inventent pas de configuration complète.

La création mutable conserve un `DonneesCreationDD52` accessible par `donnees()`.
Cet instantané contient les définitions acquises, les scores initiaux, les valeurs
calculées et les choix de compétences, langues et équipement d'historique. Il est
sauvegardé dans `details.donnees` et exposé dans `dnd.donnees`. Un changement d'espèce
conserve la répartition des caractéristiques ; un changement d'historique
incompatible efface les bonus, en conservant les scores initiaux.
La préparation se sauvegarde progressivement par `PATCH .../dnd/preparation` :
les champs déjà saisis sont conservés et les choix dépendants sont réinitialisés
séparément. Les sorts du catalogue ont des noms et identifiants français ;
les anciennes sauvegardes sont converties à la lecture.

La finalisation D&D conserve les décisions dans `donnees.preparation` et produit
une `FichePersonnageDD52` mutable. Elle calcule compétences et expertise,
sauvegardes, Perception passive, initiative, CA, PV, langues et magie par source.
Les effets conditionnels sont décrits avec leurs conditions et durées ; les
réserves et plusieurs actions (Rage, Second souffle, Imposition des mains,
Inspiration bardique, magie, repos, attaque sournoise) sont utilisables dans le
domaine. Les jets, cibles et durées sont fournis ou gérés par l'appelant.
L'achat d'équipement avec l'or de départ est pris en charge, avec panier sauvegardé,
contrôle du budget et solde exact en cuivre. La résolution détaillée des sorts reste partielle.
L'API sauvegarde la fiche initiale ; elle n'expose pas encore les actions de jeu.
Voir [la finalisation D&D](docs/api.md#dd--finalisation-de-niveau-1) et
[la décision ADR-0021](docs/adr/0021-finalisation-et-effets-dnd.md).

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
Le catalogue des parcours est disponible sur `http://localhost:8080/api/v1/rule-systems`.

Pour lancer avec le plugin Maven depuis la racine, installer d'abord les modules
dans le dépôt Maven local, puis cibler uniquement le module exécutable :

```bash
mvn clean install
mvn -pl personnage-bootstrap spring-boot:run
```

Le plugin conserve la racine du projet comme répertoire de travail : la base H2
reste dans `data/`, comme avec la commande `java -jar` lancée depuis la racine.

## Application complète dans Docker

Prérequis : Docker Compose avec BuildKit, un jeton GitHub Packages autorisé à lire
les bibliothèques dice (`read:packages`) et le dépôt
[dice-roller](https://github.com/thomas-schaller/dice-roller) à côté du projet
(ou indiquer son emplacement avec `DICE_ROLLER_CONTEXT` dans `.env`).

```bash
test -f .env || cp .env.example .env
# Renseigner DB_PASSWORD dans .env avant le lancement.
# Configurer NODE_AUTH_TOKEN dans l’environnement, sans le versionner.
docker compose up --build -d
docker compose ps
```

Ouvrir **http://localhost:8088** (port `WEB_PORT`, modifiable dans `.env`).
Nginx sert personnage-app et relaie `/api/v1/rolls` vers dice-roller, les autres
routes `/api/**` vers le backend personnage. Le frontend ne nécessite pas Node
ou pnpm sur l'hôte. Le jeton est utilisé uniquement pour l'installation pnpm
dans le build Docker via un secret BuildKit, jamais dans l’image finale.

Le profil `docker` active PostgreSQL. L'API reste accessible directement sur
http://localhost:8080/api/v1 (port `APP_PORT`), et sa santé sur
http://localhost:8080/actuator/health. La racine de l'API n'est pas une page web.
PostgreSQL et dice-roller ne publient aucun port sur l'hôte. Les données restent
dans le volume `postgres-data`. Pour démarrer seulement l’API et sa base :

```bash
docker compose up --build -d app
```

Si carnet-aventure utilise déjà le port 8088, définir par exemple `WEB_PORT=8089`.
Pour contrôler le routage complet :

```bash
python3 scripts/smoke_docker.py http://localhost:8088
docker compose logs -f web app dice-roller
docker compose down
```

Cette dernière commande conserve les données. `docker compose down -v` supprime
également le volume et toutes ses données.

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

Le profil `prod` utilise PostgreSQL, sans repli automatique sur H2. Le fichier `.env`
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
est documenté dans la décision ADR-0005. Le domaine n'a aucune dépendance technique ;
l'application dépend du domaine ; REST et persistance dépendent de l'application ;
bootstrap assemble les composants. Les dépendances Spring sont déclarées uniquement
dans les modules techniques.

Les modèles et calculs résident dans `personnage-domain`, les cas d'usage et ports
dans `personnage-application`, les DTO et contrôleurs dans `personnage-rest`, et
l'adaptateur JDBC ainsi que les migrations Flyway dans `personnage-persistence`.
Le point d'entrée, l'assemblage Spring, les profils et les tests d'intégration
résident dans `personnage-bootstrap`.

Les noms des types Java du projet (classes, interfaces, records et enums) sont en
français, sans accents dans les identifiants : `CreationPersonnage`, `ServiceCreationsPersonnages`,
`DepotCreationsPersonnages`, `ControleurCreationsPersonnages`, `DonjonsEtDragons` et `ReglesCreation`.
Chaque fichier Java déclare un seul type de premier niveau (classe, record,
interface ou enum), portant le nom du fichier. Les types imbriqués ne sont pas
utilisés, y compris dans les tests. Les types propres à un jeu restent dans son
package dédié.
Dans `anneauunique2` et ses sous-packages, le nom du jeu n'est pas répété dans les
noms de types : `Culture`, `Attributs`, `CultureCreation`, etc.
L’implémentation `FichePersonnageAnneauUnique2` conserve son suffixe pour la distinguer
directement de l’interface commune `FichePersonnage`.
Quand un type porte le même nom qu'un contrat commun, le code utilise le nom
qualifié du contrat ou de l'implémentation pour lever l'ambiguïté.
Les propriétés JSON et valeurs des enums sont documentées dans le contrat REST.
Le format JSON des choix enregistrés est conservé par la séparation des créations
et des fiches finales.

Les trois types qui représentent une fiche sont :

- [`FichePersonnage`](personnage-domain/src/main/java/fr/gestionpersonnage/domain/FichePersonnage.java) :
  contrat commun avec `nom()`, `systeme()` et les méthodes d'âge et de renommage.
- [`FichePersonnageDD52`](personnage-domain/src/main/java/fr/gestionpersonnage/domain/dnd52/FichePersonnageDD52.java) :
  classe mutable des données D&D (classe, origines, caractéristiques finales,
  maîtrises, aptitudes, équipement, sauvegardes, compétences et valeurs de combat).
- [`FichePersonnageAnneauUnique2`](personnage-domain/src/main/java/fr/gestionpersonnage/domain/anneauunique2/FichePersonnageAnneauUnique2.java) :
  classe mutable des données Anneau Unique (culture, attributs, compétences,
  particularités, vocation, expérience, équipement, récompenses et vertus).

Ces deux classes implémentent `FichePersonnage`. Leurs données évoluent via des setters validés (`setNom`, `setPointsVie`,
`setEndurance`, `setAttributs`, etc.). Une modification invalide conserve l'état
précédent. Les collections sont copiées et protégées en lecture ; elles sont
remplaçables via leurs setters. Un inventaire vide et des ressources courantes à
zéro sont des états possibles en cours de jeu. Les modificateurs D&D et les SR de
l'Anneau Unique utilisent les attributs courants. Les objets de valeur comme `Attributs` restent des
records et peuvent être remplacés sur la fiche. Voir la décision [ADR-0015](docs/adr/0015-fiches-mutables.md).

Les fiches ne portent ni brouillon ni étapes. Les données finales sont fournies explicitement : le constructeur ne les
déduit pas des aperçus du noyau de création. Les éléments dont les catalogues ne
sont pas encore modélisés restent désignés par leurs noms. Les compétences et
l'équipement de combat de l'Anneau Unique disposent maintenant de types dédiés ;
la validation exhaustive des catalogues et effets de règles reste à développer.

Les parcours `CreationPersonnage` des deux jeux sont également des classes mutables.
`appliquerChoix(choix, instant)` enrichit l'instance chargée pour la requête ; les
décisions (`ChoixCulture`, `ChoixProfilAttributs`, `ChoixClasse`, etc.) sont des
records distincts des données cumulées `Choix` et `ChoixDD52`. Les méthodes
`choisir…` existantes restent utilisables et retournent cette même instance.
Chaque décision valide incrémente la version ; un choix refusé conserve l'état.
Les singletons implémentent `FabriqueFamilleSysteme` et démarrent un nouveau
parcours à chaque appel de `commencerCreation()`. Les parcours ne sont pas partagés
entre les requêtes : l'API charge, modifie et sauvegarde avec contrôle de version.
La finalisation est disponible pour les deux jeux ; elle refuse les créations
incomplètes. Les parcours de progression restent à implémenter.

`Attributs` porte Corps, Cœur et Esprit. `SeuilsReussite.depuis(attributs)` calcule
leurs SR ; la fiche les expose avec `getSeuilsReussite()`, sans champ dupliqué.
La culture et ses règles de création sont deux classes distinctes :

- [`Culture`](personnage-domain/src/main/java/fr/gestionpersonnage/domain/anneauunique2/Culture.java)
  ne contient que son nom et appartient aux données de la fiche.
- [`CultureCreation`](personnage-domain/src/main/java/fr/gestionpersonnage/domain/anneauunique2/creation/CultureCreation.java)
  associe une culture à ses bases d'Endurance, d'Espoir, de Parade et à ses profils
  d'attributs. Ses `ReglesCulturelles` décrivent l'avantage culturel, le niveau de
  vie, les langues, les rangs communs initiaux et les compétences et particularités
  proposées. Son identifiant stable sert au catalogue et aux sauvegardes.

Le catalogue accepte une liste de configurations : une culture supplémentaire se
déclare par un nouvel objet, sans enum à modifier. Le catalogue du livre de base
contient les six cultures héroïques et conserve les identifiants `BARDINGS` et
`HOBBITS` existants (voir [les identifiants de l'API](docs/api.md#anneau-unique-v2--livre-de-base)).
Les guides, le contrôleur et le codec JDBC utilisent le
même catalogue injecté par bootstrap.

La création expose `donnees()` : les informations culturelles sont acquises au
choix de la culture, puis les attributs réels, leurs caractéristiques dérivées,
les compétences choisies, les particularités et l'âge s'y ajoutent. La Vaillance
et la Sagesse initiales y sont conservées. Les SR sont déduits des attributs.
Changer de vocation ou de profil conserve les autres données culturelles.
Changer de culture réinitialise les données dépendantes de la culture, les
attributs et la vocation, en conservant le nom et l'âge. Le bonus d’attribut des Rôdeurs est choisi explicitement et ne se cumule pas
lors d’une correction. Les autres avantages sont exposés ou appliqués par la fiche.

Les données cumulées sont enregistrées avec la création : une sauvegarde récente
ne recalcule plus ses valeurs à partir du catalogue au rechargement. Les anciennes
sauvegardes ne contenant que culture, vocation et profil sont encore lisibles ;
leurs données initiales sont reconstruites à partir du catalogue disponible.

`CultureCreation.calculerCaracteristiques(attributs)` calcule les valeurs
initiales dans un `CaracteristiquesDerivees`. La fiche reçoit et conserve
ces valeurs explicitement ; elle ne dépend pas du package de création. Elle les
expose par `enduranceMax()`, `espoirMax()` et `paradeDeBase()`, et permet leur mise à
jour avec `setCaracteristiquesDerivees`. Changer les attributs recalcule les SR, sans
appliquer implicitement une configuration de création à la fiche. Sur la fiche,
`getEndurance()` et `getEspoir()` donnent les valeurs courantes. `getParade()` ajoute
au score de base le bonus du bouclier porté et les autres modificateurs saisis.
La finalisation applique une vertu commune et une récompense commune. Le bonus
de protection de Close-fitting s’exprime sur le résultat du jet, et non en dés.
Voir la décision [ADR-0016](docs/adr/0016-culture-et-culture-creation.md).

La fiche Anneau Unique conserve aussi les données nécessaires au suivi en jeu :

- Les 18 compétences communes et les quatre compétences de combat, avec leurs
  `RangCompetence` de 0 à 6. Les rangs non fournis sont initialisés à zéro ; les
  compétences favorites sont suivies séparément et excluent les compétences de combat.
- La fatigue, l'Ombre temporaire, les cicatrices et défauts d'Ombre, la voie d'Ombre
  de la vocation et la blessure avec sa durée. Les états épuisé, mélancolique et
  inconscient sont calculés depuis l'état courant.
- Les points de Compétence et d'Aventure, distincts du budget d'expérience initiale,
  avec des opérations de dépense qui refusent un dépassement du solde.
- Le niveau de vie, le trésor, les langues et l'histoire.
- `EquipementCombat` : liste des `Arme`, `Armure`, `Casque` et `Bouclier`. La protection
  est exprimée en nombre de dés de maîtrise ; la charge des pièces portées est additionnée.
- Une référence à `Compagnie`, contenant le garant, le refuge et la réserve partagée
  de Communauté ; une référence au personnage choisi comme compagnon de Communauté.

`getCharge()` additionne les pièces de combat portées et la charge supplémentaire
saisie avec `setCharge`. Cette saisie ne doit pas compter une seconde fois les mêmes
pièces. `getChargeTotale()` ajoute la fatigue ; l'épuisement utilise ce total.
L'Ombre temporaire et les cicatrices sont additionnées pour déterminer la mélancolie.
Les ressources courantes sont bornées par leurs maxima, et une mise à jour commune
des maxima et ressources est possible avec `modifierCaracteristiquesEtRessources`.
Voir la décision [ADR-0017](docs/adr/0017-suivi-fiche-anneau-unique.md).

Les types liés à la création sont regroupés dans des sous-packages `creation` :

```text
domain/
├── FichePersonnage.java
├── creation/                 # contrat, étapes, statut et métadonnées de création
├── dnd52/
│   ├── FichePersonnageDD52.java
│   └── creation/             # parcours, choix, fabrique et calculs de création D&D
└── anneauunique2/
    ├── FichePersonnageAnneauUnique2.java
    └── creation/             # parcours, choix, fabrique et calculs de création Anneau Unique
```

Les données utilisées par les fiches (cultures, attributs, classes, espèces, etc.)
restent dans les packages métier. Les services, guides, DTO, codecs, dépôts et tests
propres à la création suivent le même découpage dans leurs couches respectives.
`bootstrap.creation.ConfigurationCreationsPersonnages` assemble les composants de
création ; `ConfigurationPersonnages` assemble les systèmes partagés.
Voir la décision [ADR-0014](docs/adr/0014-packages-dedies-creation.md).

`domain.creation.CreationPersonnage` est une interface implémentée par `CreationPersonnageDD52`
et `domain.anneauunique2.creation.CreationPersonnageAnneauUnique2`. Elle porte les choix incomplets, le statut de
brouillon, les étapes et la validation du noyau. Une fabrique par système démarre
ces créations ; le service utilise un registre de fabriques injecté par bootstrap.
Une **fiche personnage** est un résultat complet prêt à jouer, sans étapes de
création. Pour chacun des deux jeux, la finalisation produit cette fiche après validation
de tous les choix ; la validation du noyau seule reste insuffisante. `nextStep` désigne la première
action non renseignée dans le parcours propre au jeu, y compris si cette action
reste à implémenter. Pour l’Anneau Unique, `FINALISER` reste indiqué jusqu’à
la finalisation de la fiche.
Voir la décision [ADR-0012](docs/adr/0012-creation-et-fiche-personnage.md).

Les étapes sont définies par `EtapeCreationDD52` et `anneauunique2.creation.EtapeCreation`,
avec leur ordre et leurs sous-étapes. Les guides exposent des objets `steps`
(`id`, `label`, `implemented`, `substeps`). D&D commence par la classe, au niveau 1
et avec zéro point d'expérience ; l'Anneau Unique commence par la culture et permet de
déterminer les attributs avant la vocation. Le nom est facultatif au démarrage.
Voir la décision [ADR-0013](docs/adr/0013-parcours-propres-aux-systemes.md).

Le guide D&D publie `workflowVersion: 2`. Les étapes `MAITRISES_ORIGINES` et
`EQUIPEMENT_ORIGINES` sont définies dans le domaine, avec leur progression et leur
validation. Les champs d’étape (`fields`) et les sections de formulaire
(`requestSchema.x-sections`) sont fournis par l’API ; le carnet n’en reconstruit
ni l’ordre ni les règles de complétude. Les acquis de classe et d’historique
proviennent des définitions et des instantanés déjà publiés.

Les actions `choose-origin-proficiencies` et `choose-starting-equipment` permettent
une validation et une persistance atomiques par groupe, avec une seule augmentation
de version. Un refus ne laisse pas de choix partiellement enregistrés. Les anciennes
routes restent disponibles pour compatibilité, mais ne figurent plus comme étapes
séparées du parcours. Voir [ADR-0023](docs/adr/0023-parcours-origines-publie-et-atomique.md).


L'API expose désormais les créations sur `/api/v1/character-creations`, en
remplacement de `/api/v1/characters`. Les données existantes sont conservées par
une migration Flyway qui renomme `character_sheets` en `character_creations`.
Le code d'erreur d'absence devient `CREATION_NOT_FOUND`.

`Systeme` est un record immuable contenant `identifiant()` et `nom()`. Chaque jeu
possède un fournisseur singleton : `FabriqueSystemeDD52e.INSTANCE` et
`anneauunique2.FabriqueSysteme.INSTANCE`. Leur méthode `getSysteme()` retourne
toujours le même descripteur. Bootstrap enregistre ces objets comme beans `Systeme` ;
les créations, fabriques, guides et codecs JDBC utilisent les mêmes instances.
`RegistreSystemes` conserve un catalogue ouvert, alimenté par les beans enregistrés.
Voir la décision [ADR-0011](docs/adr/0011-fournisseurs-systemes-singletons.md).

Dans le domaine, les classes propres à D&D sont regroupées dans `dnd52`, celles
de l’Anneau Unique v2 dans `anneauunique2`. Les autres couches utilisent respectivement
`dd52` et `anneauuniquev2`. Cela couvre les règles,
créations, systèmes, fabriques, fournisseurs de guides, DTO et codecs JDBC. Les contrats
et traitements communs restent dans le package parent ; bootstrap assemble les deux
systèmes. Voir la décision [ADR-0010](docs/adr/0010-packages-par-systeme.md).

Le choix H2/PostgreSQL concerne les adaptateurs de persistance et reste sans effet
sur les calculs métier. Flyway crée le schéma au démarrage sur les deux bases.
Les évolutions SQL doivent être vérifiées sur les deux bases : H2 ne reproduit
pas entièrement le comportement de PostgreSQL. Les données locales H2
ne sont pas transférées automatiquement vers PostgreSQL.

## Vérification

```bash
mvn verify
```

Les tests vérifient les calculs métier, les parcours REST, les erreurs, le contrôle
des versions, les migrations et la persistance H2. Pour vérifier le parcours HTTP
avec H2 ou PostgreSQL après démarrage :

```bash
python3 scripts/smoke_api.py http://localhost:8080
```

Le script crée deux créations de test dans la base cible. Docker Compose permet de
l'exécuter sur PostgreSQL sans installation locale de PostgreSQL.


Le vocabulaire D&D est exposé en français jusqu'aux capacités, invocations,
traits, héritages, ressources, tailles, états, propriétés d'armes et types de
dégâts. Le guide fournit leurs noms d'affichage ; effets et sources de magie
portent leur propre nom. Le format de sauvegarde `6` relit les anciennes références anglaises
sans modifier les récits du joueur ni les identifiants d'extension.


L'Anneau Unique expose également les libellés français du guide (vocations,
vertus, récompenses, particularités et voies d'Ombre). Son équipement de guerre
est résolu à partir d'identifiants, avec contrôles des compétences, de la culture
et du niveau de vie. Les montures et langues supplémentaires sont sauvegardées
avec la préparation et la fiche finale. Le tirage du numéro de profil reste côté front.


Pour le carnet d'aventure, `GET /api/v1` fournit les liens de découverte. Les
systèmes annoncent leurs actions, URL, méthodes HTTP et schémas de requête ; les
créations renvoient les URL liées à leur identifiant et la version courante.
Les champs communs `options` et `data` évitent de choisir une enveloppe JSON
selon le jeu. Le carnet peut suivre ce contrat sans construire de route D&D ou
Anneau Unique. Voir la section de découverte de `docs/api.md`.


Le guide de l’Anneau Unique expose également `workflowVersion: 2` : cinq groupes,
les sous-étapes, consignes, résumé des valeurs calculées et formulaires
contextualisés viennent du gestionnaire. Les profils, équipements autorisés,
coûts d’expérience et conditions des vertus et récompenses sont publiés dans
les schémas ; le client les présente sans reconstruire les règles.
Voir [le contrat du parcours publié](docs/api.md#anneau-unique--parcours-publié-version-2)
et [ADR-0024](docs/adr/0024-parcours-anneau-unique-publie.md).
