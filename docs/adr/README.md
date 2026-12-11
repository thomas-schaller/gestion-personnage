# Décisions d'architecture (ADR)

Un ADR (*Architecture Decision Record*) décrit une décision durable, son contexte,
les alternatives étudiées et ses conséquences. Les ADR sont versionnés avec le code.
Le statut « Accepté » décrit une décision retenue ; la rubrique « Mise en œuvre »
précise ce qui existe effectivement dans le projet.

## Index

- [0001 — Architecture hexagonale](0001-architecture-hexagonale.md) — Remplacé par ADR-0005.
- [0002 — Java 21, Maven et Spring Boot](0002-java-maven-spring-boot.md) — Accepté.
- [0003 — H2 en local et PostgreSQL dans Docker et en production](0003-profils-bases-de-donnees.md) — Accepté.
- [0004 — Création guidée et règles propres à chaque système](0004-creation-guidee-et-systemes-de-regles.md) — Accepté.
- [0005 — Modules Maven hexagonaux](0005-modules-maven-hexagonaux.md) — Accepté.

## Rédiger un ADR

1. Copier le [modèle](template.md) dans un fichier `NNNN-titre-court.md`, avec le
   prochain numéro disponible. Ne pas renuméroter les ADR existants.
2. Décrire le problème, la décision, les alternatives et les compromis concrets.
3. Utiliser le statut « Proposé » tant qu'une décision reste à prendre, puis
   « Accepté » ou « Rejeté ». Ajouter le document à cet index.
4. Si une décision acceptée change, créer un nouvel ADR et marquer le précédent
   « Remplacé par ADR-NNNN », avec un lien vers son successeur. Conserver les
   motivations historiques ; ne pas réécrire l'ancienne décision comme si elle
   avait toujours été différente.

Actualiser la rubrique « Mise en œuvre » lorsque le code évolue. Un changement de
version technique ne nécessite un nouvel ADR que s'il modifie un choix ou un
compromis d'architecture. Les commandes d'exploitation restent dans le README principal.
