import { TestBed } from '@angular/core/testing';
import {
  PERSONNAGE_API,
  TIRAGE_TEST,
  Creation,
  Guide,
  Lien,
} from '@thomas-schaller/personnage-core';
import { of, throwError } from 'rxjs';
import { HttpErrorResponse } from '@angular/common/http';
import { FicheExterne } from './fiche-externe';

describe('Création configurable via les ports', () => {
  it('lance les dés bruts, conserve un tirage en cas d’échec réseau, puis réessaie et finalise', async () => {
    const self = '/api/v1/character-creations/c';
    const action = (
      id: string,
      suffixe: string,
      method: string,
      version: number,
      available = true,
    ) => ({
      id,
      label: id,
      href: self + suffixe,
      method,
      defaults: { version },
      available,
    });
    let creation: Creation = {
      id: 'c',
      name: 'Arthur',
      system: 'DEMO',
      version: 0,
      status: 'DRAFT',
      links: {
        self: { href: self, method: 'GET' },
        guide: { href: self + '/guide', method: 'GET' },
      },
      actions: {
        'set-identity': action('set-identity', '/identity', 'PUT', 0),
        'roll-field': action('roll-field', '/configurable/roll', 'PUT', 0),
        finalize: action('finalize', '/configurable/finalize', 'POST', 0, false),
      },
      nextActionIds: ['roll-field'],
      data: {
        family: 'CONFIGURABLE',
        name: 'Arthur',
        system: 'DEMO',
        publication: 1,
        attributes: [
          { id: 'FORCE', label: 'Force', value: null, roll: { faces: 6, quantity: 4 }, dice: [] },
        ],
        skills: [{ id: 'FORCE', label: 'Forcer', value: 40, roll: null, dice: [] }],
      },
    };
    const guide: Guide = {
      system: 'DEMO',
      name: 'Démo',
      links: {},
      actions: {},
      limitations: [],
      steps: [],
    };
    const tirerTest = vi.fn(() => of([[1, 4, 5, 6]]));
    let conflit = true;
    const appeler = vi.fn((lien: Lien, body?: unknown) => {
      if (lien.href === self) return of(creation);
      if (lien.href.endsWith('/guide')) return of(guide);
      if (lien.href.endsWith('/roll')) {
        expect(body).toEqual({
          version: 0,
          group: 'CARACTERISTIQUES',
          field: 'FORCE',
          dice: [1, 4, 5, 6],
        });
        if (conflit) return throwError(() => new HttpErrorResponse({ status: 503 }));
        creation = {
          ...creation,
          version: 1,
          data: {
            ...(creation.data as object),
            attributes: [
              {
                id: 'FORCE',
                label: 'Force',
                value: 15,
                roll: { faces: 6, quantity: 4 },
                dice: [1, 4, 5, 6],
              },
            ],
          },
          actions: {
            ...creation.actions,
            finalize: action('finalize', '/configurable/finalize', 'POST', 1),
          },
        };
        return of(creation);
      }
      if (lien.href.endsWith('/finalize')) {
        expect(body).toEqual({ version: 1 });
        creation = {
          ...creation,
          status: 'FINALIZED',
          actions: {},
          links: {
            ...creation.links,
            sheet: { href: self + '/configurable/sheet', method: 'GET' },
          },
        };
        return of(creation);
      }
      if (lien.href.endsWith('/sheet')) return of(creation.data);
      if (lien.href.endsWith('/tests'))
        return of({
          version: 2,
          tests: [
            { id: 'competence:FORCE', libelle: 'Forcer', categorie: 'Compétences', options: [] },
          ],
        });
      throw new Error(lien.href);
    });
    TestBed.configureTestingModule({
      providers: [
        { provide: PERSONNAGE_API, useValue: { appeler } },
        { provide: TIRAGE_TEST, useValue: { tirerTest } },
      ],
    });
    const fixture = TestBed.createComponent(FicheExterne);
    fixture.componentRef.setInput('nom', 'Arthur');
    fixture.componentRef.setInput('systeme', 'DEMO');
    fixture.componentRef.setInput('referenceId', 'c');
    fixture.detectChanges();
    await vi.waitFor(() => expect(fixture.componentInstance.busy()).toBe(false));
    fixture.detectChanges();
    await fixture.whenStable();
    const bouton = (texte: string) =>
      Array.from<HTMLButtonElement>(fixture.nativeElement.querySelectorAll('button')).find((b) =>
        b.textContent?.includes(texte),
      )!;
    expect(fixture.nativeElement.textContent).toContain('Forcer');
    expect(bouton('Finaliser le personnage').disabled).toBe(true);
    bouton('Lancer les dés').click();
    await vi.waitFor(() => expect(fixture.componentInstance.busy()).toBe(false));
    fixture.detectChanges();
    await fixture.whenStable();
    expect(tirerTest).toHaveBeenCalledWith([{ faces: 6, quantity: 4 }]);
    expect(fixture.nativeElement.textContent).toContain('1, 4, 5, 6');
    conflit = false;
    bouton('Réessayer l’enregistrement').click();
    await vi.waitFor(() => expect(fixture.componentInstance.busy()).toBe(false));
    fixture.detectChanges();
    await fixture.whenStable();
    expect(tirerTest).toHaveBeenCalledTimes(1);
    expect(fixture.nativeElement.textContent).toContain('15');
    bouton('Finaliser le personnage').click();
    await vi.waitFor(() => expect(fixture.componentInstance.busy()).toBe(false));
    fixture.detectChanges();
    await fixture.whenStable();
    expect(fixture.nativeElement.textContent).toContain('Fiche finalisée');
    expect(bouton('Lancer les dés')).toBeUndefined();
    expect(
      fixture.nativeElement.querySelector('[aria-label="Test de compétence : Forcer"]'),
    ).not.toBeNull();
  });
});
