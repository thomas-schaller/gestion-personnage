import type { RollResult } from '../models/roll-result.js';

export interface DiceAnimationPort {
  animate(result: RollResult, signal: AbortSignal): Promise<void>;
}
