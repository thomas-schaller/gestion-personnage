# ADR-0004 — Création guidée et règles propres à chaque système

- Statut : Accepté
- Date : 2026-12-11

## Contexte

L'application doit prendre en charge l'Anneau Unique deuxième édition et D&D
dans sa révision 2024, avec le SRD 5.2 comme référence D&D retenue.
Le besoin porte sur une création guidée avec calculs automatiques, ainsi que sur
la modification des fiches. Une simple saisie de valeurs calculées par le joueur
ne couvre pas ce besoin.

## Décision

Prévoir un parcours de création propre à chaque système, exposé par les cas
d'usage de l'application et accessible via REST. Le serveur détermine les choix
disponibles, valide leurs prérequis et calcule les valeurs dérivées.
La modification d'un choix entraîne la réévaluation des contraintes et des
calculs concernés.

Séparer les modèles et les règles de chaque jeu dans le domaine. Partager les
éléments communs lorsqu'ils ont le même sens métier ; ne pas imposer aux deux
jeux un modèle unique de caractéristiques, de compétences ou de progression.
Chaque fiche identifie explicitement son système et son édition de règles.
Les adaptateurs REST et de persistance n'implémentent pas de calcul métier.

## Alternatives considérées

- Fiches avec saisie libre et validations de base uniquement : ne satisfait pas
  le choix explicite de création guidée et de calculs automatiques.
- Fiche générique constituée de champs arbitraires : ne suffit pas à exprimer
  les prérequis, invariants et calculs propres à chaque jeu.
- Calculs confiés uniquement à un futur client web : les clients REST pourraient
  alors enregistrer des valeurs incohérentes et devraient reproduire les règles.

## Conséquences

- Les clients peuvent s'appuyer sur les mêmes validations et calculs serveur.
- Chaque système exige ses propres cas de test, notamment lors des modifications
  qui invalident un choix précédent.
- Le périmètre est plus important que celui d'un simple formulaire de saisie.
- Les parcours précis, les options de règles, les références détaillées et le
  comportement des brouillons devront être définis avant leur implémentation.
  Cet ADR ne tranche pas encore ces points ni le contrat REST détaillé.

## Mise en œuvre

Une première implémentation fournit le parcours, les calculs de caractéristiques et les
points d'entrée REST selon la décision [ADR-0006](0006-parcours-guide-initial.md).
Le catalogue des deux jeux reste partiel ; la validation porte explicitement sur
le noyau pris en charge, et non sur une fiche complète prête à jouer.

## Références

- [ADR-0001 — Architecture hexagonale](0001-architecture-hexagonale.md).
- [Périmètre du projet](../../README.md).
