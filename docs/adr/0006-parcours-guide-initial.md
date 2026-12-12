# ADR-0006 — Parcours guidé initial et validation du noyau

- Statut : Accepté
- Date : 2026-12-11
- Précise : [ADR-0004](0004-creation-guidee-et-systemes-de-regles.md)

## Contexte

Une première version doit permettre de parcourir les étapes, de calculer les
valeurs et de modifier les fiches des deux jeux. La référence Anneau Unique
confirmée par l'utilisateur est le livre de base v2. Le jeu complet comporte
plus de choix que ceux livrés dans cette première version.

## Décision

Livrer un noyau explicitement identifié par `CORE_ATTRIBUTES_V1`. Une fiche
parcourt successivement le choix de l'origine, la détermination des caractéristiques et leur vérification. La création lui donne un nom,
un système immuable et le statut `DRAFT`. Chaque étape réussie est sauvegardée.
Le catalogue REST expose les choix et les exclusions. La prochaine étape est
retournée sur la fiche.

D&D utilise le niveau 1, les douze classes pour leur dé de vie, deux espèces et
quatre historiques, le tableau standard et les ajustements d'historique 2024.
L'Anneau Unique commence avec les Bardides et les Hobbits, leurs profils culturels
et les calculs de base. La vocation est enregistrée sans application de ses effets.

La validation finale produit `CORE_VALIDATED`, jamais un statut affirmant que le
personnage est prêt à jouer. Les valeurs D&D concernées sont nommées `base...` pour
signaler l'absence des effets des dons, capacités de classe et équipements.
Les [limites détaillées](../api.md) accompagnent également les réponses REST.

Tout changement d'origine invalide les caractéristiques et remet la fiche en
brouillon. Une modification des caractéristiques recalcule les valeurs et exige
une nouvelle validation du noyau. Une modification du nom conserve la validation.

## Alternatives considérées

- Simple formulaire de saisie : ne satisfait pas le besoin de guidage et de calcul.
- Annoncer une création complète malgré des choix manquants : donnerait une
  assurance erronée sur la conformité de la fiche.
- Attendre la couverture intégrale des deux jeux : retarde la vérification d'un
  premier parcours utilisable et de la persistance.

## Conséquences

- Les parcours et calculs sont utilisables via REST dès cette version.
- Les fiches restent partielles ; le catalogue et les étapes devront être enrichis.
- Le changement d'origine exige de choisir à nouveau les caractéristiques,
  même si certains choix précédents auraient pu être conservés.
- Les modèles et tests restent séparés par système de règles.

## Mise en œuvre

Les [règles du domaine](../../personnage-domain/src/main/java/fr/gestionpersonnage/domain/creation/CreationPersonnage.java),
le [service applicatif](../../personnage-application/src/main/java/fr/gestionpersonnage/application/creation/ServiceCreationsPersonnages.java)
et les [endpoints REST](../../personnage-rest/src/main/java/fr/gestionpersonnage/adapter/in/rest/creation/ControleurCreationsPersonnages.java)
implémentent ce périmètre. Les tests métier et REST couvrent les calculs et les
transitions. Les catalogues complets et les capacités détaillées restent à développer.

La décision [ADR-0008](0008-fiches-polymorphes-et-fabriques.md) précise la modélisation actuelle :
interface commune, fiches propres aux jeux et fabriques de création.

## Références

- [Références des règles](../rules.md).
- [Contrat REST](../api.md).
