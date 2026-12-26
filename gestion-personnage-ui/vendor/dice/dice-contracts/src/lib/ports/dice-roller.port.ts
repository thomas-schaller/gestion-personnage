import type { RollRequest } from '../models/roll-request.js';
import type { RollResult } from '../models/roll-result.js';

export interface DiceRollerPort {
  roll(request: RollRequest, signal: AbortSignal): Promise<RollResult>;
}
