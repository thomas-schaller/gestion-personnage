import { GroupeDesTest } from './tests-personnage';

export type GroupeCreationConfigurable = 'CARACTERISTIQUES' | 'COMPETENCES';

export interface ChampCreationConfigurable {
  id: string;
  label: string;
  value: number | null;
  roll: GroupeDesTest | null;
  dice: number[];
}

/** Projection de la publication figée et valeurs calculées exclusivement par le serveur. */
export interface DonneesCreationConfigurable {
  family: 'CONFIGURABLE';
  name: string;
  system: string;
  publication: number;
  attributes: ChampCreationConfigurable[];
  skills: ChampCreationConfigurable[];
}

export function donneesConfigurables(value: unknown): DonneesCreationConfigurable | null {
  if (value && typeof value === 'object' && 'family' in value && value.family === 'CONFIGURABLE') {
    return value as DonneesCreationConfigurable;
  }
  return null;
}
