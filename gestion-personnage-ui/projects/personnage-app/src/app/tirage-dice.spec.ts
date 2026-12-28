import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpDiceRoller } from '@thomas-schaller/dice-adapter-http';
import { TIRAGE_CARACTERISTIQUES, TIRAGE_TEST } from '@thomas-schaller/personnage-core';
import { firstValueFrom } from 'rxjs';
import { provideTirageDice, provideTirageTest } from './tirage-dice';

const des = [
  [6, 6, 6, 1],
  [6, 5, 4, 1],
  [6, 4, 4, 2],
  [5, 4, 4, 3],
  [4, 4, 4, 2],
  [3, 3, 2, 1],
];
const groups = des.map((values) => ({
  faces: 6,
  values,
  modifier: 0,
  total: values.reduce((a, b) => a + b, 0),
}));
const response = { groups, total: groups.reduce((a, b) => a + b.total, 0) };

describe('Adaptateur dice-app', () => {
  let http: HttpTestingController;
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideHttpDiceRoller('/api/v1'),
        provideTirageDice(),
        provideTirageTest(),
      ],
    });
    http = TestBed.inject(HttpTestingController);
  });
  afterEach(() => http.verify());
  const tirer = () =>
    firstValueFrom(TestBed.inject(TIRAGE_CARACTERISTIQUES).tirerCaracteristiques());

  it('demande six groupes de 4d6 et préserve les valeurs et leur ordre', async () => {
    const result = tirer();
    const request = http.expectOne('/api/v1/rolls');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({
      groups: Array.from({ length: 6 }, () => ({ faces: 6, quantity: 4, modifier: 0 })),
    });
    request.flush(response);
    expect(await result).toEqual(des);
  });
  it.each([
    { ...response, groups: groups.slice(0, 5) },
    { ...response, groups: [{ ...groups[0], faces: 8 }, ...groups.slice(1)] },
    { ...response, groups: [{ ...groups[0], values: [7, 1, 1, 1] }, ...groups.slice(1)] },
    { ...response, total: -1 },
  ])('refuse un résultat invalide', async (invalid) => {
    const result = tirer();
    http.expectOne('/api/v1/rolls').flush(invalid);
    await expect(result).rejects.toThrow('Résultat de tirage invalide');
  });
  it('signale une indisponibilité du service', async () => {
    const result = tirer();
    http.expectOne('/api/v1/rolls').flush({}, { status: 503, statusText: 'Unavailable' });
    await expect(result).rejects.toThrow('Vérifiez la connexion');
  });
  it('annule la requête quand le consommateur se désabonne', () => {
    const subscription = TestBed.inject(TIRAGE_CARACTERISTIQUES)
      .tirerCaracteristiques()
      .subscribe();
    const request = http.expectOne('/api/v1/rolls');
    subscription.unsubscribe();
    expect(request.cancelled).toBe(true);
  });
});

describe('Adaptateur des tests de jeu', () => {
  it('demande au lanceur les groupes et conserve les valeurs brutes', async () => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideHttpDiceRoller('/api/v1'),
        provideTirageTest(),
      ],
    });
    const http = TestBed.inject(HttpTestingController);
    const result = firstValueFrom(
      TestBed.inject(TIRAGE_TEST).tirerTest([
        { faces: 12, quantity: 2 },
        { faces: 6, quantity: 1 },
      ]),
    );
    const request = http.expectOne('/api/v1/rolls');
    expect(request.request.body).toEqual({
      groups: [
        { faces: 12, quantity: 2, modifier: 0 },
        { faces: 6, quantity: 1, modifier: 0 },
      ],
    });
    request.flush({
      groups: [
        { faces: 12, values: [11, 12], modifier: 0, total: 23 },
        { faces: 6, values: [6], modifier: 0, total: 6 },
      ],
      total: 29,
    });
    expect(await result).toEqual([[11, 12], [6]]);
    http.verify();
  });
});
