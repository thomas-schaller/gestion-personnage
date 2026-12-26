# Inventaire de l'extraction (ADR-0025)

Source : `carnet-aventure/aventure-ui/src/app/personnages`, commit
`ded0559762d9c3fa3c774055e7b2a45f18f62b1f`.

| Source                                                                                                                                    | Destination                      | Adaptation                                                                                                                                          |
| ----------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------- |
| fiche-externe                                                                                                                             | personnage-ui                    | Entrées nom, système serveur, identifiant de création ; événements de référence et finalisation ; retrait du rattachement et du contexte d'aventure |
| champ-fiche, valeur-fiche, etapier-creation                                                                                               | personnage-ui                    | Formulaire récursif, fiche, navigation par étape ; styles SCSS isolés ; contrôles réactifs typés                                                    |
| caracteristiques-dnd, catalogues-creation, choix-anneau-unique, creation-guidee, origines-dnd, presentation-creation, validation-creation | personnage-ui (internes)         | Conservation des transformations de schéma et de présentation, sans déplacer l'autorité métier du backend                                           |
| gestion-personnage-api                                                                                                                    | personnage-core + personnage-ui  | Contrats et ports dans core ; messages de présentation dans ui ; adaptateur HTTP direct à origine configurée                                        |
| des-api                                                                                                                                   | personnage-core (port seulement) | Le moteur de tirage sera fourni par l'hôte ; intégration dice-app prévue à l'étape suivante                                                         |

Tests d'origine migrés : champ-fiche, choix-anneau-unique, fiche-externe, origines-dnd et validation-creation. Le relais dans les tests est un adaptateur de test, pas une dépendance d'exécution. Les contrôles HTTP et l'émission de référence sont également couverts par des tests ajoutés.

Restent dans le carnet : personnages, communautés, personnages-page, personnage-informations, portrait-cadrage-dialog, personnages.scss, configuration du service, rattachement, références de fiches et fiches locales historiques. Aucun fichier du carnet n'est supprimé ou modifié.

Les formulaires gardent les contraintes publiées par l'API et les tests existants ; les textes anglais et le contrat de localisation des catalogues doivent être complétés séparément. L'état transitoire du parcours reste local au composant ; pas de store global. L'hôte minimal vérifie la composition des bibliothèques mais n'est pas encore une application de gestion complète.
