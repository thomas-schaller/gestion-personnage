# personnage-ui

Composants de création guidée et de consultation basés sur les schémas de l'API. Utilise les ports publics de personnage-core ; aucune dépendance vers une application hôte.

## Tests de jeu

`FormulaireTestPersonnage` est un composant autonome : il reçoit une définition de test du serveur et sa version, affiche ses options, puis émet une demande. L'hôte choisit comment préparer, lancer et résoudre le test (manuel ou automatique), sans règle métier.

La fiche finalisée de l'application autonome propose les tests du catalogue si l'hôte fournit `TIRAGE_TEST`. L'interprétation est toujours renvoyée par le serveur. En cas d'échec de résolution, les dés sont conservés pour une nouvelle tentative sans tirage.
