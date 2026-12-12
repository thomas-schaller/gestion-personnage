# ADR-0022 — Origines du SRD complètes au niveau 1

- Statut : Accepté
- Date : 2026-12-12

## Contexte

Le catalogue limité aux humains et nains omettait sept espèces du SRD 5.2.1.
Leurs ascendances et lignées comportent des choix, magie et ressources propres.
Les quatre historiques du document étaient déjà tous présents.

## Décision

Les neuf espèces du SRD sont des définitions ouvertes dans le catalogue existant.
`ConfigurationEspeceDD52` expose les maîtrises proposées et une table d'options
`OptionHeritageDD52`. `SelectionHeritageDD52`, conservé dans la préparation,
porte l'identifiant choisi et l'éventuelle caractéristique de magie. Les règles
vérifient ces choix avant mutation et calculent les données finales.

La fiche acquiert une identité `HeritageEspeceDD52`, des effets et des valeurs
indépendants de la création. La magie innée a une source distincte de celle de
la classe ou des dons ; la magie du gnome des forêts possède sa réserve propre.
Les capacités d'espèce utilisent les réserves existantes. L'Orc introduit les PV
temporaires, absorbés avant les PV réels, après application des résistances.

Les anciennes signatures et les anciens instantanés humains/nains sans héritage
restent lisibles. Un changement d'espèce invalide la préparation dépendante.
Les neuf espèces ne deviennent pas des énumérations et une extension peut proposer
ses propres options avec les effets pris en charge.

## Conséquences

Les choix des 24 ascendances/lignées de niveau 1 sont disponibles. Les bénéfices
des niveaux 3 et 5 ne sont pas accordés par anticipation. Le périmètre reste celui
d'une création de débutant, sans implémentation du bestiaire ou des parcours de
progression. Les conditions de cible, de portée et d'échéance sont contrôlées par
l'appelant lorsque le domaine ne possède pas ces informations.

## Mise en œuvre

Les tests croisent les douze classes, neuf espèces et quatre historiques,
parcourent tous les héritages, vérifient les ressources et effets locaux, puis
vérifient une finalisation avec lignée elfique et sa relecture en base.
Voir [les choix d'espèce de l'API](../api.md#dd--toutes-les-espèces-du-srd).
