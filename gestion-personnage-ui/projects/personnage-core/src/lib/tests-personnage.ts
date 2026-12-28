/** Contrats de l'API Java. Le client ne calcule ni les dés ni le résultat. */
export interface ChoixOptionTest {
  valeur: string;
  libelle: string;
}

export interface OptionTest {
  id: string;
  libelle: string;
  type: 'integer' | 'select' | 'boolean';
  defaut: string | null;
  minimum: number | null;
  maximum: number | null;
  choix: ChoixOptionTest[];
  avancee?: boolean;
}

export interface DefinitionTest {
  id: string;
  libelle: string;
  categorie: string;
  options: OptionTest[];
}

export interface CatalogueTestsPersonnage {
  version: number;
  tests: DefinitionTest[];
}

export interface DemandeTestPersonnage {
  version: number;
  test: string;
  options: Record<string, string>;
}

export interface GroupeDesTest {
  faces: 4 | 6 | 8 | 10 | 12 | 20 | 100;
  quantity: number;
}

export interface PreparationTestPersonnage {
  version: number;
  test: string;
  groupes: GroupeDesTest[];
}

export interface ResolutionTestPersonnage {
  demande: DemandeTestPersonnage;
  des: number[][];
}

export interface ResultatTestPersonnage {
  total: number | null;
  reussite: boolean | null;
  description: string;
  details: Record<string, string>;
}
