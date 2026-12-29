import { TestBed } from '@angular/core/testing';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { appConfig } from './app.config';
import { Action, Creation, Guide } from '@thomas-schaller/personnage-core';
import { App } from './app';
describe('Personnage-app', () => {
  it('demande le nom ou une référence avant d’ouvrir le parcours', () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    const bouton = fixture.nativeElement.querySelector('button[type=submit]') as HTMLButtonElement;
    expect(bouton.disabled).toBe(true);
    fixture.componentInstance.nom.set('Arthur');
    fixture.detectChanges();
    expect(bouton.disabled).toBe(false);
  });
});

describe('Application autonome avec ses adaptateurs réels', () => {
  let http: HttpTestingController;
  const self = '/api/v1/character-creations/c';
  const action: Action = {
    id: 'set-attributes',
    label: 'Répartir',
    href: self + '/attributes',
    method: 'PUT',
    defaults: { version: 3 },
    available: true,
    stepIds: ['GENERER_VALEURS', 'ATTRIBUER_VALEURS'],
    requestSchema: {
      type: 'object',
      properties: {
        dnd: {
          type: 'object',
          properties: {
            methode: { type: 'string', enum: ['TABLEAU_STANDARD', 'TIRAGE_AUX_DES'] },
            scores: {
              type: 'object',
              propertyNames: {
                enum: ['FORCE', 'DEXTERITE', 'CONSTITUTION', 'INTELLIGENCE', 'SAGESSE', 'CHARISME'],
              },
              additionalProperties: { type: 'integer' },
            },
            bonuses: {
              type: 'object',
              propertyNames: { enum: ['FORCE', 'CONSTITUTION'] },
              additionalProperties: { type: 'integer' },
            },
            tirages: { type: 'array', items: { type: 'array', items: { type: 'integer' } } },
          },
        },
      },
    },
  };
  const creation: Creation = {
    id: 'c',
    name: 'Arthur',
    system: 'DND_2024',
    version: 3,
    status: 'DRAFT',
    links: { self: { href: self, method: 'GET' }, guide: { href: self + '/guide', method: 'GET' } },
    actions: { 'set-attributes': action },
    nextActionIds: ['set-attributes'],
    nextStep: 'GENERER_VALEURS',
    data: { abilities: { methode: 'TABLEAU_STANDARD', bonuses: { FORCE: 2, CONSTITUTION: 1 } } },
  };
  const guide: Guide = {
    system: 'DND_2024',
    name: 'D&D',
    links: {},
    actions: creation.actions,
    limitations: [],
    steps: [
      { id: 'GENERER_VALEURS', label: 'Générer', actionIds: ['set-attributes'] },
      { id: 'ATTRIBUER_VALEURS', label: 'Attribuer', actionIds: ['set-attributes'] },
    ],
  };
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [...appConfig.providers, provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
  });
  afterEach(() => http.verify());
  it('ouvre un brouillon, lance les dés via dice-app et les affiche sans écrire sur personnage', async () => {
    const fixture = TestBed.createComponent(App);
    fixture.componentInstance.reference.set('c');
    fixture.detectChanges();
    (fixture.nativeElement.querySelector('button[type=submit]') as HTMLButtonElement).click();
    fixture.detectChanges();
    http.expectOne(window.location.origin + self).flush(creation);
    await Promise.resolve();
    await Promise.resolve();
    http.expectOne(window.location.origin + self + '/guide').flush(guide);
    await fixture.whenStable();
    const selects = [
      ...fixture.nativeElement.querySelectorAll('app-fiche-externe form select'),
    ] as HTMLSelectElement[];
    const methode = selects.find((s) =>
      Array.from(s.options).some((o) => o.textContent?.trim() === 'Tirage aux dés'),
    );
    expect(methode).toBeDefined();
    methode!.value = Array.from(methode!.options).find(
      (o) => o.textContent?.trim() === 'Tirage aux dés',
    )!.value;
    methode!.dispatchEvent(new Event('change'));
    await fixture.whenStable();
    const bouton = (
      [...fixture.nativeElement.querySelectorAll('button')] as HTMLButtonElement[]
    ).find((b) => b.textContent?.trim() === 'Lancer les dés');
    expect(bouton).toBeDefined();
    bouton!.click();
    const request = http.expectOne('/api/v1/rolls');
    const groups = Array.from({ length: 6 }, () => ({
      faces: 6,
      values: [6, 5, 4, 1],
      modifier: 0,
      total: 16,
    }));
    request.flush({ groups, total: 96 });
    await fixture.whenStable();
    expect(
      fixture.nativeElement.querySelectorAll('[aria-label="Résultats des dés"] li').length,
    ).toBe(6);
    expect(fixture.nativeElement.textContent).toContain('6 + 5 + 4 + 1 → 15');
    http.expectNone((r) => r.method !== 'GET');
    expect(fixture.nativeElement.querySelector('button[type=submit]').disabled).toBe(true);
  });
});
