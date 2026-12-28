import { InjectionToken } from '@angular/core';
import { Observable } from 'rxjs';
import { Lien } from './contracts';
import { GroupeDesTest } from './tests-personnage';
/** Hôte responsable de la configuration et de l'autorisation des appels. */
export interface PersonnageApiPort {
  appeler<T>(lien: Lien, body?: unknown): Observable<T>;
}
export const PERSONNAGE_API = new InjectionToken<PersonnageApiPort>('PERSONNAGE_API');
/** Tirage de six groupes de quatre d6 ; l'hôte choisit le moteur. */
export interface TirageCaracteristiquesPort {
  tirerCaracteristiques(): Observable<number[][]>;
}
export const TIRAGE_CARACTERISTIQUES = new InjectionToken<TirageCaracteristiquesPort>(
  'TIRAGE_CARACTERISTIQUES',
);
export interface ReferenceCreation {
  id: string;
  system: string;
}

/** Lance les groupes de dés bruts d'un test de jeu, sans modifier la fiche ni le journal. */
export interface TirageTestPort {
  tirerTest(groupes: GroupeDesTest[]): Observable<number[][]>;
}
export const TIRAGE_TEST = new InjectionToken<TirageTestPort>('TIRAGE_TEST');
