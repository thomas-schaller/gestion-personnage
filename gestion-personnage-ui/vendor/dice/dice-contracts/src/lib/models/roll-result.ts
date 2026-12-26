import type { DiceType } from './dice-type.js';

export interface RollGroupResult {
  readonly faces: DiceType;
  readonly values: readonly number[];
  readonly modifier: number;
  readonly total: number;
}

export interface RollResult {
  readonly groups: readonly RollGroupResult[];
  readonly total: number;
}

export function createRollResult(result: RollResult): RollResult {
  return Object.freeze({
    total: result.total,
    groups: Object.freeze(
      result.groups.map((group) =>
        Object.freeze({ ...group, values: Object.freeze([...group.values]) }),
      ),
    ),
  });
}
