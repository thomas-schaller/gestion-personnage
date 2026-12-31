# Recette des systèmes configurables (#28)

Cette recette valide le périmètre des ADR 0026 et 0027 : systèmes et règles
dans Gestion-personnage, une fiche liée à une seule publication, Dice Roller
pour les dés bruts. Pas de moteur universel, de conversion entre systèmes,
de combat générique ni de progression configurable. Les deux systèmes
historiques restent des implémentations Java et sont en lecture seule dans
l'administration des systèmes.

## Recette automatisée

Le job **Personnage Docker** construit la pile réelle (le Dockerfile exécute
`mvn clean verify`), vérifie le routage Web/API, puis exécute
`scripts/recette_configurable.py` en deux phases. Le navigateur Chromium
utilise Angular, les API HTTP et Dice Roller réels, sans interception ni
simulation du réseau. Les valeurs aléatoires sont comparées aux dés réellement
reçus ; les cas limites sont vérifiés séparément avec des dés explicites sur
prepare/resolve, sans modifier la logique métier ni le générateur aléatoire.

| Contrôle | Attendu |
| --- | --- |
| Catalogue et système construits dans les deux écrans | Aucun système DEMO proposé avant publication ; v1 disponible après confirmation |
| Création UI, lancer 4d6, fiche finalisée et tests UI | Somme des trois meilleurs dés, compétence 40, requêtes au Dice Roller et résolution serveur |
| Dix éditions de la règle FIXE | Révisions techniques possibles, publication toujours v1 |
| Tests avec dés contrôlés (v1) | Force 15, DD 21 : dé 6 réussi, 5 échoué ; Exploration 40 : 40 réussi, 41 échoué |
| Republication v2 | Exploration 60, test de Force d100 + 15 contre 50, v1 strictement inchangée |
| Arrêt et démarrage de tous les services sans effacer le volume PostgreSQL | Les brouillons historiques et configurables, les fiches configurables et les instantanés sont identiques |
| Reprise d'un brouillon v1 par son identifiant et finalisation | Utilise la v1 même si v2 existe |
| Archivage | Retrait des nouvelles créations, anciens tests et instantanés toujours disponibles |
| Erreurs API | Finalisation prématurée, dé hors bornes et nouvelle création archivée refusés ; version obsolète : 409 |

