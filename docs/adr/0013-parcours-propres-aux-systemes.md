# ADR-0013 — Parcours de création propres aux systèmes

- Statut : Accepté
- Date : 2026-12-11
- Amende : [ADR-0012](0012-creation-et-fiche-personnage.md)

## Contexte

Les étapes communes `ORIGIN`, `ATTRIBUTES`, `REVIEW` et `TO_BE_COMPLETED` imposaient
un même parcours aux deux jeux. Le choix de classe était associé aux origines D&D,
et le choix de vocation était requis avant les attributs de l'Anneau Unique.
Le nom était aussi obligatoire dès le démarrage. L'utilisateur fournit deux
parcours distincts, avec leurs sous-étapes et leur ordre métier.

## Décision

Introduire le contrat descriptif `EtapeCreation` sans liste globale de valeurs.
Chaque jeu définit son enum dans son package : `EtapeCreationDD52` et
`EtapeCreation`. Chaque étape possède un identifiant local au système,
un libellé, des sous-étapes ordonnées et l'indication de sa prise en charge.

Le parcours D&D comporte cinq étapes principales :

1. **Classe** : niveau 1 et 0 expérience, formations en armures.
2. **Origines** : historique, puis don, maîtrises, équipement, espèce, passé et
   présent, langues.
3. **Caractéristiques** : génération, attribution, ajustement, modificateurs,
   apparence et personnalité.
4. **Alignement** : choix de l'alignement et affinage de la personnalité.
5. **Finalisation** : aptitudes de classe, sauvegardes, bonus de compétences,
   Perception passive, PV, dés de vie, initiative, CA, armes, genre et nom.

Le parcours Anneau Unique comporte douze étapes principales :

1. Culture.
2. Avantage culturel.
3. Attributs par profil proposé ou dé de maîtrise.
4. SR de Corps, Cœur et Esprit.
5. Caractéristiques dérivées.
6. Rangs de compétences.
7. Particularités.
8. Nom et âge.
9. Vocation.
10. Dépense des points d'expérience acquise.
11. Équipement de départ.
12. Vaillance et Sagesse initiales, puis récompense et vertu de départ.

`nextStep()` retourne une étape du jeu, la première action non renseignée dans
l'ordre du parcours. Les groupes servent à organiser les sous-étapes ; sélectionner
une classe renseigne son choix, mais ne remplit pas ses formations en armures.
Une action non implémentée reste manquante même si le noyau est validé. Ainsi,
les créations actuelles restent inachevées sans étape de fin fictive.

Les guides applicatifs réutilisent ces définitions du domaine. REST expose `steps`
comme des objets `id`, `label`, `implemented`, `substeps`. Un groupe est entièrement
implémenté si son action et toutes ses sous-étapes le sont ; ses sous-étapes peuvent
être disponibles individuellement. `nextStep` contient leur identifiant texte.
Les clients doivent remplacer l'ancienne liste de textes et les identifiants génériques.

## Actions disponibles et sauvegarde

- D&D : choisir séparément classe, historique et espèce. Le niveau 1 et les
  0 points d'expérience sont fixes. Changer de classe remet à zéro les origines et
  caractéristiques ; changer d'historique ou d'espèce efface les caractéristiques.
- Anneau Unique : choisir la culture, déterminer les attributs et calculer SR et
  valeurs dérivées avant de choisir la vocation. Changer la vocation conserve les
  attributs ; changer de culture remet à zéro les attributs et la vocation.
- Le nom est facultatif au démarrage et peut être renseigné ensuite. Un nom absent
  est représenté par une chaîne vide ; la commande de renommage exige un nom non vide.
- La route groupée `origin` reste disponible, avec ses validations d'origine complète.
  Les nouvelles routes sont documentées dans le [contrat REST](../api.md).
- Les actions disponibles peuvent être enregistrées même si une action précédente
  reste à implémenter. `nextStep` conserve l'indication de ce manque.

Le format des choix conserve `origin`, `abilities` et `attributeSet`. Les origines
peuvent désormais être partielles dans une création en cours. Les validations de
reconstruction interdisent toujours des caractéristiques D&D avant la sélection complète des origines,
des attributs culturels sans culture et un noyau validé sans ses données obligatoires.
Les anciennes sauvegardes restent lisibles ; aucune migration SQL supplémentaire
n'est nécessaire.

## Limites

Cette décision modélise les parcours demandés. Les éléments suivants restent à implémenter : formations en armures, dons, maîtrises, équipement,
langues, personnalité, alignement, avantages culturels, particularités, âge,
expérience acquise, récompenses et vertus. Seuls le tableau standard D&D et les
profils d'attributs culturels proposés sont actuellement utilisables ; le lancer
du dé de maîtrise reste à développer. Les PV, initiative et CA déjà calculés
sont des aperçus de base, sans toutes les capacités et équipements : ils ne
remplissent pas les étapes de finalisation correspondantes.

## Alternatives considérées

- Ajouter les étapes des deux jeux dans une enum commune : conserverait une liste
  centrale à modifier pour chaque système et mélangerait leurs parcours.
- Décrire les étapes uniquement dans les guides : laisserait les créations calculer
  leur progression avec une autre définition et un risque de divergence.
- Ignorer les étapes non implémentées : pourrait présenter une création incomplète
  comme finalisée ou faire disparaître les premiers choix métier manquants.

## Vérification

Les tests vérifient l'ordre et la hiérarchie des deux parcours, leur exposition REST,
les choix séparés et leur reprise JDBC, les calculs culturels avant la vocation,
les dépendances et invalidations, l'absence de nom initial, les erreurs de système
et de version, et la conservation des étapes manquantes après validation du noyau.

## Mise en œuvre

- [Contrat descriptif](../../personnage-domain/src/main/java/fr/gestionpersonnage/domain/creation/EtapeCreation.java).
- [Parcours D&D](../../personnage-domain/src/main/java/fr/gestionpersonnage/domain/dnd52/creation/EtapeCreationDD52.java).
- [Parcours Anneau Unique](../../personnage-domain/src/main/java/fr/gestionpersonnage/domain/anneauunique2/creation/EtapeCreation.java).
- [Tests des parcours](../../personnage-domain/src/test/java/fr/gestionpersonnage/domain/creation/TestParcoursCreation.java).
