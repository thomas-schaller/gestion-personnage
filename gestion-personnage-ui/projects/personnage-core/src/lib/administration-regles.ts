import type { PersonnageApiPort } from './ports';

export interface ParametreRegle {
  minimum?: number;
  maximum?: number;
  allowedValues?: number[];
}

export interface CapaciteRegle {
  type: string;
  category: string;
  parameters: Record<string, ParametreRegle>;
}

export interface DefinitionRegle {
  name: string;
  type: string;
  parameters: Record<string, number>;
}

export interface RegleCatalogue extends DefinitionRegle {
  id: string;
  category: string;
  version: number;
}

/** Administration directe uniquement, distincte du parcours de création embarqué. */
export class AdministrationRegles {
  private readonly base = '/api/v1/admin';

  constructor(private readonly api: PersonnageApiPort) {}

  capacites() {
    return this.api.appeler<CapaciteRegle[]>({ href: this.base + '/rule-types', method: 'GET' });
  }

  lister() {
    return this.api.appeler<RegleCatalogue[]>({ href: this.base + '/rules', method: 'GET' });
  }

  references(id: string) {
    return this.api.appeler<string[]>({ href: this.route(id) + '/references', method: 'GET' });
  }

  creer(id: string, definition: DefinitionRegle) {
    return this.api.appeler<RegleCatalogue>(
      { href: this.base + '/rules', method: 'POST' },
      { id, ...definition },
    );
  }

  modifier(id: string, version: number, definition: DefinitionRegle) {
    return this.api.appeler<RegleCatalogue>(
      { href: this.route(id), method: 'PUT' },
      { version, ...definition },
    );
  }

  supprimer(id: string, version: number) {
    return this.api.appeler<void>({
      href: this.route(id) + '?version=' + encodeURIComponent(version),
      method: 'DELETE',
    });
  }

  private route(id: string) {
    return this.base + '/rules/' + encodeURIComponent(id);
  }
}
