import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { providePersonnageHttp } from './http-adapter';
import { PERSONNAGE_API } from './ports';
import { TestsPersonnageApi } from './tests-personnage-api';
import { firstValueFrom } from 'rxjs';

describe('Contrat des tests de personnage', () => {
  const url = 'https://personnage.example/api/v1/character-creations/fiche/tests';
  const demande = { version: 7, test: 'sauvegarde:FORCE', options: { mode: 'avantage' } };
  let api: TestsPersonnageApi;
  let http: HttpTestingController;
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        ...providePersonnageHttp('https://personnage.example'),
      ],
    });
    api = new TestsPersonnageApi(TestBed.inject(PERSONNAGE_API), 'fiche');
    http = TestBed.inject(HttpTestingController);
  });
  afterEach(() => http.verify());
  it('consulte le catalogue du serveur', async () => {
    const resultat = firstValueFrom(api.consulter());
    const req = http.expectOne(url);
    expect(req.request.method).toBe('GET');
    const catalogue = {
      version: 7,
      tests: [{ id: 'opaque', libelle: 'Test', categorie: 'Catégorie', options: [] }],
    };
    req.flush(catalogue);
    expect(await resultat).toEqual(catalogue);
  });
  it('transmet la demande, conserve les groupes et interprète uniquement la réponse serveur', async () => {
    const preparation = firstValueFrom(api.preparer(demande));
    const req = http.expectOne(url + '/prepare');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(demande);
    const plan = { version: 7, test: demande.test, groupes: [{ faces: 20, quantity: 2 }] };
    req.flush(plan);
    expect(await preparation).toEqual(plan);
    const resolution = { demande, des: [[2, 19]] };
    const resultat = firstValueFrom(api.resoudre(resolution));
    const req2 = http.expectOne(url + '/resolve');
    expect(req2.request.body).toEqual(resolution);
    const reponse = {
      total: 26,
      reussite: true,
      description: 'Résultat serveur',
      details: { bonusFiche: '7' },
    };
    req2.flush(reponse);
    expect(await resultat).toEqual(reponse);
  });
  it('propage les conflits sans refaire un tirage', async () => {
    const resultat = firstValueFrom(api.resoudre({ demande, des: [[2, 19]] }));
    http
      .expectOne(url + '/resolve')
      .flush({ detail: 'Version périmée' }, { status: 409, statusText: 'Conflict' });
    await expect(resultat).rejects.toMatchObject({ status: 409 });
  });
});
