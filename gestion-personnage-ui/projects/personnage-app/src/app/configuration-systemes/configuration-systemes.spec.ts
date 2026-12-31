import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import {
  providePersonnageHttp,
  PublicationSysteme,
  RegleCatalogue,
  SystemeAdministratif,
} from '@thomas-schaller/personnage-core';
import { ConfigurationSystemes } from './configuration-systemes';

const admin = 'https://personnage.example/api/v1/admin';
const base = admin + '/rule-systems';
const regles: RegleCatalogue[] = [
  {
    id: 'GEN',
    name: 'Génération',
    category: 'CREATION',
    type: 'GENERATE_DICE',
    parameters: { faces: 6, quantity: 4, keep: 3 },
    version: 1,
  },
  {
    id: 'FIXE',
    name: 'Fixe',
    category: 'CREATION',
    type: 'FIXED_VALUE',
    parameters: { value: 40 },
    version: 0,
  },
  {
    id: 'D20',
    name: 'D20',
    category: 'ATTRIBUTE_TEST',
    type: 'ROLL_AGAINST_DIFFICULTY',
    parameters: { faces: 20, defaultDifficulty: 15 },
    version: 0,
  },
  {
    id: 'D100',
    name: 'D100',
    category: 'SKILL_TEST',
    type: 'ROLL_UNDER',
    parameters: { faces: 100 },
    version: 0,
  },
];
const historique: SystemeAdministratif = {
  id: 'DND_2024',
  name: 'D&D',
  readOnly: true,
  status: 'HISTORICAL',
};
const brouillon: SystemeAdministratif = {
  id: 'DEMO',
  name: 'Démo',
  readOnly: false,
  status: 'DRAFT',
  version: 2,
  publishedVersion: 0,
  attributes: [
    { id: 'FORCE', label: 'Force', minimum: 3, maximum: 18, creationRule: 'GEN', testRule: 'D20' },
  ],
  skills: [
    {
      id: 'EXPLORATION',
      label: 'Exploration',
      minimum: 0,
      maximum: 100,
      creationRule: 'FIXE',
      testRule: 'D100',
    },
  ],
};
const publication: PublicationSysteme = {
  id: 'DEMO',
  name: 'Démo',
  number: 1,
  attributes: brouillon.attributes!,
  skills: brouillon.skills!,
  rules: regles.map(({ id, name, category, type, parameters }) => ({
    id,
    name,
    category,
    type,
    parameters,
  })),
};
const publie: SystemeAdministratif = {
  ...brouillon,
  status: 'PUBLISHED',
  version: 3,
  publishedVersion: 1,
};

