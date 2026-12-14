# ADR-0023 — Parcours des origines publié et écritures atomiques

- Statut : Accepté
- Date : 2026-12-14
- Complète : ADR-0013 et ADR-0020

## Contexte

Le carnet avait regroupé les maîtrises et équipements dans son interface, tout
en conservant les anciennes étapes du gestionnaire. Deux parcours étaient donc
maintenus et plusieurs requêtes étaient nécessaires pour enregistrer un groupe,
avec un risque de résultat partiel si la seconde était refusée.

## Décision

Gestion-personnage définit les étapes `MAITRISES_ORIGINES` puis
`EQUIPEMENT_ORIGINES` avant le choix de l’espèce. Le domaine vérifie leur
complétude et expose directement la prochaine étape. L’API publie le parcours
version 2, les champs des étapes et les sections/rappels des formulaires. Les
catalogues et instantanés restent les sources des informations de classe et
d’historique. Le carnet présente ces informations et produit les dés ; il ne
reconstruit pas le parcours du gestionnaire.

Chaque groupe dispose d’une commande métier et d’une action HTTP atomique.
Toutes les données sont préparées et validées avant l’unique mutation de création
et l’unique écriture optimiste. Une erreur laisse données et version inchangées.
Les chemins de champs admis sont contrôlés par les nouvelles routes.

## Alternatives et conséquences

Le regroupement uniquement dans le client est abandonné : il dupliquait l’ordre
métier et imposait la gestion d’erreurs après des écritures partielles. Les anciennes
routes et identifiants Java restent disponibles pour compatibilité, mais les
anciens identifiants ne sont plus publiés dans le parcours. Les données existantes
ne nécessitent pas de migration ; leur progression est calculée depuis les choix
persistés. Le carnet et le gestionnaire doivent être mis à jour ensemble.

## Mise en œuvre

Étapes et commandes du domaine D&D ; endpoints `origin-proficiencies` et
`starting-equipment` ; `workflowVersion`, `fields`, `x-sections` dans la découverte
REST ; tests de progression, d’atomicité, de conflits, de persistance et du parcours
jusqu’à la finalisation.
