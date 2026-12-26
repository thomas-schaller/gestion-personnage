import { InjectionToken } from '@angular/core';
import { Observable } from 'rxjs';
import { Lien } from './contracts';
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
