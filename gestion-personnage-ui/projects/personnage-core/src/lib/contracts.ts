export interface Lien {
  href: string;
  method: string;
}
export interface Schema {
  type?: string | string[];
  title?: string;
  enum?: (string | number | null)[];
  properties?: Record<string, Schema>;
  required?: string[];
  items?: Schema;
  prefixItems?: Schema[];
  'x-fixed-items'?: number;
  'x-add-label'?: string;
  'x-roll-values'?: number[];
  additionalProperties?: Schema | boolean;
  propertyNames?: Schema;
  minimum?: number;
  'x-labels'?: Record<string, string>;
  'x-choice-cards'?: boolean;
  'x-choice-list'?: boolean;
  'x-choice-groups'?: { label: string; values: string[] }[];
  'x-single-item'?: boolean;
  'x-hidden'?: boolean;
  'x-free-text'?: boolean;
  uniqueItems?: boolean;
  minItems?: number;
  maxItems?: number;
  description?: string;
  default?: unknown;
}
export interface Action extends Lien {
  id: string;
  label: string;
  requestSchema?: Schema;
  defaults: Record<string, unknown>;
  available?: boolean;
  stepIds?: string[];
}
export interface EtapeCreation {
  id: string;
  label: string;
  actionIds: string[];
  substeps?: EtapeCreation[];
  implemented?: boolean;
}
export interface Guide {
  system: string;
  name: string;
  links: Record<string, Lien>;
  actions: Record<string, Action>;
  options?: unknown;
  steps: EtapeCreation[];
  limitations: string[];
}
export interface Creation {
  id: string;
  name: string;
  system: string;
  version: number;
  status: string;
  links: Record<string, Lien>;
  actions: Record<string, Action>;
  nextActionIds: string[];
  nextStep?: string | null;
  data?: unknown;
}
