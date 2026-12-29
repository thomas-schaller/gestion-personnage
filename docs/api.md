# API REST — première version

Base : `http://localhost:8080/api/v1`. Les exemples utilisent `curl`.
Le catalogue retourné par le serveur fournit les identifiants acceptés, les profils
culturels, les bonus disponibles et les limites de prise en charge.

## Intégration du carnet d'aventure par découverte

Le carnet peut démarrer avec une seule URL configurée : `GET /api/v1`.
La réponse expose `links.systems` pour découvrir les jeux et `links.creations`
pour reprendre les brouillons. Chaque lien contient `href`, `method` et
`templated`. Les URL sont relatives à l'origine de l'API et tiennent compte de
son éventuel chemin de contexte ; les résoudre par rapport à l'hôte de l'API.

Le client ne construit aucune route propre à un jeu et ne conserve aucune
liste de systèmes en dur. Il affiche les `name` retournés par `links.systems`,
puis suit `links.self` du système sélectionné. Ce guide fournit :

- `options` : les catalogues du système dans un champ commun.
- `steps` : les étapes ordonnées ; leurs `actionIds` désignent les actions
  associées dans `actions`. Une étape calculée peut ne nécessiter aucune action.
- `actions` : identifiant, libellé, méthode HTTP, URL, type de contenu, schéma
  JSON de requête et valeurs par défaut de chaque opération recommandée.
- `links` : lecture du guide et liste des créations du système.

L'action `create` donne l'URL de création et `defaults.system`, déjà renseigné
par le serveur. Le carnet transmet ces valeurs, sans connaître l'identifiant
du jeu à l'avance. Les autres URL du guide de système peuvent contenir `{id}`
(`templated: true`). Après création, les URL de la réponse sont directement
utilisables, avec l'identifiant déjà résolu.

Une réponse de création fournit les champs communs suivants :

- `data` : état et valeurs calculées du système ; son contenu dépend du jeu.
- `links.self` : relecture du brouillon ; `links.guide` : guide de cette création.
- `actions` : opérations liées à la création, avec `href`, `method`, `contentType`
  et `defaults.version` courants. Les schémas sont conservés dans le guide pour
  éviter de les répéter à chaque sauvegarde.
- `nextStep` et `nextActionIds` : étape à renseigner et actions correspondantes.

