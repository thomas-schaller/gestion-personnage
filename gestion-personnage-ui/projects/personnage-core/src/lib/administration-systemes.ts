import type { PersonnageApiPort } from './ports';
import type { DefinitionRegle } from './administration-regles';

export interface ChampConfigurable {
  id: string;
  label: string;
  minimum: number;
  maximum: number;
  creationRule?: string | null;
  testRule?: string | null;
}

export interface DefinitionSysteme {
  name: string;
  attributes: ChampConfigurable[];
  skills: ChampConfigurable[];
}

export interface SystemeAdministratif {
  id: string;
  name: string;
  readOnly: boolean;
  status: 'DRAFT' | 'PUBLISHED' | 'ARCHIVED' | 'HISTORICAL';
  version?: number;
  publishedVersion?: number;
  attributes?: ChampConfigurable[];
  skills?: ChampConfigurable[];
}

export interface PublicationSysteme extends DefinitionSysteme {
  id: string;
  number: number;
  rules: (DefinitionRegle & { id: string; category: string })[];
}

/** Administration directe ; ne rend pas les systèmes configurables jouables. */
export class AdministrationSystemes {
  private readonly base = '/api/v1/admin/rule-systems';

  constructor(private readonly api: PersonnageApiPort) {}

  lister() {
    return this.api.appeler<SystemeAdministratif[]>({ href: this.base, method: 'GET' });
  }

  consulter(id: string) {
    return this.api.appeler<SystemeAdministratif>({ href: this.route(id), method: 'GET' });
  }

  creer(id: string, definition: DefinitionSysteme) {
    return this.api.appeler<SystemeAdministratif>(
      { href: this.base, method: 'POST' },
      { id, ...definition },
    );
  }

  modifier(id: string, version: number, definition: DefinitionSysteme) {
    return this.api.appeler<SystemeAdministratif>(
      { href: this.route(id), method: 'PUT' },
      { version, ...definition },
    );
  }

  publier(id: string, version: number) {
    return this.api.appeler<PublicationSysteme>(
      { href: this.route(id) + '/publish', method: 'POST' },
      { version },
    );
  }

  publication(id: string, numero: number) {
    return this.api.appeler<PublicationSysteme>({
      href: this.route(id) + '/versions/' + encodeURIComponent(numero),
      method: 'GET',
    });
  }

  archiver(id: string, version: number) {
    return this.api.appeler<SystemeAdministratif>(
      { href: this.route(id) + '/archive', method: 'POST' },
      { version },
    );
  }

  private route(id: string) {
    return this.base + '/' + encodeURIComponent(id);
  }
}
