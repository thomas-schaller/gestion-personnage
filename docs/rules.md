# Références et limites des règles

D&D propose le parcours `LEVEL_ONE_V1`. L’Anneau Unique propose un parcours
`CHARACTER_CREATION_V1` avec une finalisation distincte. `CORE_VALIDATED` seul ne
certifie pas une fiche complète. Les catalogues sont volontairement limités et les descriptions narratives
des livres ne sont pas reproduites.

## D&D

Référence : révision 2024, [SRD 5.2.1 officiel](https://www.dndbeyond.com/srd).
Les règles numériques sont implémentées en Java : tableau standard, achat de points, tirages de dés, bonus
d'historique, modificateurs et PV de niveau 1, y compris la robustesse naine.
Les [règles de création](https://www.dndbeyond.com/sources/dnd/br-2024/creating-a-character)
et les [origines](https://www.dndbeyond.com/sources/dnd/br-2024/character-origins)
permettent de vérifier ces éléments.

Les classes, espèces et historiques sont des définitions ouvertes ; le catalogue
initial reste limité aux options annoncées par le guide. Des extensions peuvent
enregistrer de nouvelles définitions. Le bonus de PV d'espèce actuellement pris en
charge est une donnée (`bonusPointsVieParNiveau`), sans comparaison avec une
constante `DWARF`. Les configurations renseignent maintenant les maîtrises,
aptitudes et options initiales des douze classes, des quatre historiques et des
neuf espèces du catalogue. Elles proviennent des tableaux « Core… Traits »,
« Character Backgrounds » et « Character Species » du
[SRD 5.2.1](https://media.dndbeyond.com/compendium-images/srd/5.2/SRD_CC_v5.2.1.pdf).
Les tailles et distances sont celles du SRD en anglais (pieds pour les distances).

Le catalogue par défaut complète les quatre historiques du SRD avec les douze
autres du Manuel du Joueur 2024, pour un total de seize. Les données renseignées
par le projet ont été vérifiées avec la [présentation officielle des historiques
et dons d'origine](https://www.dndbeyond.com/posts/1785-the-backgrounds-and-origin-feats-in-the-2024)
et les références 2024, notamment [Artisan](https://roll20.net/compendium/dnd5e/Backgrounds%3AArtisan?expansion=32231),
[Artiste](https://roll20.net/compendium/dnd5e/Backgrounds%3AEntertainer?expansion=32231&iframe=true)
et [Marchand](https://roll20.net/compendium/dnd5e/Backgrounds%3AMerchant?expansion=32231&iframe=true).
Les configurations supplémentaires sont séparées de celles du SRD dans
`ConfigurationsManuelJoueur`. Le registre SRD seul reste accessible explicitement.


Les noms de sorts sont ceux du [SRD 5.2.1 français](https://media.dndbeyond.com/compendium-images/srd/5.2/FR_SRD_CC_v5.2.1.pdf).
Les identifiants techniques sont dérivés de ces noms en majuscules sans accents.
La préparation peut être sauvegardée partiellement ; chaque étape du guide évalue
ses propres choix. La validation de toutes les contraintes est exigée pour
produire et sauvegarder une fiche finalisée.

La finalisation au premier niveau applique les dons d'origine du SRD (Vigilant,
Initié à la magie, Attaquant sauvage et Doué), ainsi que les dons des douze
historiques complémentaires (Façonneur, Musicien, Robuste, Guérisseur, Bagarreur
de taverne et Chanceux), les choix et capacités des
douze classes, et les traits des neuf espèces du SRD. Les quatre styles de combat SRD
et les cinq invocations accessibles au niveau 1 sont sélectionnables. Les
aptitudes de niveau 2 et supérieur ne sont pas accordées.

La fiche conserve les bonus calculés et un `MecaniqueFicheDD52` : magie par source,
DD et attaques de sorts, grimoire distinct des sorts préparés, résistances,
réserves et effets conditionnels. Le don Initiation à la magie a sa propre
caractéristique et son utilisation gratuite ; celle-ci ne consomme pas les
emplacements de classe. Les repos courts et longs récupèrent les réserves selon
leurs règles de niveau 1. La défense sans armure ne cumule pas les formules de CA.
La cotte de mailles réduit la vitesse si la Force est inférieure à 13 et impose
le désavantage en Discrétion ; le style Défense exige une armure portée.

Les espèces couvrent aussi les 24 ascendances ou lignées proposées au niveau 1.
Les quatre historiques du SRD sont tous présents. Les bénéfices des niveaux de
personnage 3 et 5 (sorts de lignée supplémentaires, Vol draconique et Grande
forme) ne sont pas attribués à un personnage de niveau 1. L'Elfe choisit sa maîtrise
uniquement parmi Intuition, Perception et Survie ; son repos de longue durée en Transe dure
quatre heures et la magie ne peut pas l'endormir. La ruse gnome accorde l'avantage
aux sauvegardes d'Intelligence, Sagesse et Charisme, contre les effets magiques comme contre les autres effets.
La Chance du Halfelin autorise une relance d'un 1 sur un dé de d20, avec obligation
de retenir le nouveau résultat. Les ascendances et effets sont vérifiés dans
« Character Species », pages 84 à 86 du SRD 5.2.1 (numérotation imprimée).

La couverture du SRD concerne ici la création de niveau 1 : les trois méthodes
(tableau standard, achat de 27 points, six tirages de quatre d6 dont on conserve
les trois meilleurs dés) sont implémentées. La progression, les sous-classes,
les dons et sorts de niveaux supérieurs, les monstres et les objets magiques
ne font pas partie de ce parcours de création débutant.

Les configurations restent ouvertes : `ProfilCapacitesDD52` décrit la magie,
les nombres de bottes et d'expertises, les ordres, styles et invocations proposés,
et la caractéristique de défense sans armure. Une classe supplémentaire peut
réutiliser les effets reconnus avec un autre identifiant. Une capacité inconnue
est refusée explicitement à la finalisation ; de nouveaux effets ou sorts
nécessitent d'enrichir leurs catalogues et leur résolution.

Limites explicites : niveau 1 ; équipement sélectionné parmi les lots initiaux
ou acheté dans le catalogue de matériel non magique, sans revente. Les
armes sont conservées dans l'inventaire, sans gestion des mains occupées.
Les opérations du domaine consomment les ressources et appliquent leurs effets
locaux (soins, bonus, résistances), mais ne constituent pas un moteur de combat.
L'appelant vérifie les cibles, distances, états et composantes des sorts, fournit
les dés, annonce chaque nouveau tour avec `nouveauTourCombat()` et termine les
effets à leur échéance. Les propriétés de botte, l'échange d'initiative, les
familiers et les effets des sorts sont décrits sur la fiche et résolus par
l'appelant. Pour les dons complémentaires, la création applique les maîtrises,
les PV de Robuste, la réserve de Chanceux et le dé à mains nues du Bagarreur ;
la fabrication du Façonneur, l'inspiration du Musicien, les soins
et relances du Guérisseur, les usages des points de chance, les relances et la
poussée du Bagarreur sont décrits et restent à résoudre par l'appelant. `lancerSort` valide la disponibilité par source et décompte le coût ;
il ne résout pas le sort sur une cible ni la concentration. Les actions de jeu
restent des méthodes Java ; l'API persiste uniquement le cliché initial.
Les setters historiques restent disponibles ; changer manuellement une
caractéristique ou un équipement ne recalcule pas toute la fiche. La progression
et le recalcul en jeu relèvent d'un parcours ultérieur.

Attribution : cette réalisation utilise des éléments du System Reference Document
5.2.1 de Wizards of the Coast LLC, disponible sur
[D&D Beyond](https://www.dndbeyond.com/srd), sous licence
[Creative Commons Attribution 4.0 International](https://creativecommons.org/licenses/by/4.0/legalcode).
Les adaptations consistent en calculs Java et en une représentation structurée
partielle, avec documentation en français.

## Anneau Unique

Référence fonctionnelle retenue avec l'utilisateur : livre de base de la deuxième
édition. Le catalogue couvre les bases et les six profils d'attributs de chacune
des six cultures héroïques. Ces valeurs sont documentées dans les guides
communautaires [Friday Knights](https://fridayknights.org.uk/the-one-ring-character-creation/)
et [The Role Players Guild](https://theroleplayersguild.com/articles/the-one-ring-rpg/cultures).
Le livre de base reste la référence pour compléter ou corriger les choix culturels.
Cette implémentation n'inclut ni les suppléments ni les règles de la première édition.

Les calculs couvrent les profils culturels, les SR, les caractéristiques dérivées,
les six avantages culturels et les choix de vocation. La création applique les dix
points d’expérience et une vertu et une récompense communes parmi les six proposées.
Les avantages, particularités et voies d’Ombre sont exposés en français. La progression
ultérieure et les vertus culturelles ne sont pas implémentées.

Les [errata et FAQ officiels](https://freeleaguepublishing.com/wp-content/uploads/2023/09/TOR_CB_Errata_and_FAQ.pdf)
confirment le talent elfique sur une compétence entraînée, et l’application de
Redoutable après la réduction de charge des récompenses. Hardiness augmente
l’Endurance maximale du maximum entre deux et la Sagesse (donc deux à la création).
Les vertus communes ne sont choisies qu’une fois ; la création n’en attribue qu’une.

Les restrictions culturelles et de richesse sont contrôlées lors du choix
d'équipement ; les valeurs proviennent du catalogue serveur. Les quinze armes
ordinaires, quatre armures, casque et trois boucliers sont proposés. Les langues
supplémentaires sont un choix narratif facultatif, sans quota mécanique ajouté.
Les montures de départ sont déterminées par le niveau de vie et peuvent être
regroupées dans le cheptel de compagnie. Les choix collectifs de garant, refuge
et attachements restent distincts du parcours individuel.

Le modèle de fiche finale distingue maintenant les compétences favorites, les
rangs jusqu'à 6, les points de Compétence et d'Aventure, les blessures, la fatigue,
l'Ombre temporaire et les cicatrices. La
[fiche de référence v2 de Jez Gordon](https://flechamagica.com.br/onering/Ficha%20Customizada%20One%20Ring%202e.pdf)
permet de retrouver ces rubriques de suivi. Les règles de fatigue et de progression
sont également récapitulées dans cette
[aide de règles](https://notes.nicolevanderhoeven.com/The%20One%20Ring%202e%20Cheat%20Sheet).

Pour la fiche, l'épuisement compare l'Endurance courante à la charge de l'équipement
plus la fatigue. La mélancolie compare l'Espoir courant à l'Ombre temporaire plus
les cicatrices. La protection de l'armure et du casque s'additionne en dés ; le
bouclier contribue à la Parade. Ces contributions sont cohérentes avec la
[documentation de la fiche Roll20 v2](https://wiki.roll20.net/The_One_Ring_2e).
Leurs valeurs sont fournies explicitement dans les objets d'équipement.

Les voies d'Ombre sont liées aux vocations, avec leurs libellés français du livre
de base, selon le [guide de création Friday Knights](https://fridayknights.org.uk/the-one-ring-character-creation/).
Les défauts acquis sont conservés séparément. Les coûts d’expérience initiale et les effets des vertus et récompenses communes
sont appliqués à la finalisation. Les opérations contextuelles de la fiche
exposent la réussite magique elfique, le retrait d’Ombre limité et le plafond de
récupération d’Espoir des Rôdeurs. Elles ne constituent ni un moteur de jets, ni
un suivi des phases de Communauté : leur contexte reste sous la responsabilité
de l’appelant. Le bonus de Communauté des Hommes de Bree est exposé, sans mutation
implicite d’une compagnie partagée.

Les SR sont calculés par `SeuilsReussite.depuis(attributs)`. Les trois caractéristiques
dérivées de base sont calculées par `CultureCreation.calculerCaracteristiques`,
à partir des bases de création et des attributs, puis regroupées dans
`CaracteristiquesDerivees` :

| Valeur | Calcul |
| --- | --- |
| SR de Corps, Cœur et Esprit | 20 moins l'attribut correspondant |
| Endurance maximale de base | Corps + base d'Endurance de la culture |
| Espoir maximal de base | Cœur + base d'Espoir de la culture |
| Parade de base | Esprit + base de Parade de la culture |

Les bases culturelles et profils sont vérifiables dans le
[guide de création Friday Knights](https://fridayknights.org.uk/the-one-ring-character-creation/).
Le profil Hobbit Corps 3, Cœur 6, Esprit 5 donne ainsi Endurance maximale 21,
Espoir maximal 16, Parade de base 17 et SR 17/14/15. La dépense des ressources
courantes ne modifie pas ces maxima.

Voir le [contrat REST](api.md) pour les choix disponibles et les exclusions précises.


Les identifiants des langues, alignements, ordres et styles de combat sont en
français ; les sauvegardes antérieures sont relues avec conversion (format 6).
Les prix d'équipement proviennent des tables du [SRD 5.2.1 français](https://media.dndbeyond.com/compendium-images/srd/5.2/FR_SRD_CC_v5.2.1.pdf)
et de la section [Equipment des règles de base 2024](https://www.dndbeyond.com/sources/dnd/br-2024/equipment).
Les achats se calculent en cuivre à partir de l'or des deux lots ; la réduction
du Façonneur est de 20 % sur le matériel non magique, avec arrondi par ligne au
cuivre supérieur. La finalisation conserve les prix et le solde, indépendamment
d'une évolution future du catalogue. Les douze armures appliquent leur CA,
leur plafond de Dextérité, leurs exigences de Force pour la vitesse et leur
éventuel désavantage de Discrétion.


Le vocabulaire D&D est exposé en français jusqu'aux capacités, invocations,
traits, héritages, ressources, tailles, états, propriétés d'armes et types de
dégâts. Le guide fournit leurs noms d'affichage ; effets et sources de magie
portent leur propre nom. Le format de sauvegarde `6` relit les anciennes références anglaises
sans modifier les récits du joueur ni les identifiants d'extension.


Pour l'Anneau Unique, les tables d'équipement ordinaire et de montures sont
recoupées avec les aides [équipement et combat](https://fridayknights.org.uk/the-one-ring-rules-cheat-sheet/)
et [création](https://fridayknights.org.uk/the-one-ring-character-creation/).
Les seuils d'équipement suivent la table des niveaux de vie : chemise de mailles
et bouclier au niveau Courant ; cotte de mailles et grand bouclier au niveau
Prospère. Les montures ont une Vigueur de 1, 2 ou 3 selon le niveau de vie ;
les héros Frugaux ou Pauvres ne reçoivent pas de monture de départ.
Les langues supplémentaires restent une option narrative de la table, sans
règle de progression linguistique ou coût inventé. Le choix aléatoire d'un des
six profils culturels est une responsabilité du front ; le serveur contrôle le
numéro reçu et applique les valeurs correspondantes.
