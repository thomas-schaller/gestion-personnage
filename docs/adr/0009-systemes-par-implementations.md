# ADR-0009 — Systèmes par implémentations

- Statut : Accepté
- Date : 2026-12-11
- Complète : [ADR-0008](0008-fiches-polymorphes-et-fabriques.md)

## Contexte

Une énumération `SystemeRegles` définissait la liste globale des systèmes autorisés.
Elle imposait des valeurs fermées aux fabriques, au catalogue et à la relecture SQL.
L'utilisateur demande sa suppression et une liste de systèmes implémentant une
interface, chaque implémentation donnant son nom.

## Décision

Supprimer l'énumération et introduire l'interface ouverte `Systeme` :

```java
public interface Systeme {
    String identifiant();
    String nom();
}
```

`SystemeDD52` et `SystemeAnneauUniqueV2` fournissent les descriptions des deux jeux.
L'identifiant est stable et distinct du nom lisible : les identifiants existants
`DND_2024` et `THE_ONE_RING_2E` sont conservés dans les requêtes et les lignes SQL.
Un changement de nom lisible n'implique donc pas de migration des fiches.

Bootstrap enregistre les implémentations comme beans `Systeme`. `RegistreSystemes`
reçoit leur liste et la conserve sans énumération ou liste prédéfinie. Le registre
valide l'unicité des identifiants et la présence des noms, expose la liste en lecture
seule et résout les identifiants reçus des adaptateurs. Les identifiants sont limités
à 32 caractères (`[A-Z][A-Z0-9_]{0,31}`), conformément à la colonne SQL existante.

Les registres des fabriques et des guides reçoivent leurs implémentations et
vérifient leur correspondance avec les systèmes enregistrés. Les guides sont fournis
par jeu ; leur sélection n'utilise plus de branchement sur un système énuméré.
L'adaptateur JDBC reçoit une liste de codecs typés, un par jeu, et sélectionne le
codec par identifiant pour encoder et reconstituer les fiches.

L'API convertit explicitement les systèmes en identifiants texte et ajoute le nom
lisible au catalogue. Elle ne sérialise pas les objets `Systeme` comme des enums
ou comme des objets JSON techniques. Les identifiants inconnus restent des erreurs
`400 INVALID_REQUEST` ; l'absence de système à la création reste une erreur métier.

## Alternatives considérées

- Remplacer le type énuméré par des constantes : conserverait une liste globale fermée.
- Utiliser exclusivement des chaînes dans le domaine : perdrait le contrat portant
  le nom et l'identité du système.
- Déduire la liste des seuls codecs ou fabriques : confondrait la description du
  système avec l'une de ses implémentations techniques.

## Conséquences

- Le catalogue correspond aux instances enregistrées, avec les noms donnés par
  leurs implémentations. Les registres peuvent recevoir zéro, un ou plusieurs systèmes.
- Un nouveau descripteur de système peut être enregistré sans modifier une enum.
  Pour rendre un nouveau jeu utilisable, il faut aussi développer sa fiche et ses
  règles, enregistrer sa fabrique, son guide et son codec, et adapter sa représentation REST.
  Les types scellés des fiches et des choix doivent déclarer les nouveaux sous-types.
- Une configuration avec identifiants dupliqués ou composants manquants échoue au
  démarrage ; un système non enregistré ne figure pas dans le catalogue.
- Les anciennes fiches restent lisibles avec les deux systèmes enregistrés actuels.
  Retirer un système du déploiement rend ses fiches indisponibles pour ce déploiement.

## Mise en œuvre

- [Interface Systeme](../../personnage-domain/src/main/java/fr/gestionpersonnage/domain/Systeme.java).
- [Système D&D](../../personnage-domain/src/main/java/fr/gestionpersonnage/domain/dnd52/FabriqueSystemeDD52e.java).
- [Système Anneau Unique](../../personnage-domain/src/main/java/fr/gestionpersonnage/domain/anneauunique2/FabriqueSysteme.java).
- [Registre des systèmes](../../personnage-application/src/main/java/fr/gestionpersonnage/application/RegistreSystemes.java).
- [Registre des guides](../../personnage-application/src/main/java/fr/gestionpersonnage/application/creation/RegistreGuidesCreation.java).
- [Codecs JDBC](../../personnage-persistence/src/main/java/fr/gestionpersonnage/adapter/out/persistence/creation/CodecCreationPersonnage.java).
- [Assemblage des listes](../../personnage-bootstrap/src/main/java/fr/gestionpersonnage/bootstrap/ConfigurationPersonnages.java).

Les tests vérifient les noms, l'ordre de la liste, un descripteur supplémentaire,
les configurations partielles ou invalides, le catalogue REST, les identifiants
inconnus et la relecture des anciennes fiches SQL/JSON.

La décision [ADR-0010](0010-packages-par-systeme.md) regroupe les implémentations dans des
sous-packages par système et ouvre les contrats de fiche et de choix ; les
mentions de types scellés ci-dessus décrivent la décision initiale.

La décision [ADR-0011](0011-fournisseurs-systemes-singletons.md) remplace les descripteurs
par des records `Systeme` fournis par un singleton propre à chaque jeu.

La décision [ADR-0012](0012-creation-et-fiche-personnage.md) réserve la fiche au résultat
complet prêt à jouer et déplace les brouillons et étapes dans `CreationPersonnage`.
