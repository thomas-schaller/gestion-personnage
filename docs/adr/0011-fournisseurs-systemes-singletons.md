# ADR-0011 — Fournisseurs de systèmes singletons

- Statut : Accepté
- Date : 2026-12-11
- Amende : [ADR-0009](0009-systemes-par-implementations.md) et [ADR-0010](0010-packages-par-systeme.md)

## Contexte

`Systeme` est devenu un record immuable. Deux fabriques fournissaient chacune un
descripteur `static final`, mais pouvaient être instanciées librement. Plusieurs
consommateurs utilisaient encore les anciens types de systèmes supprimés.
Le besoin est un fournisseur singleton par jeu, retournant un même descripteur.

## Décision

Chaque fournisseur implémente `FabriqueSysteme` avec une enum à une seule valeur :

- `fr.gestionpersonnage.domain.dnd52.FabriqueSystemeDD52e.INSTANCE` ;
- `fr.gestionpersonnage.domain.anneauunique2.FabriqueSysteme.INSTANCE`.

Chaque instance possède un champ privé final `Systeme`, créé une fois et retourné
par `getSysteme()`. L'initialisation des enums est sûre entre threads et interdit
la construction par `new`. La sérialisation Java et la réflexion standard ne
créent pas d'autre instance de ces enums. La garantie vaut par chargeur de classes.

Les fiches, fabriques de fiches, guides, codecs JDBC et beans Spring utilisent
ces fournisseurs. Les beans Spring exposent directement les descripteurs partagés.
Le singleton du domaine ne dépend donc pas du cycle de vie d'un contexte Spring.

`Systeme` reste un record constructible pour décrire d'autres jeux. Le singleton
porte sur chaque fournisseur et son descripteur partagé ; il n'interdit pas de
construire ailleurs un record ayant les mêmes valeurs. La liste du catalogue reste
ouverte et ne dépend pas d'une enum globale des jeux.

## Alternatives considérées

- Conserver uniquement un champ `static final` public : partage le descripteur, mais
  laisse multiplier les instances du fournisseur.
- Utiliser uniquement des beans Spring singleton : garantit une instance par
  contexte, sans couvrir les accès depuis le domaine indépendant de Spring.
- Classe finale avec constructeur privé et instance statique : correcte pour ce
  besoin, mais le type énuméré exprime plus directement l'unicité sans gestion spécifique
  de la sérialisation.

## Vérification

Les tests comparent les références avec `assertSame` ou `isSameAs`, et vérifient
que le registre, les beans Spring, les fabriques, les fiches créées, les guides et
les codecs utilisent le descripteur de leur singleton. Ils vérifient aussi que les
deux jeux possèdent des descripteurs distincts. Les tests de registre continuent
de couvrir l'ajout d'un système et le refus des identifiants dupliqués.

La décision [ADR-0012](0012-creation-et-fiche-personnage.md) réserve la fiche au résultat
complet prêt à jouer et déplace les brouillons et étapes dans `CreationPersonnage`.
