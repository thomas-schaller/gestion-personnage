// Contrats publics indépendants du transport et du framework.
export { createRollRequest } from './lib/models/roll-request.js';
export { type DiceType, type DiceBounds, DICE_TYPES, DICE_BOUNDS } from './lib/models/dice-type.js';
export type { RollRequest, RollGroupRequest } from './lib/models/roll-request.js';
export { createRollResult } from './lib/models/roll-result.js';
export type { RollResult, RollGroupResult } from './lib/models/roll-result.js';

export type { DiceRollerPort } from './lib/ports/dice-roller.port.js';
export type { DiceAnimationPort } from './lib/ports/dice-animation.port.js';

export { InvalidRollResponseError } from './lib/errors/invalid-roll-response.error.js';
export type { InvalidRollResponseParameters } from './lib/errors/invalid-roll-response.error.js';

export { DiceError, DICE_ERROR_CODES, normalizeDiceError } from './lib/errors/dice-error.js';
export type { DiceErrorCode, DiceErrorParameters } from './lib/errors/dice-error.js';
export {
  DICE_LIMITS,
  isRecord,
  isDiceType,
  validateRollRequest,
  parseRollResult,
} from './lib/validation/validation.js';
