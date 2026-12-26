import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { providePersonnageHttp } from './http-adapter';
import { PERSONNAGE_API } from './ports';
describe('PersonnageHttpAdapter', () => {
  beforeEach(() =>
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        ...providePersonnageHttp('https://personnage.example'),
      ],
    }),
  );
  afterEach(() => TestBed.inject(HttpTestingController).verify());
  it('suit un lien publié et transmet la version', () => {
    const api = TestBed.inject(PERSONNAGE_API);
    api
      .appeler({ href: '/api/v1/character-creations/a', method: 'PATCH' }, { version: 3 })
      .subscribe();
    const req = TestBed.inject(HttpTestingController).expectOne(
      'https://personnage.example/api/v1/character-creations/a',
    );
    expect(req.request.method).toBe('PATCH');
    expect(req.request.body).toEqual({ version: 3 });
    req.flush({});
  });
  it.each([
    'https://external.example/api/v1',
    '//external.example/api/v1',
    '/api/v1/../../admin',
    '/api/v10',
  ])('refuse %s', (href) => {
    expect(() => TestBed.inject(PERSONNAGE_API).appeler({ href, method: 'GET' })).toThrow(
      'Lien API non autorisé',
    );
  });
});
