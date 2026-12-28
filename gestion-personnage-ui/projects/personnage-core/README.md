# personnage-core

Contrats de création et de consultation, ports injectables et adaptateur HTTP direct. Ne dépend d'aucune bibliothèque graphique. Les règles de jeu sont validées par le serveur Java.

## Tests de jeu

`TestsPersonnageApi` utilise le port `PERSONNAGE_API` (HTTP direct ou relais hôte), consulte le catalogue et prépare un test à partir de sa version et de ses options, puis transmet les résultats bruts au serveur pour résolution. `TIRAGE_TEST` reste un port de tirage générique, sans règle métier. Les anciennes fonctions de résolution locales ont été supprimées en 0.1.6.
