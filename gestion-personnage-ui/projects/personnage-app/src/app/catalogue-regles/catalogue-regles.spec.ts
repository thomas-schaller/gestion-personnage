import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import {
  CapaciteRegle,
  providePersonnageHttp,
  RegleCatalogue,
} from '@thomas-schaller/personnage-core';
import { CatalogueRegles } from './catalogue-regles';

const base = 'https://personnage.example/api/v1/admin';
const capacites: CapaciteRegle[] = [
  {
    type: 'FIXED_VALUE',
    category: 'CREATION',
    parameters: { value: { minimum: 0, maximum: 100 } },
  },
  {
    type: 'ROLL_UNDER',
    category: 'SKILL_TEST',
    parameters: { faces: { allowedValues: [6, 100] } },
  },
];
const fixe: RegleCatalogue = {
  id: 'FIXE',
  name: 'Valeur fixe',
  category: 'CREATION',
  type: 'FIXED_VALUE',
  parameters: { value: 40 },
  version: 3,
};

describe('Catalogue des règles', () => {
  let fixture: ComponentFixture<CatalogueRegles>;
  let composant: CatalogueRegles;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        ...providePersonnageHttp('https://personnage.example'),
      ],
    });
    fixture = TestBed.createComponent(CatalogueRegles);
    composant = fixture.componentInstance;
    http = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
    http.expectOne(base + '/rules').flush([fixe]);
    http.expectOne(base + '/rule-types').flush(capacites);
    fixture.detectChanges();
  });

  afterEach(() => http.verify());

  it('filtre le catalogue et crée une règle au moyen des capacités publiées', () => {
    composant.recherche.set('absent');
    expect(composant.filtrees()).toEqual([]);
    composant.recherche.set('');
    composant.categorie.set('SKILL_TEST');
    expect(composant.filtrees()).toEqual([]);
    composant.categorie.set('');
    composant.ajouter();
    composant.changerIdentifiant('D100');
    composant.changerNom('Jet D100');
    composant.changerType('ROLL_UNDER');
    fixture.detectChanges();
    const selects = [
      ...fixture.nativeElement.querySelectorAll('fieldset select'),
    ] as HTMLSelectElement[];
    expect(Array.from(selects[1].options).map((o) => o.value)).toEqual(['', '6', '100']);
    expect(composant.valide()).toBe(false);
    composant.changerParametre('faces', '7');
    expect(composant.valide()).toBe(false);
    selects[1].value = '100';
    selects[1].dispatchEvent(new Event('change'));
    fixture.detectChanges();
    expect(composant.valide()).toBe(true);
    (fixture.nativeElement.querySelector('button[type=submit]') as HTMLButtonElement).click();
    const req = http.expectOne({ method: 'POST', url: base + '/rules' });
    expect(req.request.body).toEqual({
      id: 'D100',
      name: 'Jet D100',
      type: 'ROLL_UNDER',
      parameters: { faces: 100 },
    });
    req.flush({ ...req.request.body, category: 'SKILL_TEST', version: 0 });
    http.expectOne(base + '/rules/D100/references').flush([]);
    expect(composant.regles().map((r) => r.id)).toEqual(['D100', 'FIXE']);
    expect(composant.brouillon()?.version).toBe(0);
  });

  it('affiche les paramètres mémorisés et actualise la révision après modification', () => {
    const regle: RegleCatalogue = {
      id: 'TEST',
      name: 'Test',
      category: 'SKILL_TEST',
      type: 'ROLL_UNDER',
      parameters: { faces: 100 },
      version: 2,
    };
    composant.selectionner(regle);
    http.expectOne(base + '/rules/TEST/references').flush([]);
    fixture.detectChanges();
    const selects = [
      ...fixture.nativeElement.querySelectorAll('fieldset select'),
    ] as HTMLSelectElement[];
    expect(selects[0].value).toBe('ROLL_UNDER');
    expect(selects[1].value).toBe('100');
    selects[1].value = '6';
    selects[1].dispatchEvent(new Event('change'));
    composant.enregistrer();
    const req = http.expectOne({ method: 'PUT', url: base + '/rules/TEST' });
    expect(req.request.body).toEqual({
      version: 2,
      name: 'Test',
      type: 'ROLL_UNDER',
      parameters: { faces: 6 },
    });
    req.flush({ ...regle, version: 3, parameters: { faces: 6 } });
    http.expectOne(base + '/rules/TEST/references').flush([]);
    expect(composant.brouillon()?.version).toBe(3);
    expect(composant.succes()).toContain('enregistrée');
  });

  it('affiche la valeur numérique existante lors de la réouverture d’une règle', () => {
    composant.selectionner(fixe);
    http.expectOne(base + '/rules/FIXE/references').flush([]);
    fixture.detectChanges();
    const valeur = fixture.nativeElement.querySelector('input[type=number]') as HTMLInputElement;
    expect(valeur.value).toBe('40');
    valeur.value = '60';
    valeur.dispatchEvent(new Event('input'));
    fixture.detectChanges();
    expect(valeur.value).toBe('60');
  });

  it('protège la suppression tant que les références sont inconnues ou existantes', () => {
    composant.selectionner(fixe);
    expect(composant.supprimable()).toBe(false);
    http.expectOne(base + '/rules/FIXE/references').flush(['DEMO']);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('DEMO');
    expect(composant.supprimable()).toBe(false);
    composant.demanderSuppression();
    expect(composant.confirmation()).toBe(false);
    http.expectNone((r) => r.method === 'DELETE');
  });

  it('envoie la version exacte, conserve la saisie lors du conflit et interdit un nouvel écrasement', () => {
    composant.selectionner(fixe);
    http.expectOne(base + '/rules/FIXE/references').flush([]);
    composant.changerParametre('value', '50');
    composant.enregistrer();
    const req = http.expectOne({ method: 'PUT', url: base + '/rules/FIXE' });
    expect(req.request.body).toEqual({
      version: 3,
      name: 'Valeur fixe',
      type: 'FIXED_VALUE',
      parameters: { value: 50 },
    });
    req.flush({ detail: 'Conflit' }, { status: 409, statusText: 'Conflict' });
    expect(composant.brouillon()?.parameters['value']).toBe('50');
    expect(composant.conflit()).toBe(true);
    composant.enregistrer();
    http.expectNone((r) => r.method === 'PUT');
    composant.charger();
    http.expectOne(base + '/rules').flush([{ ...fixe, version: 4, parameters: { value: 45 } }]);
    http.expectOne(base + '/rule-types').flush(capacites);
    http.expectOne(base + '/rules/FIXE/references').flush([]);
    expect(composant.brouillon()?.version).toBe(4);
    expect(composant.conflit()).toBe(false);
  });

  it('demande confirmation, supprime avec la version et retire la règle de la liste', () => {
    composant.selectionner(fixe);
    http.expectOne(base + '/rules/FIXE/references').flush([]);
    composant.supprimer();
    http.expectNone((r) => r.method === 'DELETE');
    composant.demanderSuppression();
    composant.supprimer();
    http.expectOne({ method: 'DELETE', url: base + '/rules/FIXE?version=3' }).flush(null);
    expect(composant.regles()).toEqual([]);
    expect(composant.brouillon()).toBeNull();
  });

  it('affiche le refus serveur si une référence a été ajoutée entre la lecture et la suppression', () => {
    composant.selectionner(fixe);
    http.expectOne(base + '/rules/FIXE/references').flush([]);
    composant.demanderSuppression();
    composant.supprimer();
    http
      .expectOne({ method: 'DELETE', url: base + '/rules/FIXE?version=3' })
      .flush(
        { detail: 'La règle est encore référencée.' },
        { status: 422, statusText: 'Unprocessable Content' },
      );
    http.expectOne(base + '/rules/FIXE/references').flush(['DEMO']);
    expect(composant.erreur()).toContain('encore référencée');
    expect(composant.regles()).toEqual([fixe]);
    expect(composant.supprimable()).toBe(false);
  });

  it('évite qu’une ancienne réponse de références écrase la sélection actuelle', () => {
    composant.selectionner(fixe);
    const ancienne = http.expectOne(base + '/rules/FIXE/references');
    composant.selectionner({ ...fixe, id: 'AUTRE' });
    http.expectOne(base + '/rules/AUTRE/references').flush(['AUTRE_SYSTEME']);
    ancienne.flush([]);
    expect(composant.references()).toEqual(['AUTRE_SYSTEME']);
    expect(composant.supprimable()).toBe(false);
  });
});
