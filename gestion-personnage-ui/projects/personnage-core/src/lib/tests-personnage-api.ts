import type { PersonnageApiPort } from './ports';
import type {
  CatalogueTestsPersonnage,
  DemandeTestPersonnage,
  PreparationTestPersonnage,
  ResolutionTestPersonnage,
  ResultatTestPersonnage,
} from './tests-personnage';

/** Utilisable avec l'adaptateur HTTP direct ou le relais de l'application hôte. */
export class TestsPersonnageApi {
  private readonly route: string;
  constructor(
    private readonly api: PersonnageApiPort,
    creationId: string,
  ) {
    this.route = '/api/v1/character-creations/' + encodeURIComponent(creationId) + '/tests';
  }

  consulter() {
    return this.api.appeler<CatalogueTestsPersonnage>({ href: this.route, method: 'GET' });
  }

  preparer(demande: DemandeTestPersonnage) {
    return this.api.appeler<PreparationTestPersonnage>(
      { href: this.route + '/prepare', method: 'POST' },
      demande,
    );
  }

  resoudre(resolution: ResolutionTestPersonnage) {
    return this.api.appeler<ResultatTestPersonnage>(
      { href: this.route + '/resolve', method: 'POST' },
      resolution,
    );
  }
}
