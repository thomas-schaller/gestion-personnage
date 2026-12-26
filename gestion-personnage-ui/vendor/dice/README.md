# Snapshot temporaire de dice-app

Sources de production non modifiées des bibliothèques de
https://github.com/thomas-schaller/dice-roller/tree/70bb06bef19f8dc4806ce8675433ee06a5dff7a5/frontend/projects
(commit `70bb06bef19f8dc4806ce8675433ee06a5dff7a5`).

Seuls les quatre packages nécessaires à l'adaptateur HTTP sont présents.
Ils ne sont pas republiés avec personnage-core ou personnage-ui. Les alias TypeScript
permettent de compiler l'application sans dépendre d'un registre de dés indisponible.
Une fois les packages dice disponibles, remplacer les alias par des dépendances npm
versionnées et supprimer ce répertoire. Ne pas modifier les fichiers de ce snapshot ;
pour le mettre à jour, recopier les répertoires src des quatre bibliothèques du même commit
(sans les tests), puis actualiser cette référence et exécuter pnpm check.
