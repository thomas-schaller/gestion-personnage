# ADR-0024 — Parcours de l’Anneau Unique publié par le service

- Statut : acceptée
- Date : 2026-12-14
- Complète les ADR-0013, ADR-0018 et ADR-0023.

## Contexte

Le carnet reconstruisait les groupes et libellés de l’Anneau Unique et déduisait
les choix autorisés depuis les catalogues. Il connaissait donc les règles de
culture, d’équipement, d’expérience, de vertu et de récompense.

## Décision

Le domaine publie les cinq groupes, une sous-étape distincte pour les aptitudes
de vocation, ainsi que l’étape de finalisation. L’API fournit les consignes, un
résumé des acquisitions et des schémas contextualisés contenant les listes,
coûts et conditions de saisie. Les variantes déclaratives sont appliquées par
un mécanisme générique côté client. Les anciennes données masquées sont
normalisées à la projection du corps, selon les valeurs publiées par le service.

Le domaine continue de contrôler chaque décision et la finalisation. Une décision
par requête et par incrément de version reste la règle. Les routes et corps
historiques restent compatibles ; les données persistées ne changent pas.

## Conséquences

Le carnet suit les étapes, l’action suivante et les informations du guide lié à
la création. Il ne recalcule plus les règles de ce parcours. Les futurs choix
compatibles avec le contrat de schéma peuvent être ajoutés au gestionnaire sans
modifier le carnet. Les deux applications doivent être reconstruites pour
utiliser le nouveau guide. Les tests API couvrent la progression jusqu’à la fiche
persistée ; les tests du client vérifient l’interprétation du contrat.
