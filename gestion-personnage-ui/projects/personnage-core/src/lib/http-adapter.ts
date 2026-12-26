import { HttpClient } from '@angular/common/http';
import { inject, Injectable, InjectionToken, Provider } from '@angular/core';
import { Lien } from './contracts';
import { PERSONNAGE_API, PersonnageApiPort } from './ports';
export const PERSONNAGE_API_ORIGIN = new InjectionToken<string>('PERSONNAGE_API_ORIGIN');
@Injectable()
export class PersonnageHttpAdapter implements PersonnageApiPort {
  private readonly http = inject(HttpClient);
  private readonly origin = inject(PERSONNAGE_API_ORIGIN);
  appeler<T>(lien: Lien, body?: unknown) {
    // Refuser les URL externes, les chemins en dehors de l'API et les redirections arbitraires de base.
    const base = new URL(this.origin);
    if (
      !['http:', 'https:'].includes(base.protocol) ||
      base.username ||
      base.password ||
      base.pathname !== '/' ||
      base.search ||
      base.hash
    )
      throw new Error('Origine API invalide');
    const target = new URL(lien.href, base);
    if (
      target.origin !== base.origin ||
      target.username ||
      target.password ||
      target.hash ||
      !target.pathname.match(/^\/api\/v1(?:\/|$)/) ||
      !['GET', 'POST', 'PUT', 'PATCH', 'DELETE'].includes(lien.method)
    )
      throw new Error('Lien API non autorisé');
    return this.http.request<T>(lien.method, target.href, {
      body: lien.method === 'GET' ? undefined : body,
    });
  }
}
export function providePersonnageHttp(origin: string): Provider[] {
  return [
    { provide: PERSONNAGE_API_ORIGIN, useValue: origin },
    { provide: PERSONNAGE_API, useClass: PersonnageHttpAdapter },
  ];
}