La CI frontend exerce également les tests Angular historiques et configurables
(dont conservation des dés en cas d'échec). La CI Docker exécute les tests
Maven de finalisation et de résolution D&D/Anneau Unique. Les événements
historiques du journal ne sont pas stockés dans ce dépôt : voir la recette
inter-dépôts ci-dessous.

Pour rejouer hors CI, utiliser **exclusivement une pile de test vide et un
volume isolé**, car la recette crée des personnages puis archive DEMO ; les
identifiants de systèmes et de règles ne doivent pas être réutilisés.
Configurer les variables Compose selon le README (dont `DB_PASSWORD`,
`DICE_ROLLER_CONTEXT`, `NODE_AUTH_TOKEN` et, si nécessaire, les ports).
Utiliser un nom de projet et des ports de test séparés de l'installation
habituelle. Avec la pile démarrée sur le port Web 8088 :

```sh
python3 -m venv /tmp/personnage-recette-venv
/tmp/personnage-recette-venv/bin/pip install playwright==1.62.0
/tmp/personnage-recette-venv/bin/python -m playwright install chromium
/tmp/personnage-recette-venv/bin/python scripts/recette_configurable.py http://localhost:8088 before /tmp/personnage-recette.json
docker compose stop
docker compose up --wait --wait-timeout 240
/tmp/personnage-recette-venv/bin/python scripts/recette_configurable.py http://localhost:8088 after /tmp/personnage-recette.json
```

Effectuer les commandes Compose avec le même nom de projet et les mêmes
variables qu'au démarrage. La suppression du volume de test est facultative
après vérification ; ne jamais supprimer un volume contenant des personnages
réels. Le fichier d'état est un témoin de test, pas une sauvegarde exploitable.

## Recette manuelle utilisateur (sur une autre pile de test vide)

1. Ouvrir **Catalogue de règles**, ajouter puis enregistrer les quatre règles :

   | Identifiant | Mécanique | Paramètres |
   | --- | --- | --- |
   | GEN | Génération par dés | 6 faces, 4 dés, 3 conservés |
   | FIXE | Valeur fixe | 40 |
   | D20 | Jet contre une difficulté | 20 faces, difficulté par défaut 15 |
   | D100 | Jet sous un seuil | 100 faces |

   Rouvrir FIXE : le champ numérique doit afficher 40. Tester aussi la
   suppression d'une règle de test jetable non référencée (confirmation) ;
   une règle associée ne doit pas être supprimable.
2. Dans **Systèmes de jeu**, ajouter DEMO / Démo, avec la caractéristique FORCE
   (Force, 3 à 18, GEN et D20) et la compétence EXPLORATION (Exploration, 0 à
   100, FIXE et D100). Enregistrer le brouillon. DEMO n'est pas proposé dans
   Personnages tant qu'il n'est pas publié. Confirmer **Publier une version**
   et constater v1, puis consulter son instantané.
3. Dans **Personnages**, renseigner le nom, sélectionner Démo, cliquer
   **Ouvrir**, puis **Commencer la création**. Exploration vaut 40.
   Lancer les dés : Force est la somme des trois meilleurs des quatre d6
   (3 à 18). Finaliser ; ouvrir les tests en cliquant sur les valeurs de
   Force et Exploration ; constater le lancer et la réussite/échec. Noter
   l'identifiant de création au retour dans l'écran Personnages.
4. Créer un deuxième personnage sans le finaliser. Modifier FIXE à plusieurs
   reprises dans le catalogue, terminer à 60 et changer D20 en 100 faces,
   difficulté 50. Vérifier que la dernière version publique reste v1.
   Recharger l'écran Systèmes, publier une fois et consulter v1/v2.
   La nouvelle création utilise 60 ; les deux précédentes utilisent 40.
5. Arrêter et redémarrer les conteneurs sans supprimer le volume. Rouvrir les
   deux personnages par référence ; vérifier les valeurs et la version.
   Finaliser le brouillon v1. Archiver DEMO ; vérifier l'absence du système
   dans le sélecteur, mais la consultation des fiches et des tests existants.
6. Reprendre un brouillon et une fiche D&D et Anneau Unique, vérifier
   les valeurs, identifiants, compétences, sauvegardes D&D et options de
   test habituelles. Créer de nouveaux personnages des deux systèmes.
   Ne pas modifier les données historiques pour les faire entrer dans DEMO.

### Indisponibilité et conflits

- Si le catalogue ou le gestionnaire est indisponible : rétablir le service
  puis réessayer la lecture. Ne pas substituer de règles locales.
- Si Dice Roller est indisponible : aucun score nouveau n'est enregistré ;
  après rétablissement, relancer explicitement.
- Si un tirage a réussi mais que l'enregistrement/résolution échoue :
  conserver les dés affichés, utiliser **Réessayer l’enregistrement** ou
  **Réessayer la résolution**, sans lancer une seconde fois les dés.
  En cas de conflit 409, recharger explicitement la fiche et décider
  de la reprise ; ne pas écraser une révision plus récente.
- Si la publication réussit mais sa relecture échoue, recharger le catalogue,
  ne pas republier aveuglément.

## Recette inter-dépôts (à exécuter après Carnet #44)

Dépendance : [carnet-aventure#44](https://github.com/thomas-schaller/carnet-aventure/issues/44).
Les bibliothèques personnage-core et personnage-ui 0.1.9 ont été publiées
après la PR #40. Le carnet doit consommer les contrats publiés sans calcul
local des règles, conformément à l'ADR 0026.

Sur une pile commune non productive, publier DEMO, créer un univers
indépendant du système, créer une aventure utilisant DEMO, associer la
référence d'une fiche DEMO (refuser une fiche d'un autre système). Dans le
journal préparer, lancer et résoudre un test de chaque catégorie ; enregistrer
un seul résultat par commande et observer les seuils et dés bruts. Republier
DEMO, redémarrer, relire la référence et les événements antérieurs. Répéter
avec D&D (dont sauvegarde) et Anneau Unique ; vérifier que les identifiants,
références, aventures et événements historiques restent lisibles.

Simuler l'indisponibilité de Gestion-personnage, Dice Roller puis du journal :
aucun calcul de secours, aucun événement incomplet, aucune relance de dés
implicite lors d'un échec de sauvegarde ; la reprise du journal doit être
idempotente. Consigner les résultats et les versions des deux dépôts dans
le ticket #28 avant de le fermer. Le présent lot n'atteste pas du succès de
cette recette commune.