`GET links.guide.href` retourne les schémas des actions avec les mêmes identifiants
et des URL déjà résolues. Pour construire les formulaires, lire `requestSchema` :
`properties`, `required`, types, énumérations et, pour les principaux catalogues,
`x-labels` (nom d'affichage par valeur). Ces schémas décrivent la structure ; les
restrictions conditionnelles de classe, culture, ressources et équipement restent
validées par le serveur. Un PATCH de préparation autorise `null` pour effacer ses
champs. Les champs sélectionnés pour une décision sont isolés dans son schéma.

Le carnet réutilise toujours la dernière réponse de création pour l'URL, la
méthode et la version de l'action. Un guide mis en cache fournit la structure,
mais sa version ne remplace pas celle de la réponse courante. Exemple générique :

```javascript
const action = creation.actions[actionId];
const body = { ...action.defaults, ...formValues };
const response = await fetch(new URL(action.href, apiOrigin), {
  method: action.method,
  headers: { "Content-Type": action.contentType },
  body: JSON.stringify(body)
});
```

La méthode provient du serveur : le client n'assume pas que toutes les opérations
utilisent PUT ou POST. Une sauvegarde remplace l'état local par la réponse reçue.
En cas de 409, relire `links.self` avant de réconcilier les modifications.

Lorsque `nextStep` est absent et que `actions.finalize.available` vaut `true`, le
client peut proposer la finalisation. L'action `finalize` est commune aux jeux,
mais son URL est fournie par leur adaptateur. Le `201` contient la fiche et un
`Location` pour la relire. Après relecture de la création, `links.sheet` fournit
cette même lecture ; les actions de modification disparaissent du brouillon clos.
La constitution de la fiche en jeu reste hors du périmètre des actions exposées.

Les champs historiques `dnd` et `oneRing`, et les routes détaillées ci-dessous,
restent disponibles. Les nouveaux clients peuvent utiliser les champs communs
`options` et `data` et suivre les actions annoncées. Un nouveau système déclare
ses actions dans un `FournisseurActionsCreation` de l'adaptateur REST ; les URL
et verbes sont lus dans ses contrôleurs. L'absence de fournisseur, une action
dupliquée ou une route introuvable est détectée au démarrage.

`GET /rule-systems` est construit depuis la liste des descripteurs `Systeme`
enregistrés au démarrage. Chaque entrée expose `system` (identifiant stable utilisé
dans les requêtes et en base) et `name` (nom lisible fourni par le singleton du jeu).
Par exemple : `DND_2024` et « Donjons & Dragons 2024 — SRD 5.2 ».
Un identifiant non enregistré est refusé avec `400 INVALID_REQUEST`.

## Créations et fiches finales

Toutes les ressources ci-dessous sont des **créations en cours**, qui peuvent être
incomplètes et sauvegardées entre les étapes. Une fiche personnage désigne un
résultat complet prêt à jouer, sans statut de brouillon ni étapes de création.
Les deux jeux proposent une finalisation et une ressource de fiche initiale persistante.

Les anciennes routes `/characters` sont remplacées par `/character-creations`.
Le code d'erreur d'absence est `CREATION_NOT_FOUND`.

## Parcours propres aux systèmes

`GET /rule-systems/{system}` et `GET /character-creations/{id}/guide` exposent les
étapes et sous-étapes ordonnées du jeu. `steps` est désormais une liste d'objets,
avec `id`, `label`, `implemented` et `substeps`, au lieu d'une liste de textes.
Un groupe est entièrement pris en charge seulement si son action et toutes ses
sous-étapes le sont ; un groupe `implemented=false` peut contenir des actions déjà
disponibles. Les limites de ces actions restent précisées dans `limitations`.

Extrait du début du guide D&D :

```json
{
  "id": "CLASSE",
  "label": "Choisir une classe",
  "implemented": true,
  "substeps": [
    {"id": "NIVEAU_EXPERIENCE", "label": "Noter le niveau 1 et les 0 points d’expérience", "implemented": true, "substeps": []},
    {"id": "FORMATIONS_ARMURES", "label": "Noter les formations en armures", "implemented": true, "substeps": []}
  ]
}
```

Chaque création indique `nextStep`, l'identifiant de la première action non
renseignée dans l'ordre de son jeu. Les anciens identifiants communs `ORIGIN`,
`ATTRIBUTES`, `REVIEW` et `TO_BE_COMPLETED` sont retirés. Une création D&D commence
par `CLASSE`, une création Anneau Unique par `CULTURE`. Les formations en armures D&D sont acquises depuis la configuration de classe. Le bonus culturel des Rôdeurs nécessite un choix explicite. Lorsque toutes
les étapes du jeu sont renseignées, `nextStep` est absent.
Les actions disponibles restent accessibles indépendamment de ces étapes manquantes.

`POST /character-creations` accepte un `name` facultatif pour permettre de nommer
le personnage à l'étape prévue par son jeu. Une création sans nom expose `name=""`.
`PUT /character-creations/{id}/identity` permet de renseigner le nom ultérieurement
et refuse un nom vide. Les sauvegardes se font après chaque mutation et restent
accessibles avec `GET /character-creations/{id}`.

`POST /character-creations/{id}/validate-core` conserve son rôle de validation du
seul noyau pris en charge. Le statut `CORE_VALIDATED` ne termine aucune des deux créations et ne remplit pas
les étapes manquantes. Le guide D&D annonce `scope=LEVEL_ONE_V1` ; le guide
Anneau Unique annonce `scope=CHARACTER_CREATION_V1`. La fiche nécessite l’opération
`one-ring/finalize` ou `dnd/finalize` distincte.

## D&D 2024

Le catalogue SRD propose les douze classes, les neuf espèces détaillées ci-dessous, et les
historiques `ACOLYTE`, `CRIMINEL`, `SAGE`, `SOLDAT`. Le catalogue injecté par défaut
ajoute les douze historiques du Manuel du Joueur 2024. Les trois méthodes de
caractéristiques sont prises en charge au niveau 1, avec zéro point d'expérience. `dnd.level` et `dnd.experience`
sont exposés dès le démarrage de la création. Le tableau standard utilise chaque valeur exactement une fois ; les trois méthodes
reçoivent des bonus d'historique de +2/+1 ou +1/+1/+1.

Classes, espèces et historiques sont des définitions ouvertes enregistrées dans
le `CatalogueCreationDD52` injecté. Les identifiants de `characterClass`, `species`
et `background` restent des chaînes JSON. Un identifiant non enregistré ou une
valeur non textuelle est refusé avec `400 INVALID_REQUEST`. Les anciens JSON et
sauvegardes restent lisibles ; aucune migration SQL n'est nécessaire.

Le guide conserve `dnd.classes`, `dnd.species` et `dnd.backgroundBonuses` sous leur
forme historique (identifiants ou dictionnaire indexé par identifiant). Il ajoute
`classDefinitions`, `speciesDefinitions`, `backgroundDefinitions` : les définitions
avec `identifiant`, `nom` et les paramètres actuellement pris en charge (`hitDie`,
`bonusPointsVieParNiveau` ou `abilities`). Enregistrer une extension la rend
accessible au guide, aux requêtes et à la relecture. Les définitions utilisées
par des sauvegardes doivent rester enregistrées sous leurs identifiants stables.
L'administration des catalogues par REST n'est pas implémentée ; ils sont fournis
par configuration/injection.

```bash
curl -sS http://localhost:8080/api/v1/rule-systems/DND_2024

curl -i -X POST http://localhost:8080/api/v1/character-creations \
  -H 'Content-Type: application/json' \
  -d '{"system":"DND_2024"}'
```

Récupérer l'identifiant retourné, puis remplacer `ID_DND` dans les appels suivants :

```bash
curl -X PUT http://localhost:8080/api/v1/character-creations/ID_DND/dnd/class \
  -H 'Content-Type: application/json' -d '{"version":0,"characterClass":"FIGHTER"}'

curl -X PUT http://localhost:8080/api/v1/character-creations/ID_DND/dnd/background \
  -H 'Content-Type: application/json' -d '{"version":1,"background":"SOLDAT"}'

curl -X PUT http://localhost:8080/api/v1/character-creations/ID_DND/dnd/species \
  -H 'Content-Type: application/json' -d '{"version":2,"species":"HUMAN"}'

curl -X PUT http://localhost:8080/api/v1/character-creations/ID_DND/attributes \
  -H 'Content-Type: application/json' \
  -d '{"version":3,"dnd":{"scores":{"FORCE":15,"DEXTERITE":14,"CONSTITUTION":13,"INTELLIGENCE":12,"SAGESSE":10,"CHARISME":8},"bonuses":{"FORCE":2,"CONSTITUTION":1}}}'

curl -X POST http://localhost:8080/api/v1/character-creations/ID_DND/validate-core \
  -H 'Content-Type: application/json' -d '{"version":4}'
```

L'exemple donne Force 17, Constitution 14, modificateur de Charisme −1,
bonus de maîtrise +2 et 12 PV de base. La robustesse naine ajoute 1 PV pour `DWARF`.
`baseInitiative` et `baseUnarmoredArmorClass` sont des valeurs de base, avant les
dons, aptitudes de classe et équipements. Les configurations et choix disponibles
sont conservés ; les effets des dons, traits et capacités, les sorts et les choix
détaillés d’outils ou d’aptitudes restent à compléter.

## D&D — configurations et données cumulées

Les trois listes `classDefinitions`, `backgroundDefinitions` et `speciesDefinitions`
du guide incluent désormais `configuration` :

| Configuration | Informations disponibles |
| --- | --- |
| Classe | Caractéristiques principales, maîtrises de sauvegarde, formations en armures, maîtrises d'armes et d'outils fixes, choix d'outils, nombre et liste des compétences proposées, aptitudes de niveau 1, langues fixes, lots d'équipement |
| Historique | Don d'origine, compétences et outils fixes, choix d'outils, lots d'équipement |
| Espèce | Type de créature, tailles proposées, vitesse et vision dans le noir en pieds, traits, résistances, avantages de sauvegarde, choix supplémentaires de compétence et de don, liste des compétences proposées et options d’héritage |

Les identifiants de compétences, traits et aptitudes utilisent les libellés
techniques anglais. Les lots `OptionEquipementDD52` contiennent un `identifiant`,
une liste d'`objets` et des `piecesOr`. Un objet indiqué comme étant à choisir
reste un choix supplémentaire ; il n'est pas remplacé par une valeur arbitraire.
Les constructeurs simplifiés des définitions d'extension fournissent des configurations
vides ; il faut renseigner les constructeurs complets pour proposer leurs choix.

`dnd.donnees` contient un instantané immuable des définitions acquises (`classe`,
`historique`, `espece`), `competencesClasse`, `languesChoisies`,
`equipementHistorique`, `scoresInitiaux` et `valeursCalculees`. Le nom reste dans
`name`. Les valeurs non déterminées sont absentes et les collections de choix non
réalisés sont vides. Les méthodes métier de `DonneesCreationDD52` exposent aussi
les unions de maîtrises, langues et dons fixes, ainsi que les jets de sauvegarde.
`preparation` conserve les décisions de finalisation.
Leur présence ne signifie pas que tous les effets des capacités sont automatisés.

`PUT /character-creations/{id}/dnd/choices` reçoit `version` et exactement une
décision. Exemples indépendants :

```json
{"version":1,"competencesClasse":{"competences":["INTUITION","PERCEPTION"]}}
{"version":2,"langues":{"langues":["ELFIQUE","NAIN"]}}
{"version":3,"equipementHistorique":{"option":"B"}}
```

Les compétences doivent être proposées par la classe, respecter son nombre de
choix et compléter les maîtrises de l'historique. Les deux langues sont choisies
parmi les langues standard ; `COMMUN` et les langues fixes de classe sont ajoutés
par le modèle sans consommer ces choix. Les choix supplémentaires de l'Humain,
l'autre langue du Roublard et les choix d'outils, de taille et de sorts sont
conservés dans `preparation`. La décision d'équipement d'historique sélectionne
un lot ; `preparation.equipementClasse` sélectionne le lot de classe.

Une sauvegarde récente conserve les définitions et calculs de son instantané,
même si le catalogue change ensuite. Les anciens JSON sans `donnees` sont relus
en reconstruisant les données disponibles à partir du catalogue courant.
La validation du noyau seule reste insuffisante pour produire la fiche finale.

## D&D — finalisation de niveau 1

Après l'origine, les caractéristiques, les compétences de classe, les deux
langues et le lot d'historique, envoyer une décision `preparation` sur
`PUT /character-creations/{id}/dnd/choices`. Cette décision regroupe les derniers
choix, est conservée en base et incrémente la version une fois. Le nom peut être
renseigné séparément, jusqu'à la finalisation. Les textes de passé, présent,
apparence et personnalité peuvent être vides ; âge, taille, alignement et genre
restent obligatoires.

Exemple pour un guerrier nain avec l'historique Criminel :

```json
{
  "version": 6,
  "preparation": {
    "preparation": {
      "identite": {
        "age": 45, "taille": "MOYENNE", "alignement": "NEUTRE_BON",
        "genre": "Masculin", "passe": "", "present": "", "apparence": "", "personnalite": ""
      },
      "capacites": {
        "styleCombat": "DEFENSE", "expertises": [],
        "bottesArmes": ["EPEE_A_DEUX_MAINS", "EPEE_LONGUE", "ARC_COURT"],
        "outilsClasse": [], "outilsHistorique": [], "competencesEspece": []
      },
      "dons": [{"identifiant": "VIGILANT", "toursDeMagie": [], "maitrises": []}],
      "sorts": {"toursDeMagie": [], "prepares": [], "grimoire": [], "toursDuTome": [], "rituelsDuTome": []},
      "equipementClasse": "A", "armurePortee": "COTTE_DE_MAILLES", "bouclierEquipe": false
    }
  }
}
```

Les valeurs absentes `ordre`, `styleCombat`, `invocation`, `langueRoublard`,
`caracteristiqueMagie` et `sortNiveau1` valent `null` lorsqu'elles ne s'appliquent
pas. Fournir les collections, même vides. Les valeurs sont contrôlées par les
configurations ; aucun bonus, PV ou DD calculé n'est accepté dans cette décision.
Les options de sorts, d'armes, d'outils, de dons, de styles et d'invocations sont
exposées dans `GET /rule-systems/DND_2024`, sous `dnd.finalisation`. Les profils
propres aux classes sont sous `dnd.classDefinitions[].configuration.profilCapacites`.

- `dons` commence par le don imposé par l'historique, suivi du don supplémentaire
  d'espèce si nécessaire. Pour `INITIE_A_LA_MAGIE_CLERC`, `INITIE_A_LA_MAGIE_DRUIDE`
  ou `INITIE_A_LA_MAGIE_MAGICIEN`, fournir `caracteristiqueMagie` (INTELLIGENCE,
  SAGESSE ou CHARISME), deux `toursDeMagie`, un `sortNiveau1` de la liste concernée
  et `maitrises: []`. Pour `DOUE`, fournir trois identifiants distincts de
  compétences ou d'outils dans `maitrises`. Les dons non répétables ne se cumulent pas.
- `capacites` contient l'ordre, le style, l'invocation, les deux expertises du
  roublard parmi ses compétences maîtrisées, ses armes de botte maîtrisées,
  les choix d'outils et les choix d'espèce. Le roublard renseigne une langue
  supplémentaire distincte dans `langueRoublard`. L'instrument ou l'outil d'un
  lot de classe portant `(choice)` est choisi dans `outilEquipementClasse`,
  parmi `capacites.outilsClasse`. Le lot d'historique utilise le choix d'outil
  historique. Ces identifiants remplacent les mentions `(choice)` de l'inventaire.
- `sorts` distingue les tours de magie, les sorts préparés, le grimoire et les
  choix du Tome. Ne pas compter les sorts toujours préparés dans `prepares`.
  Le Tome accorde trois tours et deux rituels de niveau 1 non déjà préparés.
- `armurePortee` accepte `AUCUNE` et les douze identifiants de `dnd.finalisation.armures`.
  L'armure et le bouclier doivent être possédés (lot initial ou achat) et correspondre
  aux formations. Le plafond de Dextérité, la pénalité de vitesse liée à la Force et
  le désavantage de Discrétion sont appliqués.
- `achats` contient les articles du panier et le nombre de lots de chaque article, sans prix fourni par
  le client. Le solde exact est conservé dans `mecanique.soldeCuivre`, et les prix
  des achats dans `mecanique.achats`. `mecanique.piecesOr` reste la partie entière
  du solde en PO (le reste en cuivre est conservé). Voir le panier ci-dessous.

| Classe | Tours de magie | Sorts préparés de classe | Autres choix initiaux |
| --- | ---: | ---: | --- |
| Barbare | 0 | 0 | 2 bottes |
| Barde | 2 | 4 | 3 instruments maîtrisés |
| Clerc | 3 (+1 Thaumaturge) | 4 | Ordre Protecteur ou Thaumaturge |
| Druide | 2 (+1 Magicien) | 4 | Ordre Gardien ou Magicien ; Communication avec les animaux toujours préparé |
| Guerrier | 0 | 0 | Style de combat et 3 bottes |
| Moine | 0 | 0 | 1 outil d'artisan ou instrument |
| Paladin | 0 | 2 | 2 bottes |
| Rôdeur | 0 | 2 | 2 bottes ; Marque du chasseur toujours préparé |
| Roublard | 0 | 0 | 2 expertises, 2 bottes et 1 langue supplémentaire |
| Ensorceleur | 4 | 2 | Sorcellerie innée |
| Occultiste | 2 | 2 | 1 invocation ; 1 emplacement récupéré au repos de courte durée |
| Magicien | 3 | 4 | 6 sorts au grimoire, dont les 4 préparés |

Le don d'historique peut ajouter sa propre magie indépendamment de ce tableau.
Les lanceurs autres que l'occultiste ont deux emplacements de niveau 1.

`POST /character-creations/{id}/dnd/finalize`, corps `{"version":7}`, valide les
informations requises, retourne `201` avec la fiche et un `Location` vers
`GET /dnd/character-sheets/{id}`. La fiche et la clôture du parcours (`FINALIZED`,
version +1) sont enregistrées dans la même transaction. Une création incomplète
est refusée avec `422 RULE_VIOLATION`. Une version périmée ou une seconde
finalisation donne `409 VERSION_CONFLICT`. Les modifications d'une création
clôturée sont refusées. Une fiche inconnue donne `404`.

La réponse conserve les valeurs finales, inventaire, langues, sauvegardes,
compétences et Perception passive. `mecanique` contient les informations
supplémentaires : taille, vitesse, vision, outils, armes maîtrisées, bottes,
magie par source, réserves et effets avec action, conditions et durée.
`mecanique.attaques` fournit les profils de base des armes possédées et des mains
nues : caractéristique utilisée, bonus d’attaque et de dégâts, dés, type de dégâts,
propriétés, portées et botte choisie. Les bonus conditionnels restent distincts.
Ce cliché initial est immuable ; `FicheCreeeDD52.fiche()` reconstitue un objet
métier mutable indépendant. L'API n'expose pas encore les modifications en jeu.

Modifier classe, historique, espèce, compétences, langues ou lot d'historique
invalide uniquement les choix de préparation qui en dépendent ; les descriptions
et autres décisions indépendantes restent acquises. Renvoyer le même choix conserve la préparation.
Changer les valeurs de caractéristiques la conserve et recalcule les résultats.
Les limites de résolution en jeu sont détaillées dans [les règles](rules.md#dd).

## D&D — toutes les espèces du SRD

Le catalogue par défaut couvre les neuf espèces du SRD 5.2.1. Les quatre
historiques `ACOLYTE`, `CRIMINEL`, `SAGE` et `SOLDAT` constituent déjà tous les
historiques de ce document. Les espèces, historiques et classes demeurent des
objets de définition extensibles.

| Identifiant | Tailles | Choix d'héritage | Bénéfices de niveau 1 principaux |
| --- | --- | --- | --- |
| `DRAGONBORN` | MOYENNE | NOIR, BLEU, AIRAIN, BRONZE, CUIVRE, OR, VERT, ROUGE, ARGENT, BLANC | Résistance et souffle selon l'ascendance ; vision dans le noir 60 pieds |
| `DWARF` | MOYENNE | Aucun | Robustesse, résistance au poison, connaissance de la pierre ; vision 120 pieds |
| `ELF` | MOYENNE | DROW, HAUT_ELFE, ELFE_SYLVESTRE | Magie de lignée, ascendance féerique, Transe ; une compétence parmi INTUITION, PERCEPTION, SURVIE |
| `GNOME` | PETITE | GNOME_DES_FORETS, GNOME_DES_ROCHES | Magie de lignée ; avantage aux sauvegardes INT/WIS/CHA ; vision 60 pieds |
| `GOLIATH` | MOYENNE | NUAGES, FEU, GIVRE, COLLINES, PIERRE, TEMPETE | Pouvoir d'ascendance, carrure puissante ; vitesse 35 pieds |
| `HALFELIN` | PETITE | Aucun | Vaillance, agilité, Chance et discrétion naturelle |
| `HUMAN` | PETITE ou MOYENNE | Aucun | Inspiration au repos de longue durée, une compétence et un don d'origine |
| `ORC` | MOYENNE | Aucun | Poussée d'adrénaline et Endurance implacable ; vision 120 pieds |
| `TIEFLING` | PETITE ou MOYENNE | ABYSSAL, CHTONIEN, INFERNAL | Résistance et tour de magie de l'héritage, Thaumaturgie ; vision 60 pieds |

Choisir l'espèce avec la route existante `PUT /character-creations/{id}/dnd/species`.
La configuration expose `heritages` et `competencesProposees` ; `preparation`
ajoute une composante `heritage`, par exemple :

```json
"heritage": {"heritage": "DROW", "caracteristiqueMagie": "SAGESSE"}
```

Cette composante se place dans `preparation.preparation` de la décision complète
de fin de parcours, au même niveau que `identite` et `capacites`. Pour un Drakéide
ou Goliath, fournir uniquement `heritage`, sans caractéristique de magie. Pour
Elfe, Gnome ou Tieffelin, choisir INTELLIGENCE, SAGESSE ou CHARISME. Pour les quatre
espèces sans héritage, omettre la composante ou fournir `null`. Les choix non
proposés par la configuration sont refusés avant mutation.

Les compétences d'espèce sont choisies dans `capacites.competencesEspece`.
Les tours et sorts accordés par la lignée sont acquis automatiquement : ne pas
les ajouter aux choix de sorts de classe. Leur source indépendante est
`MAGIE_ESPECE_ELF`, `MAGIE_ESPECE_GNOME` ou `MAGIE_ESPECE_TIEFLING`, avec sa propre caractéristique,
son DD et son bonus d'attaque. La magie du gnome des forêts a une réserve
`MAGIE_ESPECE` de deux utilisations gratuites au niveau 1, récupérées au repos
de longue durée ; le sort peut aussi être lancé en rituel puisqu'il est préparé.

La fiche conserve l'identité de l'héritage dans `mecanique.heritage` et applique
les résistances, les vitesses et la vision correspondantes. Le gnome et le
halfelin ont la taille PETITE ; l'Humain et le Tieffelin permettent un choix.
Les réserves `SOUFFLE`, `ASCENDANCE_GIGANTE`, `POUSSEE_D_ADRENALINE` et
`ACHARNEMENT` sont présentes uniquement si les traits les accordent.
Les nouveaux champs sont optionnels pour relire les anciens instantanés.

Les méthodes de jeu restent dans le domaine, avec les mêmes limites de résolution
que les autres capacités. Le souffle consomme une utilisation pour toute sa zone
et renvoie un `SouffleDraconiqueDD52` (forme, DD, type et dégâts). Les PV temporaires
de l'Orc ne se cumulent pas ; la Poussée d'adrénaline récupère toutes ses utilisations
au repos de courte durée, tandis que l'Endurance implacable récupère au repos de longue durée.
`remplacerTourHautElfe` est permis une fois après chaque repos de longue durée ;
`magieActuelle()` expose la source mise à jour. La magie initiale sauvegardée reste
un cliché de création. Les mécanismes de gnome sont limités à trois actifs,
avec expiration à huit heures ; l'appelant fournit l'instant de fin de création
et vérifie que l'effet décrit est un effet de Prestidigitation.

## Anneau Unique v2 — livre de base

Le catalogue du livre de base contient six cultures :

| Identifiant | Culture |
| --- | --- |
| `BARDINGS` | Bardides |
| `DWARVES_OF_DURINS_FOLK` | Nains du peuple de Durin |
| `ELVES_OF_LINDON` | Elfes de Lindon |
| `HOBBITS` | Hobbits de la Comté |
| `MEN_OF_BREE` | Hommes de Bree |
| `RANGERS_OF_THE_NORTH` | Rôdeurs du Nord |

Ces identifiants sont résolus dans le catalogue de configurations de création ;
ils ne correspondent plus à une enum. Les requêtes, réponses et sauvegardes
conservent leurs identifiants texte. Une culture inconnue ou un identifiant JSON
non textuel est refusé avec `400 INVALID_REQUEST`.
Le guide expose leurs six profils, dans l'ordre des indices 1 à 6. Les six vocations
sont prises en charge avec leurs compétences favorites, particularités et voies d’Ombre.
Les attributs, leurs SR et les valeurs dérivées sont calculables après le choix de
culture, avant de choisir la vocation. Seuls les profils culturels proposés sont
pris en charge pour les attributs ; leur sélection aléatoire relève du front.
Changer de vocation conserve les attributs culturels.
Les profils des Rôdeurs sont proposés avant le bonus culturel. Le choix de
bonus applique +1 à un attribut, ajuste ses SR et sa caractéristique dérivée ;
changer de bonus remplace le précédent sans le cumuler.

Le guide expose également `oneRing.cultureRules`, indexé par identifiant de
culture : avantage culturel, niveau de vie, langues, rangs initiaux,
`favoritesProposees`, `combatsPrincipauxProposes` et `particularitesProposees`.
Les avantages, particularités et voies d’Ombre sont exposés en français.
Les langues optionnelles sont des choix explicites et restent facultatives.

Chaque réponse de création Anneau Unique expose `oneRing.donnees` avec les
informations déjà acquises : `avantageCulturel`, `niveauDeVie`, `langues`,
`attributs`, `caracteristiquesDerivees`, `competences`, `competencesFavorites`,
`particularites`, `age`, `vaillance` et `sagesse`. Le nom reste dans `name`.
Les champs non déterminés sont absents ; les collections de choix non effectués
sont vides. Les SR sont calculés à partir des attributs et restent dans `calculated`.

Trois opérations complètent les choix culturels (préfixe
`/api/v1/character-creations/{id}`) :

| Opération | Exemple de corps JSON |
| --- | --- |
| `PUT /one-ring/skills` | `{"version":2,"favorite":"DISCRETION","primaryCombat":"ARCS","secondaryCombat":"EPEES"}` |
| `PUT /one-ring/distinctive-features` | `{"version":3,"features":["Joyeux","Rustique"]}` |
| `PUT /one-ring/age` | `{"version":4,"age":45}` |

La compétence favorite et le combat principal doivent être proposés par la
culture. Le combat principal reçoit le rang 2 ; une autre compétence de combat
reçoit le rang 1. Deux particularités distinctes doivent être choisies dans la
liste culturelle. L'âge doit être positif ; les âges usuels par culture ne sont
pas encore vérifiés. Le nom se renseigne avec l'opération `identity` existante.
Ces décisions conservent les autres informations acquises. Un changement de
culture réinitialise les données culturelles et conserve le nom et l'âge.

Les données cumulées sont sauvegardées dans `details.donnees`, sans migration
SQL. Les anciens JSON sans ce champ sont relus en reconstruisant les données
initiales depuis le catalogue. Les choix restants et la finalisation sont décrits ci-dessous.

```bash
curl -X POST http://localhost:8080/api/v1/character-creations \
  -H 'Content-Type: application/json' \
  -d '{"system":"THE_ONE_RING_2E"}'

curl -X PUT http://localhost:8080/api/v1/character-creations/ID_TOR/one-ring/culture \
  -H 'Content-Type: application/json' -d '{"version":0,"culture":"HOBBITS"}'

curl -X PUT http://localhost:8080/api/v1/character-creations/ID_TOR/attributes \
  -H 'Content-Type: application/json' -d '{"version":1,"oneRingAttributeSet":1}'

curl -X PUT http://localhost:8080/api/v1/character-creations/ID_TOR/one-ring/calling \
  -H 'Content-Type: application/json' -d '{"version":2,"calling":"TREASURE_HUNTER"}'

curl -X POST http://localhost:8080/api/v1/character-creations/ID_TOR/validate-core \
  -H 'Content-Type: application/json' -d '{"version":3}'
```

Le premier profil Hobbit donne Corps 3, Cœur 6, Esprit 5 ; les seuils sont 17, 14,
15 ; l'Endurance vaut 21, l'Espoir 16 et la Parade de base 17. Vaillance et Sagesse
commencent à 1. Cet exemple ne renseigne pas encore les choix culturels et de
vocation, l’expérience, l’équipement, la vertu et la récompense nécessaires à
la finalisation. La compagnie se constitue séparément.

Dans cet aperçu de création, `oneRing.calculated.endurance` et `hope` sont les maxima
de base calculés depuis les attributs et la culture ; `parry` est la Parade de base.
Leurs noms JSON restent identiques. Ce parcours n'enregistre pas la dépense des
ressources courantes d'une fiche en cours de jeu.

## Anneau Unique — préparation et finalisation

`PUT /character-creations/{id}/one-ring/preparation` reçoit `version` et exactement
une décision parmi celles-ci. Chaque décision valide incrémente la version.

```json
{"version":6,"vocation":{"favorites":["VIGILANCE","SOINS"]}}
{"version":7,"experience":{"rangs":{"ARCS":3,"EPEES":2}}}
{"version":9,"vertu":{"vertu":"CONFIDENCE"}}
{"version":10,"recompense":{"recompense":"GRIEVOUS","cible":"ARME","arme":0}}
```

Ces lignes illustrent des requêtes indépendantes, pas un document JSON unique.
Les décisions disponibles sont :

| Champ | Contenu et validation |
| --- | --- |
| `avantage` | `{"attribut":"CORPS"}` pour les Rôdeurs ; valeurs `CORPS`, `COEUR`, `ESPRIT` |
| `vocation` | Deux `favorites` proposées par la vocation ; le Champion renseigne aussi `ennemi` parmi `Hommes mauvais`, `Orques`, `Araignées`, `Trolls`, `Wargs`, `Morts-vivants` |
| `experience` | `rangs` cibles par compétence ; exactement dix points, coûts cumulés, rang commun maximal 4 et combat maximal 3 |
| `equipement` | `selection` par identifiants du catalogue et `objetsUtiles` distincts selon le niveau de vie ; ancien `combat` structuré accepté uniquement si ses valeurs correspondent au catalogue |
| `vertu` | `vertu` parmi les six `virtues` du guide ; `MASTERY` reçoit deux `favorites`, `PROWESS` un `seuil` |
| `recompense` | `recompense` parmi les six `rewards`, `cible` parmi `ARME`, `ARMURE`, `CASQUE`, `BOUCLIER` ; `arme` est un indice à partir de zéro, uniquement pour une arme |

Le guide expose également `callingFavouredSkills` et `culturalAttributeChoices`.
Une arme doit correspondre à chaque compétence de combat entraînée, sans doubler
la même compétence. Des armes de bagarre peuvent s'y ajouter sans inventer une
cinquième compétence entraînée. Le serveur fournit les dégâts, Blessure, charge,
qualités naturelles, protection et Parade depuis son catalogue. Il contrôle
les restrictions des Nains et Hobbits et le niveau de vie minimal des pièces.
Les montures et langues supplémentaires sont prises en charge ci-dessous ; la
constitution collective de compagnie (garant, refuge et attachements) reste distincte.

`oneRing.donnees.preparation` conserve les décisions restantes. Changer les
compétences culturelles efface les dépenses d’expérience, l’équipement et sa
récompense. Refaire l’expérience efface équipement et récompense ; changer
l’équipement efface la récompense. Changer la vocation efface ses aptitudes
choisies. Ces invalidations permettent de refaire les choix dépendants.

`POST /character-creations/{id}/one-ring/finalize` reçoit `{"version":11}`. Une
création incomplète donne `422 RULE_VIOLATION` et énumère les informations
manquantes. La finalisation produit une fiche indépendante avec les ressources
initiales pleines, les choix et les effets appliqués. La réponse `201 Created`
indique `Location: /api/v1/one-ring/character-sheets/{id}`. Cette ressource se relit
avec `GET` ; un identifiant absent donne `404`.

Une transaction unique sauvegarde la fiche et place le parcours dans l'état `FINALIZED`,
avec un incrément de version. Un conflit ou une nouvelle tentative de finalisation
donne `409 VERSION_CONFLICT`. Un parcours finalisé ne peut plus être modifié.
La fiche initiale est persistée séparément ; l’API de modification d’une fiche en
cours de jeu reste à réaliser. Le champ `id` de la ressource reprend celui du parcours.

La fiche expose ses effets culturels, les indicateurs de jets favoris, les bonus
contre l’avarice et de Communauté. Les bonus contextuels n’effectuent pas eux-mêmes
les jets, ne modifient pas une compagnie partagée et ne gèrent pas les phases.

## Modification, liste et concurrence

- `PUT /character-creations/{id}/identity` reçoit `{"version":3,"name":"Nouveau nom"}`.
- Les routes propres au jeu et `attributes` servent aussi à modifier une création existante.
- `PUT /character-creations/{id}/origin` conserve le raccourci groupé existant :
  classe/historique/espèce pour D&D ou culture/vocation pour l'Anneau Unique.
- Pour D&D, changer de classe conserve historique, espèce, caractéristiques,
  langues et lot d'historique, et redemande les compétences de la nouvelle classe.
  Changer d'espèce conserve la répartition et recalcule les valeurs de base.
  Un changement d'historique efface le lot d'équipement associé ; les bonus sont conservés s'ils
  restent autorisés, sinon ils sont à refaire et les scores initiaux sont gardés.
  Les compétences de classe sont à refaire si elles doublonnent avec celles du
  nouvel historique. Le raccourci `origin` suit ces mêmes règles.
- Pour l'Anneau Unique, changer de culture réinitialise les données culturelles,
  les attributs et la vocation ; choisir une vocation conserve les attributs.
- Une modification d'origine ou de caractéristiques remet le statut à `DRAFT`.
  Un changement de nom conserve le statut.
- `GET /character-creations?system=DND_2024&offset=0&limit=20` filtre et pagine les créations ;
  `system` est facultatif, `limit` est compris entre 1 et 100. Le tri est croissant
  par date de création puis identifiant. La liste n'annonce pas de nombre total.

Chaque mutation exige la `version` courante et retourne une nouvelle version.
Après un conflit, relire la création et réconcilier les choix avant de réessayer.
La vérification SQL de version est atomique. Un échec de validation ne modifie
ni les choix ni la version persistée. Le système de règles d'une création est immuable.

Les objets de création Java sont mutables et sont reconstitués depuis la base à
chaque lecture. Une décision modifie l'instance chargée, puis la sauvegarde utilise
la version attendue. Aucune création n'est conservée dans la fabrique singleton.
Ce choix interne conserve les contrats JSON et les réponses `409 Conflict`.

## Erreurs

Les erreurs fonctionnelles utilisent `application/problem+json` avec un champ `code` :

- `400 INVALID_REQUEST` : JSON, type ou identifiant de catalogue invalide ; les
  champs inconnus, nombres à la place des enums et nombres décimaux pour les entiers
  sont refusés.
- `404 CREATION_NOT_FOUND` : création inexistante.
- `409 VERSION_CONFLICT` : modification basée sur une ancienne version.
- `422 RULE_VIOLATION` : choix ou étape incompatible, nom vide lors du renommage, version absente,
  répartition incorrecte, profil culturel hors limites ou pagination invalide.

L'API n'expose pas encore d'authentification ni de gestion de propriétaires.
Les calculs sont effectués sur le serveur et ne sont jamais acceptés dans les requêtes.

## Vérification HTTP reproductible

Après démarrage de l'application, avec Python 3 disponible :

```bash
python3 scripts/smoke_api.py http://localhost:8080
```

Le script crée deux créations de test, réalise les parcours et vérifie leur relecture
ainsi que le refus d'une écriture périmée. Il conserve ces deux créations dans la base.

### Libellés français D&D

Le guide `GET /api/v1/rule-systems/DND_2024` expose les noms français des
caractéristiques dans `dnd.nomsCaracteristiques` (par exemple `FORCE` →
`Force`, `SAGESSE` → `Sagesse`). `dnd.finalisation.nomsOutils` et
`dnd.finalisation.nomsCategoriesOutils` donnent les noms des outils et de leurs
catégories, par identifiant. Les armes exposent leur nom français dans `nom`.
Utiliser ces noms pour l’affichage et les identifiants français pour les choix
et les clés de scores. Les sauvegardes anglaises sont converties à la lecture ;
les nouvelles sauvegardes portent `versionIdentifiants: 6`. Les identifiants de
classes et espèces ne changent pas. Les sorts utilisent également des identifiants français. Les lettres des lots
d’équipement (`A`, `B`, `C`) restent identiques.

Les requêtes utilisent désormais, par exemple :

| Catégorie | Identifiant français |
| --- | --- |
| Caractéristiques | `FORCE`, `DEXTERITE`, `CONSTITUTION`, `INTELLIGENCE`, `SAGESSE`, `CHARISME` |
| Historiques | `ACOLYTE`, `CRIMINEL`, `SAGE`, `SOLDAT` |
| Armes et armures | `EPEE_LONGUE`, `LANCE`, `LANCE_D_ARCON`, `CUIR`, `COTTE_DE_MAILLES`, `AUCUNE` |
| Outils | `OUTILS_DE_VOLEUR`, `MATERIEL_DE_CALLIGRAPHE`, `KIT_D_HERBORISTE` |
| Dons | `VIGILANT`, `ATTAQUANT_SAUVAGE`, `DOUE`, `INITIE_A_LA_MAGIE_CLERC`, `INITIE_A_LA_MAGIE_DRUIDE`, `INITIE_A_LA_MAGIE_MAGICIEN` |

Les anciens identifiants anglais sont pris en charge à la lecture des sauvegardes,
uniquement. Les clients de l’API doivent envoyer les identifiants français.

Les maîtrises utilisent aussi des identifiants français : `ATHLETISME`,
`DISCRETION`, `INTUITION`, `ARCANES`, `ESCAMOTAGE`, etc. Les groupes d’armes
sont `ARMES_COURANTES`, `ARMES_DE_GUERRE`, `ARMES_DE_GUERRE_LEGERES` et
`ARMES_DE_GUERRE_FINESSE_OU_LEGERES`. Les formations en armures sont
`ARMURES_LEGERES`, `ARMURES_INTERMEDIAIRES`, `ARMURES_LOURDES` et `BOUCLIERS`.
Les bottes sont `ENCHAINEMENT`, `ECORCHURE`, `ENTAILLE`, `POUSSEE`, `SAPE`,
`RALENTISSEMENT`, `RENVERSEMENT` et `CONTRARIETE`. Les sauvegardes antérieures,
y compris celles en version 2, sont converties à la lecture.

### Historiques du Manuel du Joueur 2024

Le catalogue par défaut publie les seize historiques dans `backgroundDefinitions`
et `backgroundBonuses`. Les douze compléments sont `ARTISAN`, `ARTISTE`, `CHARLATAN`,
`ERMITE`, `FERMIER`, `GARDE`, `GUIDE`, `MARCHAND`, `MARIN`, `NOBLE`, `SCRIBE` et `VOYAGEUR`.
Les quatre historiques du SRD restent disponibles avec leurs définitions existantes.

Les dons supplémentaires figurent dans `dnd.finalisation.donsOrigine`. Pour
`FACONNEUR` et `MUSICIEN`, `SelectionDonDD52.maitrises` contient trois nouveaux
outils parmi `dnd.finalisation.outilsParDon[identifiant]`. Ils complètent l'outil
choisi séparément dans `capacites.outilsHistorique`. Le Façonneur est limité aux
huit outils de la table Fabrication rapide. Ces maîtrises n'ajoutent pas les
objets correspondants à l'inventaire.

Les lots de l'Artiste et de l'Artisan contiennent l'outil choisi pour la maîtrise
d'historique. Le Voyageur possède un jeu sans en acquérir la maîtrise : avec le
lot A, renseigner `preparation.outilEquipementHistorique`, par exemple
`"JEU_DE_DES"`. Le lot B ne demande pas ce choix. Le champ est facultatif pour
les anciennes créations et les autres historiques.

Robuste ajoute 2 PV à la fiche de niveau 1 et à son maximum ; les valeurs
`baseHitPoints` du noyau restent les PV avant dons. Chanceux dispose d'une réserve
égale au bonus de maîtrise, récupérée au repos de longue durée. Bagarreur de taverne ajoute
la maîtrise des armes improvisées et le dé de dégâts à mains nues 1d4 (le moine
garde son dé supérieur). Les autres bénéfices conditionnels sont décrits dans
`mecanique.effets` et sont résolus par l'appelant, comme les bottes et les sorts.

### D&D — préparation progressive et parcours guidé

`PATCH /api/v1/character-creations/{id}/dnd/preparation` sauvegarde un brouillon,
y compris avant le choix de l'espèce ou des caractéristiques. La classe doit être
choisie. Les champs absents sont conservés, les objets sont fusionnés récursivement,
les listes sont remplacées et une valeur JSON `null` efface un champ. La version
courante reste obligatoire ; une version périmée retourne `409`.

```json
{
  "version": 2,
  "preparation": {
    "dons": [{"identifiant": "ATTAQUANT_SAUVAGE"}],
    "identite": {"passe": "Ancien soldat"}
  }
}
```

Une requête ultérieure peut ajouter `identite.age`, `capacites.styleCombat` ou
`sorts.grimoire` sans renvoyer les autres données. Pour retirer l'âge, envoyer
`"identite": {"age": null}`. Les collections absentes sont conservées ; une
liste vide permet de retirer une sélection. Les choix inconnus, les types erronés,
les champs inconnus et les choix non proposés par la classe sont refusés sans
modifier le brouillon. Une préparation complète envoyée avec la route historique
`PUT .../dnd/choices` reste soumise à une validation complète.

`nextStep` examine chaque étape séparément : don d'historique, outils,
équipement d'historique, espèce, héritage, taille, choix d'espèce, descriptions,
langues, caractéristiques, alignement, compétences et capacités de classe,
sorts, équipement de classe, âge, genre et nom. Les nombres dérivés sont renseignés
à partir des caractéristiques. `VERIFICATION_FINALE` signale une incohérence
restante entre des choix déjà renseignés. `dnd.elementsManquants` expose les
messages de validation de la préparation. Les textes descriptifs peuvent être
vides une fois explicitement renseignés.

Changer la classe efface les capacités, sorts et équipement de classe ; changer
l'historique efface ses dons et choix d'outils ; changer l'espèce efface son
héritage et ses compétences et conserve seulement une taille encore autorisée.
Les compétences de classe modifiées effacent les expertises ; un changement de
lot historique retire le choix d'objet supplémentaire. Les décisions
indépendantes, notamment les descriptions, sont conservées.

La finalisation reste stricte : un brouillon incomplet est sauvegardable mais
`POST .../dnd/finalize` le refuse. Une création finalisée est clôturée.

### Sorts en français

Les 84 sorts du catalogue exposent `identifiant` et `nom` en français :
`LUMIERE` / « Lumière », `ARMURE_DU_MAGE` / « Armure du mage »,
`APPEL_DE_FAMILIER` / « Appel de familier ». Les listes des sorts préparés,
grimoires et choix de dons utilisent ces identifiants français. Le nom est destiné
à l'affichage. Les classes, niveaux, listes et rituels restent identiques.

Les sauvegardes antérieures, sans version ou en versions 2 à 5, sont converties
à la lecture. Les nouvelles portent `versionIdentifiants: 6`. Les conversions
ciblent chaque catégorie de référence séparément ; les textes du personnage restent intacts.
La propriété Légère utilise `LEGERE`, tandis que le sort Lumière utilise `LUMIERE`. Les clients de l'API envoient désormais
les identifiants français.


### Langues, alignements, ordres et styles de combat

Le guide expose `dnd.finalisation.nomsLangues`, `nomsAlignements`, `nomsOrdres`
et `nomsStylesCombat`. Les clés servent aux choix, les valeurs à l'affichage.
Exemples : `ELFIQUE`, `NAIN`, `LANGUE_MULTIVERSELLE_DES_SIGNES`, `NEUTRE_BON`,
`PROTECTEUR`, `GARDIEN`, `TIR_A_L_ARC`, `COMBAT_A_DEUX_ARMES`.
Les anciens identifiants des sauvegardes sont convertis à la lecture, sans
modifier les récits du joueur ni les identifiants des espèces (`ORC`, etc.).

### Méthodes de caractéristiques D&D

`PUT /api/v1/character-creations/{id}/attributes` accepte dans `dnd` :

- `methode: "TABLEAU_STANDARD"` (défaut conservé) : valeurs 15, 14, 13, 12, 10, 8.
- `methode: "ACHAT_DE_POINTS"` : six scores entre 8 et 15 avant bonus, coût total
  inférieur ou égal à 27. Coûts : 8→0, 9→1, 10→2, 11→3, 12→4, 13→5, 14→7, 15→9.
- `methode: "TIRAGE_AUX_DES"` : six groupes de quatre d6 générés par le serveur,
  dont on garde les trois meilleurs dés, puis on répartit les six sommes.

Les méthodes et coûts sont publiés dans `dnd.methodesCaracteristiques` et
`dnd.coutsCaracteristiques`. `scores` et `bonuses` gardent leur format actuel ;
les bonus doivent toujours correspondre à l'historique.

Dans l’intégration carnet-aventure, le carnet produit les dés. Envoyer directement
les six groupes de quatre d6 dans `dnd.tirages`, avec `methode: "TIRAGE_AUX_DES"`,
`scores` et `bonuses`, à l’action `set-attributes` (`PUT /api/v1/character-creations/{id}/attributes`).
Le gestionnaire valide le format des dés et la répartition de leurs six résultats,
puis sauvegarde le tout ; aucun appel préalable à un générateur du gestionnaire
n’est nécessaire.

La route historique de génération reste disponible pour compatibilité :
`POST /api/v1/character-creations/{id}/dnd/ability-rolls`
avec `{"version": 3}`. La réponse contient les six groupes dans
`dnd.donnees.tiragesCaracteristiques`. Ils sont sauvegardés immédiatement.
Envoyer ces mêmes groupes dans `dnd.tirages` avec les `scores` répartis et la
méthode `TIRAGE_AUX_DES`. Un tirage inventé ou périmé est refusé. Un nouveau POST
remplace le tirage précédent et efface les caractéristiques attribuées ; les
autres choix de préparation sont conservés. Une version périmée donne 409.

### Achat d'équipement D&D

Le guide publie `dnd.finalisation.equipementAchetable` : identifiant, nom français,
catégorie, prix du lot en cuivre et `quantiteParLot`. Il couvre les armes du
catalogue, les douze armures, le bouclier, les outils, les focaliseurs et le
matériel d'aventure courant. Les objets magiques, montures, véhicules et armes
à feu ne font pas partie de ce catalogue d'achat. Les sacs d'équipement restent
une entrée d'inventaire regroupée.

```http
PATCH /api/v1/character-creations/{id}/dnd/preparation
Content-Type: application/json

{
  "version": 12,
  "preparation": {
    "equipementClasse": "C",
    "armurePortee": "COTTE_DE_MAILLES",
    "achats": [
      {"identifiant": "COTTE_DE_MAILLES", "quantite": 1},
      {"identifiant": "DAGUE", "quantite": 2},
      {"identifiant": "FLECHES", "quantite": 2}
    ]
  }
}
```

La lettre du lot dépend de la classe (le Guerrier propose l'or avec `C`).
La quantité désigne des lots : deux lots de flèches ajoutent 40 flèches.
Le budget cumule l'or restant des lots de classe et d'historique. Il est donc
possible d'acheter du matériel aussi avec l'or résiduel d'un lot prééquipé.
`dnd.achats` donne `budgetCuivre`, `depensesCuivre`, `soldeCuivre`,
`reductionPourcent` et les lignes chiffrées. Le budget et le solde restent absents
jusqu'au choix des deux lots ; un panier peut déjà être enregistré auparavant.

La réduction de 20 % du Façonneur est appliquée au matériel non magique ; chaque
ligne est arrondie à la pièce de cuivre supérieure. Un achat inconnu, une
quantité non positive, un doublon, un prix envoyé par le client ou un dépassement
de budget est refusé (422). Remplacer `achats` recalcule tout le panier depuis
le budget initial ; `[]` ou `null` le vide. Il n'y a pas de double débit lors
d'une sauvegarde répétée. Si un changement ultérieur de classe ou d'historique
réduit le budget, le panier est conservé et doit être ajusté avant finalisation.
Les armes achetées alimentent automatiquement les profils d'attaque ; les
armures et boucliers possédés peuvent être équipés dans la même sauvegarde.
La finalisation fige l'inventaire, les lignes de prix et le solde exact.


### Francisation complète du vocabulaire D&D

Les capacités de classe, invocations occultes, traits d'espèce, héritages,
ressources, propriétés d'armes, types de dégâts, états et tailles sont en français.
Les noms de classes et d'espèces restent disponibles dans leurs définitions ;
leurs identifiants techniques (`FIGHTER`, `ELF`, etc.) sont conservés.

Le guide fournit dans `dnd.finalisation` les dictionnaires d'affichage :
`nomsCapacites`, `nomsProprietesArmes`, `nomsTypesDegats`, `nomsEtats`,
`nomsTailles`, `nomsTypesCreature`, `nomsActions` et `nomsRessources`.
Chaque effet et chaque source de magie expose également son `nom` français.
Exemples d'identifiants actuels :

- Capacités : `SECOND_SOUFFLE`, `INSPIRATION_BARDIQUE`, `ATTAQUE_SOURNOISE`,
  `INCANTATION`, `MANIFESTATIONS_OCCULTES`, `VISION_DANS_LE_NOIR`.
- Invocations : `ARMURE_D_OMBRES`, `ESPRIT_OCCULTE`, `PACTE_DE_LA_LAME`,
  `PACTE_DE_LA_CHAINE`, `PACTE_DU_GRIMOIRE`.
- Héritages : `HAUT_ELFE`, `ELFE_SYLVESTRE`, `GNOME_DES_FORETS`,
  `GNOME_DES_ROCHES`, `NOIR`, `AIRAIN`, `TEMPETE`, `CHTONIEN`.
- Combat : `CONTONDANTS`, `PERFORANTS`, `TRANCHANTS`, `FEU`, `FOUDRE`,
  `NECROTIQUES`, `LEGERE`, `LOURDE`, `DEUX_MAINS`, `POLYVALENTE`.
- Tailles et états : `PETITE`, `MOYENNE`, `HUMANOIDE`, `CHARME`, `EFFRAYE`,
  `EMPOISONNE`.
- Ressources : `EMPLACEMENTS_DE_SORTS`, `EMPLACEMENTS_DE_PACTE`, `DES_DE_VIE`.
  Les sources de magie d'espèce utilisent le préfixe `MAGIE_ESPECE_`, par exemple
  `MAGIE_ESPECE_ELF`.

Le format de sauvegarde `6` convertit les versions antérieures à la lecture.
Les références et les clés de réserves sont converties selon leur rôle ;
les noms et récits du joueur, les descriptions d'effets déjà sauvegardées et
les identifiants des extensions ne sont pas remplacés globalement.
Les nouveaux choix API doivent utiliser les identifiants français publiés par
le guide. Les routes et clés du protocole JSON existant restent compatibles.


### Catalogue d'équipement Anneau Unique et contrôles côté serveur

`GET /api/v1/rule-systems/THE_ONE_RING_2E` expose `oneRing.equipmentCatalog`.
Chaque article porte son identifiant, nom français, catégorie, niveau de vie
minimal et ses valeurs. Il comprend les quinze armes ordinaires, quatre armures,
le casque et trois boucliers. Les armes polyvalentes conservent aussi
`blessureDeuxMains` ; une récompense affectant la Blessure s'applique aux deux modes.
Les armes de bagarre ont une compétence absente ou nulle et la qualité `BAGARRE` ; elles se
rapportent à la meilleure compétence de combat, avec la pénalité de bagarre.
Le catalogue contient l'équipement ordinaire ; les récompenses ne sont appliquées
qu'une fois lors de la finalisation.

```http
PUT /api/v1/character-creations/{id}/one-ring/preparation
Content-Type: application/json

{
  "version": 9,
  "equipement": {
    "selection": {
      "armes": ["ARC", "EPEE_COURTE"],
      "armure": "CHEMISE_DE_MAILLES",
      "casque": "CASQUE",
      "bouclier": "BOUCLIER"
    },
    "objetsUtiles": ["Corde et grappin", "Pipe de qualité"]
  }
}
```

Les pièces non prises sont absentes ou nulles. Le nombre d'objets utiles dépend
du niveau de vie. Leurs descriptions restent libres ; elles ne permettent pas
d'envoyer des bonus numériques. La chemise de mailles et le bouclier demandent
au moins un niveau de vie Courant ; la cotte de mailles et le grand bouclier
Prospère. Les autres pièces du catalogue ne demandent pas de seuil supérieur.
Le serveur refuse les identifiants inconnus, les armes non entraînées, les
sélections en double et les restrictions culturelles violées (422).
L'ancien champ `combat` doit correspondre exactement aux valeurs ordinaires du
catalogue, sans récompense préappliquée. Il est exclusif de `selection`.

### Montures et langues supplémentaires Anneau Unique

Ces choix sont facultatifs, modifiables indépendamment et sauvegardés avec le
contrôle de version habituel. Envoyer une seule décision par requête :

```json
{"version": 10, "monture": {"type": "PONEY", "nom": "Pompon"}}
```

`type` vaut `PONEY`, `CHEVAL` ou `AUCUNE` (sans nom dans ce dernier cas).
Le serveur calcule la Vigueur : aucune monture pour Pauvre ou Frugal ; 1 pour
Courant, 2 pour Prospère, 3 pour Riche ou Très riche. La capacité de transport
de trésor est de 10 points de charge. Le nom est facultatif. Le guide expose
`mountTypes` et `mountVigour`. La monture représente la contribution du héros au
cheptel commun ; sa propriété et son utilisation ne sont pas exclusives au héros.
`oneRing.monture` expose le résultat calculé avant finalisation ; la fiche finale
conserve `monture`. La classe de domaine `Compagnie` peut regrouper ces montures.

```json
{"version": 11, "langues": {"langues": ["SINDARIN", "QUENYA"]}}
```

Le guide `optionalLanguages` donne les identifiants et noms disponibles.
La liste remplace les langues supplémentaires ; `[]` les retire. Les langues
culturelles restent acquises et ne doivent pas être répétées. Les identifiants
inconnus sont refusés. Cette option représente un choix narratif de la table,
sans quota ni dépense d'expérience automatique. `oneRing.languesConnues` donne
l'union des langues culturelles et supplémentaires ; la fiche finale conserve
cet ensemble dans `langues`.

### Libellés français Anneau Unique

Les avantages culturels, particularités, types d'ennemis et voies d'Ombre sont en
français. Les identifiants de cultures, vocations, vertus et récompenses restent
stables. Le guide publie `nomsVocations`, `nomsVertus`, `nomsRecompenses`,
`voiesOmbre`, `nomsCompetences`, `nomsQualites`, `nomsNiveauxDeVie`,
`nomsCultures`, `nomsAvantagesCulturels` et la liste `ennemisChampion`.
Exemples : `WARDEN` → « Protecteur », `CONFIDENCE` → « Assurance »,
`KEEN` → « Acéré ».

Les nouvelles sauvegardes portent `versionLibelles: 1`. Les anciennes sont
converties à la lecture par catégorie de champ, sans modifier noms, histoire,
objets utiles narratifs ni valeurs d'équipement acquises. Les anciennes fiches
conservent leurs effets et valeurs ; les nouveaux choix d'équipement passent
par les contrôles du catalogue. Aucune migration SQL n'est nécessaire.


## Parcours D&D version 2 et origines atomiques

Les guides D&D exposent `workflowVersion: 2`. `steps` est la source de l’ordre et
des sous-étapes ; `nextStep` est déterminé par le domaine, y compris pour les
brouillons existants. `fields` contient les chemins des champs éditables d’une
sous-étape utilisant une route commune. Les actions regroupées ont un schéma
complet et publient `x-sections` : `id`, `title`, `fields`, `facts` (libellé et
valeurs des acquis). Les clients présentent ces métadonnées sans fabriquer des
étapes intermédiaires ni recalculer leur complétude.

- `PUT /api/v1/character-creations/{id}/dnd/origin-proficiencies`
  (`choose-origin-proficiencies`, étape `MAITRISES_ORIGINES`) : corps `version`,
  `competencesClasse: {competences: [...]}` et `preparation`, limitée à `dons` et
  `capacites.{outilsClasse,outilsHistorique,expertises}`. Les acquis sont combinés
  puis validés avant toute mutation. Le don d’historique, les quotas, l’absence
  de doublons et les expertises sont vérifiés dans le domaine.
- `PUT /api/v1/character-creations/{id}/dnd/starting-equipment`
  (`choose-starting-equipment`, étape `EQUIPEMENT_ORIGINES`) : corps `version`,
  `equipementHistorique: {option: "A"}` et `preparation`, limitée à
  `equipementClasse`, `outilEquipementClasse`, `outilEquipementHistorique`.
  Les deux lots et les éventuels outils sont validés ensemble avant persistance.

Une réussite augmente la version une seule fois. Un refus 422 laisse la création
et sa version inchangées ; une version périmée renvoie 409. Les champs étrangers
à chaque groupe sont refusés. Les anciennes routes individuelles restent
compatibles mais n’apparaissent plus comme sous-étapes autonomes du guide.
Les dés restent produits par le carnet et sont transmis lors de la répartition
des caractéristiques, conformément au contrat existant.


### Anneau Unique — parcours publié, version 2

Le guide de l’Anneau Unique publie aussi `workflowVersion: 2`. Les cinq groupes
`ORIGINES_AU`, `TALENTS_AU`, `EQUIPEMENT_AU`, `ATOUTS_AU` et `FINAL_AU` sont fournis
par le service, avec leurs sous-étapes, libellés courts, descriptions et actions.
`VOCATION` choisit la vocation ; `APTITUDES_VOCATION` renseigne ses compétences
favorites et, pour le Champion, son ennemi juré. Le nom est repris de la création ;
`NOM_AGE` ne demande que l’âge. `FINALISER` publie l’action de finalisation et
est indiqué par `nextStep` lorsque les choix obligatoires sont complets.

Le guide contextualisé (`links.guide`) contient `summary`, une liste de couples
`titre` / `valeur` : culture, vocation, niveau de vie, avantage culturel,
attributs, seuils et valeurs dérivées déjà calculés. `available` indique les
actions pertinentes au regard des choix sauvegardés (bonus culturel, monture,
équipement, récompense, etc.). Le client utilise ce guide après chaque mutation.

Les schémas des actions publient leurs listes filtrées, titres et contraintes :
profils culturels, compétences, particularités, ennemis jurés, armes et protections
accessibles, objets utiles, expérience, vertus et récompenses. Le domaine reste
l’autorité de validation. Les données de présentation supplémentaires sont :

- `x-initial-values` : corps initial de saisie, sans écraser les nouveaux choix
  par les anciennes valeurs lors de l’envoi ; `defaults` porte toujours la version.
- `x-variants` : liste ordonnée `{path, value, schema}`. Lorsque le chemin pointé
  dans la saisie est égal à `value`, fusionner récursivement `schema` au schéma
  de base ; les tableaux et scalaires remplacent leur valeur précédente. Repartir
  du schéma de base à chaque changement. Cela décrit les combats distincts,
  les choix conditionnels de vertus et les cibles de récompenses.
- `x-hidden-value` : valeur à envoyer pour un champ masqué (`[]` ou `null`) afin
  de retirer les anciens choix devenus sans objet.
- `x-budget` : `{path, total, title, costs}` ; `costs` donne, pour chaque champ et
  valeur sélectionnable, le coût à additionner. Le client affiche le total et
  contrôle l’égalité avec le budget publié, sans recalculer les règles de coûts.

Les anciens corps, routes et sauvegardes restent acceptés. Aucun changement de
base ni migration des personnages n’est nécessaire. Les clients utilisant le
guide doivent suivre la hiérarchie et les actions publiées plutôt qu’un ordre
ou des identifiants de sous-étapes codés en dur.

## Administration des règles et des systèmes configurables

Ces ressources sont destinées à l'application autonome, pas au relais du carnet.
Le déploiement Compose actuel est limité à localhost. L'API ne met pas en place
une nouvelle authentification : si le service est exposé sur le réseau, protéger
`/api/v1/admin/**` par les autorisations du déploiement avant de l'exposer.
La découverte publique `GET /api/v1/rule-systems` reste inchangée : même un
système configurable publié n'est pas encore sélectionnable tant que son
parcours de création générique n'est pas livré.

Toutes les routes ci-dessous sont relatives à `/api/v1/admin`.

| Méthode et route | Résultat |
| --- | --- |
| GET `/rule-types` | Capacités paramétrables (type, catégorie, paramètres obligatoires). |
| GET `/rules` | Liste des règles modifiables du catalogue. |
| GET `/rules/{id}` | Règle et version technique. |
| GET `/rules/{id}/references` | Identifiants des systèmes dont le brouillon référence la règle (archives incluses). |
| POST `/rules` | Création ; 201 et Location. |
| PUT `/rules/{id}` | Remplacement du nom et de la définition ; 200. |
| DELETE `/rules/{id}?version=0` | Suppression si non référencée ; 204. |
| GET `/rule-systems` | Historique en lecture seule et systèmes configurables. |
| GET `/rule-systems/{id}` | Configuration de travail, statut et versions. |
| POST `/rule-systems` | Création ; 201 et Location. |
| PUT `/rule-systems/{id}` | Remplacement de la configuration de travail ; 200. |
| POST `/rule-systems/{id}/publish` | Publication d'un instantané ; 201 et Location. |
| GET `/rule-systems/{id}/versions/{number}` | Instantané autonome publié, même en cas d'archive. |
| POST `/rule-systems/{id}/archive` | Archivage ; 200. |

### Règles

Les types disponibles sont fournis par `GET /rule-types`. Tous les paramètres
décrits sont obligatoires et sont des entiers signés de 32 bits. Les définitions
des paramètres exposent `minimum`, `maximum` ou `allowedValues`. Le serveur
contrôle également les relations entre paramètres (par exemple `keep <= quantity`).
Les identifiants de règle acceptés à la création sont des chaînes de 1 à 255
caractères alphanumériques, tirets ou underscores, commençant par une lettre
ou un chiffre. Un identifiant supprimé après mise en place de cette API
reste réservé pour éviter qu'une requête périmée vise une nouvelle règle
avec le même identifiant et la même version technique.

| Type | Catégorie | Paramètres |
| --- | --- | --- |
| FIXED_VALUE | CREATION | value |
| GENERATE_DICE | CREATION | faces, quantity, keep |
| ROLL_UNDER | SKILL_TEST | faces |
| ROLL_AGAINST_DIFFICULTY | ATTRIBUTE_TEST | faces, defaultDifficulty |

Exemple de création (`POST /rules`) :

```json
{
  "id": "GEN",
  "name": "4D6, trois meilleurs",
  "type": "GENERATE_DICE",
  "parameters": {"faces": 6, "quantity": 4, "keep": 3}
}
```

La réponse ajoute `category` et `version: 0`. Pour modifier cette règle,
envoyer le même corps sans `id`, avec la version technique courante
(`"version": 0`). Les paramètres inconnus, manquants ou non entiers sont
refusés ; aucun script ou expression libre n'est accepté. Les règles Java
historiques ne sont pas modifiables via ce catalogue. Un instantané publié
contient les règles utilisées mais pas leur ancienne version technique.

### Systèmes

Exemple de création (`POST /rule-systems`), après création des règles GEN,
D20, FIXE et D100 dans le catalogue :

```json
{
  "id": "DEMO",
  "name": "Système de démonstration",
  "attributes": [
    {"id": "FORCE", "label": "Force", "minimum": 3, "maximum": 18,
     "creationRule": "GEN", "testRule": "D20"}
  ],
  "skills": [
    {"id": "EXPLORATION", "label": "Exploration", "minimum": 0, "maximum": 100,
     "creationRule": "FIXE", "testRule": "D100"}
  ]
}
```

Les tableaux peuvent être vides et les associations peuvent être absentes
ou nulles dans un brouillon ; une référence renseignée doit exister au
catalogue. Les deux bornes sont obligatoires pour tout champ. La cohérence
des types et des bornes de génération est également vérifiée à la publication.
Les identifiants de système sont immuables et respectent
`[A-Z][A-Z0-9_]{0,31}`.

La réponse ajoute `readOnly: false`, `status: "DRAFT"`, `version: 0`
(révision technique), `publishedVersion: 0` (aucun instantané). Pour
modifier la configuration de travail, envoyer le même corps sans `id`
avec la version technique courante. `PUBLISHED` signifie qu'au moins une
version existe, pas que le brouillon est identique à la publication.
`ARCHIVED` interdit l'édition et les nouvelles publications ; l'historique
reste lisible. Les systèmes historiques (`HISTORICAL`, `readOnly: true`)
n'ont pas de brouillon ni de numéro de publication configurable.

Pour publier ou archiver, envoyer uniquement `{"version": 0}` en remplaçant
0 par la révision technique courante. La publication renvoie un instantané
`{number, id, name, attributes, skills, rules}` et un Location vers sa
lecture. Relire le système après publication pour récupérer sa nouvelle
révision technique. Une sauvegarde de brouillon ou une modification du
catalogue ne crée pas de version publiée. Une règle référencée par un
brouillon, y compris d'un système archivé, ne peut être supprimée ; les
instantanés ne bloquent pas la suppression.

### Erreurs

Format ProblemDetail existant : 400 (`INVALID_REQUEST`) pour JSON ou
types mal formés, 404 (`CONFIGURATION_NOT_FOUND`) pour une ressource
configurable absente, 409 (`VERSION_CONFLICT`) pour une révision technique
périmée, 422 (`RULE_VIOLATION`) pour une violation du domaine, une version
absente ou une opération interdite. En cas de 409, relire la ressource et
faire réconcilier la saisie par l'utilisateur, sans écrasement automatique.
