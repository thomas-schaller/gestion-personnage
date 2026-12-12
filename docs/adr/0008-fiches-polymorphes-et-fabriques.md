# ADR-0008 — Fiches polymorphes et fabriques

- Statut : Accepté
- Date : 2026-12-11
- Complète : [ADR-0006](0006-parcours-guide-initial.md) et [ADR-0007](0007-persistance-jdbc-et-concurrence.md)

## Contexte

La première implémentation utilisait un record `FichePersonnage` générique,
contenant un système et des choix de l'un des deux jeux. Le service applicatif
construisait les nouveaux choix et contrôlait leur correspondance avec le système.
L'utilisateur souhaite une interface de fiche et des implémentations par jeu,
avec un pattern de création adapté.

## Décision

Introduire l'interface scellée `FichePersonnage`, implémentée par deux agrégats
immuables : `FichePersonnageDD52` et `FichePersonnageAnneauUniqueV2`.
Le contrat commun couvre l'identité, les versions, les dates, le renommage, la
validation du noyau et la progression. Les choix ne sont pas exposés par un
mutateur générique dans ce contrat.

Chaque fiche conserve des choix de son jeu uniquement. Ses méthodes typées portent
les opérations de choix d'origine et de caractéristiques, ainsi que l'accès aux
calculs. Une fiche D&D ne peut pas recevoir un choix culturel Anneau Unique :
les signatures de ses méthodes et de son constructeur l'interdisent à la compilation.
Les métadonnées communes sont regroupées dans `MetadonneesFichePersonnage` et
partagées par composition. Les invariants restent vérifiés lors de toute reconstruction.

Utiliser Factory Method : `FabriqueFichePersonnage` définit la méthode de création,
et les deux fabriques concrètes retournent leur type de fiche. Elles créent un
brouillon valide, sans choix initiaux. `RegistreFabriquesFiches` sélectionne la
fabrique enregistrée pour le système demandé ; bootstrap injecte les fabriques.
La configuration refuse les doublons et les systèmes sans fabrique.

Le contrat de fabrique retourne `FichePersonnage`. Chaque implémentation déclare
son type concret en retour par covariance. Aucun paramètre de type sur la fabrique
n'est nécessaire pour obtenir ce comportement ; le registre manipule le contrat commun.

Le service applicatif conserve l'orchestration, la lecture, la sauvegarde et le
contrôle de version. Les commandes spécifiques sélectionnent le type de fiche
attendu, puis lui délèguent l'opération. Il ne construit plus les choix métier.

Les adaptateurs REST et JDBC effectuent la conversion de chaque type concret vers
sa représentation externe. JDBC reconstitue directement une fiche avec ses choix
et métadonnées historiques ; cette reconstitution ne passe pas par la création
d'un brouillon et n'incrémente pas sa version.

## Alternatives considérées

- Conserver la fiche générique : oblige à contrôler à l'exécution la cohérence
  entre le système déclaré et le type des choix, et disperse les opérations de jeu.
- Abstract Factory : adaptée à la création de plusieurs produits liés par système,
  par exemple une fiche, un équipement et un livre de sorts. Le besoin actuel
  porte sur un seul produit, la fiche ; Factory Method couvre ce besoin.
- Builder : utile lorsque la construction initiale possède beaucoup de paramètres
  ou un ordre de construction complexe. Ici les brouillons sont des objets valides,
  sauvegardés entre les étapes ; leurs transitions sont des opérations métier.
  Un builder conservé entre requêtes ne remplace pas ce cycle de vie persistant.
- Classe abstraite commune : possible, mais la composition des métadonnées évite
  d'imposer un héritage de stockage aux implémentations immuables.

## Conséquences

- Les opérations et choix propres à chaque jeu sont définis sur sa fiche.
- Les traitements communs utilisent l'interface et préservent le type concret.
- Les fabriques de création sont indépendantes de Spring et de la persistance.
- Un nouveau jeu exige une implémentation, une fabrique, une déclaration dans les
  types scellés et les systèmes, ainsi que ses conversions REST/JDBC et tests.
- Les conversions externes gardent des branchements explicites et exhaustifs ;
  les règles métier ne dépendent pas de ces branchements.
- Les routes, les propriétés JSON, les valeurs de types énumérés et le schéma SQL sont
  conservés. Les fiches existantes restent lisibles sans migration de données.

## Mise en œuvre

- [Contrat commun](../../personnage-domain/src/main/java/fr/gestionpersonnage/domain/creation/CreationPersonnage.java).
- [Fiche D&D](../../personnage-domain/src/main/java/fr/gestionpersonnage/domain/dnd52/creation/CreationPersonnageDD52.java).
- [Fiche Anneau Unique](../../personnage-domain/src/main/java/fr/gestionpersonnage/domain/anneauunique2/creation/CreationPersonnageAnneauUnique2.java).
- [Contrat des fabriques](../../personnage-domain/src/main/java/fr/gestionpersonnage/domain/creation/FabriqueCreationPersonnage.java).
- [Registre des fabriques](../../personnage-application/src/main/java/fr/gestionpersonnage/application/creation/RegistreFabriquesCreations.java).
- [Assemblage Spring](../../personnage-bootstrap/src/main/java/fr/gestionpersonnage/bootstrap/ConfigurationPersonnages.java).

Les tests couvrent les types créés, les transitions, la conservation de l'identité
et du type, l'invalidation des caractéristiques, les configurations de fabriques
et la relecture/modification des anciennes représentations JSON via JDBC et REST.

La décision [ADR-0009](0009-systemes-par-implementations.md) remplace l'énumération des systèmes
par une interface et une liste d'implémentations enregistrées. Les registres de
fabriques, de guides et de codecs utilisent désormais leurs identifiants stables.

La décision [ADR-0010](0010-packages-par-systeme.md) regroupe les implémentations dans des
sous-packages par système et ouvre les contrats de fiche et de choix ; les
mentions de types scellés ci-dessus décrivent la décision initiale.

La décision [ADR-0012](0012-creation-et-fiche-personnage.md) réserve la fiche au résultat
complet prêt à jouer et déplace les brouillons et étapes dans `CreationPersonnage`.
