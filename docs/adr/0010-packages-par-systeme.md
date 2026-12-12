# ADR-0010 — Packages par système

- Statut : Accepté
- Date : 2026-12-11
- Amende : [ADR-0008](0008-fiches-polymorphes-et-fabriques.md) et [ADR-0009](0009-systemes-par-implementations.md)

## Contexte

Les classes des deux jeux partageaient les packages communs de chaque couche.
L'utilisateur souhaite regrouper les classes dédiées à chaque système.

## Décision

Conserver les modules et les dépendances de l'architecture hexagonale, puis créer
les sous-packages `dd52` et `anneauuniquev2` dans chaque couche concernée :

| Package parent | Types regroupés par système |
| --- | --- |
| `fr.gestionpersonnage.domain` | Règles, fiche, descripteur du système et fabrique |
| `fr.gestionpersonnage.application` | Fournisseur du guide de création |
| `fr.gestionpersonnage.adapter.in.rest` | DTO d'origine, de caractéristiques, de calculs et de réponse propres au jeu |
| `fr.gestionpersonnage.adapter.out.persistence` | Codec de fiche JDBC |

Les interfaces, métadonnées, registres, services et adaptateurs communs restent
dans leurs packages parents. Bootstrap importe les implémentations des deux jeux
pour les assembler. Les DTO spécifiques sont extraits de `DtoPersonnages` ; leurs
méthodes de conversion utilisées depuis le package parent sont publiques.

`ChoixPersonnage` devient une interface ouverte, comme `FichePersonnage` et
`Systeme`. Dans un module Java non nommé, une interface scellée ne peut autoriser
des implémentations dans des packages différents. Introduire JPMS uniquement pour
conserver ce scellement ajouterait une configuration sans rapport avec le besoin.
Les signatures des fiches et codecs conservent leurs types propres à chaque jeu.
La conversion REST rejette explicitement les types de fiches non pris en charge.

## Alternatives considérées

- Déplacer uniquement les classes du domaine : laisserait les guides, DTO et codecs
  des deux jeux mélangés dans les couches techniques.
- Regrouper toutes les couches dans un module par jeu : modifierait le découpage
  Maven et les dépendances au-delà de la réorganisation demandée.

## Conséquences

- Chaque système dispose d'un emplacement identifiable dans chaque couche.
- Les imports et liens documentaires suivent les nouveaux chemins.
- Les contrats Java de fiche et de choix sont ouverts ; les nouveaux jeux doivent
  fournir leurs implémentations, leur assemblage et leurs conversions externes.
- Les identifiants des systèmes, propriétés JSON, routes et données SQL sont
  conservés. Les noms de classes Java ne sont pas enregistrés en base.

## Vérification

La commande `mvn clean verify` couvre la compilation de tous les modules, les
calculs, les fabriques et registres, les parcours HTTP et la relecture JDBC/H2.

La décision [ADR-0011](0011-fournisseurs-systemes-singletons.md) remplace les descripteurs
par des records `Systeme` fournis par un singleton propre à chaque jeu.

La décision [ADR-0012](0012-creation-et-fiche-personnage.md) réserve la fiche au résultat
complet prêt à jouer et déplace les brouillons et étapes dans `CreationPersonnage`.

La décision [ADR-0014](0014-packages-dedies-creation.md) isole les types de création dans
des sous-packages `creation` au sein de chaque couche et de chaque système.
