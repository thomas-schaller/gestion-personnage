import { HttpErrorResponse } from '@angular/common/http';
export type {
  Lien,
  Schema,
  Action,
  EtapeCreation,
  Guide,
  Creation,
} from '@thomas-schaller/personnage-core';
export function messageErreur(erreur: unknown): string {
  if (erreur instanceof HttpErrorResponse) {
    let corps: unknown = erreur.error;
    for (let i = 0; i < 3 && typeof corps === 'string'; i++) {
      const texte = corps.trim();
      try {
        corps = JSON.parse(texte);
      } catch {
        return texte && !texte.startsWith('<') ? texte : messageHttp(erreur.status);
      }
    }
    if (corps && typeof corps === 'object') {
      const detail =
        (corps as Record<string, unknown>)['detail'] ??
        (corps as Record<string, unknown>)['message'];
      if (typeof detail === 'string' && detail.trim()) return detail;
    }
    return messageHttp(erreur.status);
  }
  return erreur instanceof Error
    ? erreur.message
    : 'Le gestionnaire de personnages est indisponible. Réessayez.';
}
function messageHttp(statut: number): string {
  if (statut === 0)
    return 'Impossible de joindre le serveur. Vérifiez la connexion puis réessayez ; vos choix sont conservés.';
  if (statut === 409)
    return 'La fiche a été modifiée ailleurs. Rechargez sa version avant de réessayer ; vos saisies sont conservées tant que vous ne rechargez pas.';
  if (statut === 400 || statut === 422)
    return 'Le gestionnaire a refusé cette sélection. Vérifiez les choix de cette étape puis réessayez.';
  return 'Le gestionnaire de personnages est indisponible. Réessayez ; vos choix sont conservés.';
}

