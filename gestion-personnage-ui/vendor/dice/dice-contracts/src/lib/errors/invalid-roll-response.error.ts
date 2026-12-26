import { DiceError } from './dice-error.js';
export interface InvalidRollResponseParameters {
  readonly expectedGroupCount: number;
  readonly actualGroupCount: number;
}
export class InvalidRollResponseError extends DiceError {
  constructor(parameters: InvalidRollResponseParameters) {
    super('INVALID_RESPONSE', { ...parameters });
    this.name = 'InvalidRollResponseError';
  }
}
