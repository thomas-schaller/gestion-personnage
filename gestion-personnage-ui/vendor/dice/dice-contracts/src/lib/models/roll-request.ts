import type { DiceType } from './dice-type.js';

export interface RollGroupRequest {
  readonly faces: DiceType;
  readonly quantity: number;
  readonly modifier: number;
}

export interface RollRequest {
  readonly groups: readonly RollGroupRequest[];
}

export function createRollRequest(request: RollRequest): RollRequest {
  return Object.freeze({
    groups: Object.freeze(request.groups.map((group) => Object.freeze({ ...group }))),
  });
}