export function libelleChamp(nom: string, conserverInconnu = false): string {
  const noms: Record<string, string> = {
    competences: 'Compétences',
    competencesClasse: 'Compétences de classe',
    equipementHistorique: 'Équipement d’historique',
    ARMURES_LEGERES: 'Armures légères',
    ARMURES_INTERMEDIAIRES: 'Armures intermédiaires',
    ARMURES_LOURDES: 'Armures lourdes',
    BOUCLIERS: 'Boucliers',
    ARMES_COURANTES: 'Armes courantes',
    ARMES_DE_GUERRE: 'Armes de guerre',
    ARMES_DE_GUERRE_LEGERES: 'Armes de guerre légères',
    ARMES_DE_GUERRE_FINESSE_OU_LEGERES: 'Armes de guerre Finesse ou Légères',
    identite: 'Identité',
    taille: 'Taille',
    passe: 'Passé',
    present: 'Présent',
    apparence: 'Apparence',
    personnalite: 'Personnalité',
    alignement: 'Alignement',
    genre: 'Genre',
    corps: 'Corps',
    coeur: 'Cœur',
    esprit: 'Esprit',
    identifiant: 'Choix',
    caracteristiqueMagie: 'Caractéristique de magie',
    toursDeMagie: 'Tours de magie',
    sortNiveau1: 'Sort de niveau 1',
    maitrises: 'Maîtrises',
    capacites: 'Aptitudes',
    dons: 'Dons',
    sorts: 'Sorts',
    heritage: 'Héritage',
    equipementClasse: 'Équipement de classe',
    outilEquipementClasse: 'Outil de classe',
    outilEquipementHistorique: 'Outil de l’historique',
    armurePortee: 'Armure portée',
    bouclierEquipe: 'Bouclier équipé',
    achats: 'Achats',
    recompense: 'Récompense',
    vertu: 'Vertu',
    cible: 'Pièce à améliorer',
    arme: 'Arme',
    seuil: 'Seuil de réussite',
    CORPS: 'Corps',
    COEUR: 'Cœur',
    ESPRIT: 'Esprit',
    ARME: 'Arme',
    ARMURE: 'Armure',
    CASQUE: 'Casque',
    BOUCLIER: 'Bouclier',
    option: 'Lot d’équipement',
    selection: 'Équipement à emporter',
    objetsUtiles: 'Objets utiles',
    armes: 'Armes',
    armure: 'Armure',
    casque: 'Casque',
    bouclier: 'Bouclier',
    ordre: 'Ordre',
    styleCombat: 'Style de combat',
    invocation: 'Invocation',
    bottesArmes: 'Bottes d’armes',
    expertises: 'Expertises',
    outilsClasse: 'Outils de classe',
    outilsHistorique: 'Outils d’historique',
    competencesEspece: 'Compétences d’espèce',
    langueRoublard: 'Langue du roublard',
    prepares: 'Sorts préparés',
    grimoire: 'Grimoire',
    toursDuTome: 'Tours du Tome',
    rituelsDuTome: 'Rituels du Tome',
    quantite: 'Quantité',
    selected: 'Sélection',
    available: 'Disponible',
    required: 'Obligatoire',
    description: 'Description',
    bonuses: 'Bonus',
    methode: 'Méthode',
    tirages: 'Tirages',
    favorite: 'Compétence favorite',
    primaryCombat: 'Compétence de combat principale',
    secondaryCombat: 'Compétence de combat secondaire',
    favorites: 'Compétences favorites',
    ennemi: 'Ennemi juré',
    features: 'Particularités',
    calling: 'Vocation',
    culturalAttributes: 'Profils d’attributs par culture',
    callings: 'Vocations',
    cultureRules: 'Règles culturelles',
    virtues: 'Vertus',
    rewards: 'Récompenses',
    callingFavouredSkills: 'Compétences favorites de vocation',
    culturalAttributeChoices: 'Choix du bonus culturel',
    equipmentCatalog: 'Catalogue d’équipement',
    mountTypes: 'Types de monture',
    mountVigour: 'Vigueur des montures',
    optionalLanguages: 'Langues supplémentaires',
    classes: 'Classes',
    standardArray: 'Tableau standard',
    speciesDefinitions: 'Espèces disponibles',
    classDefinitions: 'Classes disponibles',
    backgroundDefinitions: 'Historiques disponibles',
    backgroundBonuses: 'Bonus des historiques',
    nomsCaracteristiques: 'Noms des caractéristiques',
    methodesCaracteristiques: 'Méthodes de détermination des caractéristiques',
    coutsCaracteristiques: 'Coût des caractéristiques',
    TABLEAU_STANDARD: 'Tableau standard',
    ACHAT_DE_POINTS: 'Achat de points',
    TIRAGE_AUX_DES: 'Tirage aux dés',
    FORCE: 'Force',
    DEXTERITE: 'Dextérité',
    CONSTITUTION: 'Constitution',
    INTELLIGENCE: 'Intelligence',
    SAGESSE: 'Sagesse',
    CHARISME: 'Charisme',
    STRENGTH: 'Force',
    DEXTERITY: 'Dextérité',
    WISDOM: 'Sagesse',
    CHARISMA: 'Charisme',
    name: 'Nom',
    nom: 'Nom',
    system: 'Système',
    characterClass: 'Classe',
    species: 'Espèce',
    background: 'Historique',
    culture: 'Culture',
    vocation: 'Vocation',
    age: 'Âge',
    attributeSet: 'Profil des attributs',
    oneRingAttributeSet: 'Profil des attributs',
    method: 'Méthode',
    scores: 'Scores',
    assignments: 'Répartition',
    preparation: 'Préparation',
    dnd: 'D&D',
    oneRing: 'Anneau Unique',
    origin: 'Origine',
    abilities: 'Caractéristiques',
    calculated: 'Valeurs calculées',
    data: 'Données',
    donnees: 'Choix enregistrés',
    level: 'Niveau',
    experience: 'Expérience',
    choices: 'Choix',
    choice: 'Choix',
  };
  return (
    noms[nom] ??
    (conserverInconnu
      ? nom
      : nom
          .replace(/([a-z])([A-Z])/g, '$1 $2')
          .replaceAll('_', ' ')
          .toLocaleLowerCase('fr'))
  );
}
