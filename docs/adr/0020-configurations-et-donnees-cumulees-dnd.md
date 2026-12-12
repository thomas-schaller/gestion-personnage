# ADR-0020 — Configurations enrichies et données cumulées D&D

Statut : Accepté.

## Contexte

La décision ADR-0019 ouvre les catalogues, mais les définitions ne décrivaient que le dé de
vie, le bonus de PV d’espèce et les caractéristiques d’historique. La création
ne conservait pas les autres données acquises. Les modifications d’origine
supprimaient même des choix encore compatibles.

## Décision

Les définitions reçoivent des configurations immuables dédiées dans le package
`dnd52.creation`. Elles distinguent les données fixes, les choix proposés et les
lots d’équipement. Les constantes du SRD portent des configurations renseignées ;
les constructeurs simplifiés d’extension restent minimaux et ne fabriquent pas des
maîtrises par défaut.

La création mutable conserve `DonneesCreationDD52`, un instantané composé dans
`ChoixDD52`. Les définitions y sont figées avec les scores initiaux, les calculs
et les décisions cumulées. Le codec conserve les identifiants historiques et
ajoute cet instantané. Une relecture moderne ne réapplique pas les configurations
du catalogue courant. Les anciennes sauvegardes sans instantané sont reconstruites
à partir des choix et définitions encore disponibles.

Un changement de classe conserve les origines et caractéristiques et redemande
ses compétences. Un changement d’espèce conserve la répartition. Un changement
d’historique conserve les bonus compatibles ; sinon les scores initiaux restent
acquis et seuls les bonus doivent être refaits. Le lot d’historique est effacé,
et les compétences de classe sont invalidées en cas de doublon avec les nouvelles
maîtrises d’historique. Les autres données sont conservées.

## Compromis

La duplication entre les identifiants d’origine et les définitions acquises est
intentionnelle : les premiers servent à la résolution de catalogue, les secondes
à conserver les valeurs déjà déterminées. Leurs identifiants doivent correspondre.
Les collections sont copiées et protégées. Un choix refusé n’affecte ni les
métadonnées ni les données acquises.

La présence d’un don ou d’une aptitude dans les données ne signifie pas que ses
choix et effets sont tous implémentés. Les sorts, maîtrises supplémentaires,
choix d’outils, équipement de classe et finalisation D&D restent distincts de ce
socle. Le guide et le contrat REST annoncent ces limites.

## Validation

Les tests couvrent les configurations initiales, les décisions successives,
les invalidations sélectives, les refus sans mutation, le parcours REST, la
sauvegarde/relecture et les évolutions de catalogue. Les anciennes sauvegardes
restent lisibles sans migration SQL.