describe('Configuration des systèmes', () => {
  let fixture: ComponentFixture<ConfigurationSystemes>;
  let composant: ConfigurationSystemes;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        ...providePersonnageHttp('https://personnage.example'),
      ],
    });
    fixture = TestBed.createComponent(ConfigurationSystemes);
    composant = fixture.componentInstance;
    http = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
    http.expectOne(base).flush([historique, brouillon]);
    http.expectOne(admin + '/rules').flush(regles);
    fixture.detectChanges();
  });

  afterEach(() => http.verify());

  it('protège les systèmes historiques et ne propose aucune édition', () => {
    composant.selectionner(historique);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('historique');
    expect(fixture.nativeElement.querySelector('form')).toBeNull();
    expect(composant.modifiable()).toBe(false);
    composant.enregistrer();
    http.expectNone((r) => r.method !== 'GET');
  });

  it('crée un brouillon incomplet sans publication implicite', () => {
    composant.ajouter();
    composant.changerIdentifiant('nouveau');
    composant.changerNom('Nouveau');
    expect(composant.valide()).toBe(false);
    composant.changerIdentifiant('NOUVEAU');
    expect(composant.valide()).toBe(true);
    composant.enregistrer();
    const req = http.expectOne({ method: 'POST', url: base });
    expect(req.request.body).toEqual({
      id: 'NOUVEAU',
      name: 'Nouveau',
      attributes: [],
      skills: [],
    });
    req.flush({
      ...req.request.body,
      readOnly: false,
      status: 'DRAFT',
      version: 0,
      publishedVersion: 0,
    });
    expect(composant.peutPublier()).toBe(false);
    http.expectNone((r) => r.url.endsWith('/publish'));
  });

  it('propose seulement les catégories compatibles et restitue les sélections existantes', () => {
    composant.selectionner(brouillon);
    fixture.detectChanges();
    const selects = [
      ...fixture.nativeElement.querySelectorAll('fieldset select'),
    ] as HTMLSelectElement[];
    expect(selects.map((s) => Array.from(s.options).map((o) => o.value))).toEqual([
      ['', 'GEN', 'FIXE'],
      ['', 'D20'],
      ['', 'GEN', 'FIXE'],
      ['', 'D100'],
    ]);
    expect(selects.map((s) => s.value)).toEqual(['GEN', 'D20', 'FIXE', 'D100']);
    expect(composant.associationsCompletes()).toBe(true);
    selects[1].value = '';
    selects[1].dispatchEvent(new Event('change'));
    expect(composant.associationsCompletes()).toBe(false);
    expect(composant.peutPublier()).toBe(false);
  });

  it('enregistre les champs avec la révision technique et ne publie pas', () => {
    composant.selectionner(brouillon);
    composant.changerChamp('attributes', 0, 'maximum', '');
    expect(composant.valide()).toBe(false);
    composant.changerChamp('attributes', 0, 'maximum', '20');
    composant.ajouterChamp('skills');
    expect(composant.valide()).toBe(false);
    composant.retirerChamp('skills', 1);
    expect(composant.valide()).toBe(true);
    expect(composant.peutPublier()).toBe(false);
    composant.enregistrer();
    const req = http.expectOne({ method: 'PUT', url: base + '/DEMO' });
    expect(req.request.body).toEqual({
      version: 2,
      name: 'Démo',
      attributes: [{ ...brouillon.attributes![0], maximum: 20 }],
      skills: brouillon.skills,
    });
    req.flush({ ...brouillon, version: 3, attributes: req.request.body.attributes });
    expect(composant.selection()?.version).toBe(3);
    expect(composant.selection()?.publishedVersion).toBe(0);
    expect(composant.peutPublier()).toBe(true);
    http.expectNone((r) => r.url.endsWith('/publish'));
  });

  it('publie après confirmation et relit la nouvelle révision', () => {
    composant.selectionner(brouillon);
    composant.publier();
    http.expectNone(base + '/DEMO/publish');
    composant.demanderPublication();
    composant.publier();
    const req = http.expectOne({ method: 'POST', url: base + '/DEMO/publish' });
    expect(req.request.body).toEqual({ version: 2 });
    req.flush(publication);
    expect(composant.peutPublier()).toBe(false);
    http.expectOne(base + '/DEMO').flush(publie);
    expect(composant.selection()?.version).toBe(3);
    expect(composant.instantane()).toEqual(publication);
    expect(composant.succes()).toContain('Version 1 publiée');
  });

  it('ne répète pas la publication si la relecture échoue', () => {
    composant.selectionner(brouillon);
    composant.demanderPublication();
    composant.publier();
    http.expectOne(base + '/DEMO/publish').flush(publication);
    http.expectOne(base + '/DEMO').flush(null, { status: 503, statusText: 'Unavailable' });
    expect(composant.aRelire()).toBe(true);
    expect(composant.peutPublier()).toBe(false);
    expect(composant.instantane()).toEqual(publication);
    composant.demanderPublication();
    composant.publier();
    http.expectNone(base + '/DEMO/publish');
  });

  it('conserve la saisie lors du conflit et interdit une nouvelle écriture', () => {
    composant.selectionner(brouillon);
    composant.changerNom('Modifié');
    composant.enregistrer();
    http
      .expectOne({ method: 'PUT', url: base + '/DEMO' })
      .flush(null, { status: 409, statusText: 'Conflict' });
    expect(composant.brouillon()?.name).toBe('Modifié');
    expect(composant.aRelire()).toBe(true);
    composant.enregistrer();
    http.expectNone((r) => r.method === 'PUT');
  });

  it('affiche une validation de publication refusée par le domaine sans consommer de version', () => {
    composant.selectionner(brouillon);
    composant.demanderPublication();
    composant.publier();
    http
      .expectOne(base + '/DEMO/publish')
      .flush(
        { detail: 'Règle de création hors des bornes' },
        { status: 422, statusText: 'Unprocessable Content' },
      );
    expect(composant.erreur()).toContain('hors des bornes');
    expect(composant.selection()?.publishedVersion).toBe(0);
    expect(composant.selection()?.version).toBe(2);
  });

  it('archive avec confirmation et conserve la consultation des instantanés', () => {
    composant.selectionner(publie);
    composant.demanderArchivage();
    composant.archiver();
    const req = http.expectOne({ method: 'POST', url: base + '/DEMO/archive' });
    expect(req.request.body).toEqual({ version: 3 });
    req.flush({ ...publie, version: 4, status: 'ARCHIVED' });
    expect(composant.modifiable()).toBe(false);
    expect(composant.peutPublier()).toBe(false);
    composant.lirePublication();
    http.expectOne(base + '/DEMO/versions/1').flush(publication);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Instantané publié');
    expect(fixture.nativeElement.textContent).toContain('Génération (GEN)');
  });
});
