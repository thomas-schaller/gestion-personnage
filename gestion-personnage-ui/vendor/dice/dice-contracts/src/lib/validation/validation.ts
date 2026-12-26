import { DiceError } from '../errors/dice-error.js';
import { DICE_TYPES, DICE_BOUNDS, type DiceType } from '../models/dice-type.js';
import { createRollResult, type RollResult } from '../models/roll-result.js';
import type { RollRequest } from '../models/roll-request.js';

export const DICE_LIMITS = Object.freeze({
  minGroups: 1,
  maxGroups: 20,
  minQuantity: 1,
  maxQuantity: 100,
  minModifier: -2147483648,
  maxModifier: 2147483647,
});
export function isRecord(value: unknown): value is Record<string, unknown> {
  return typeof value === 'object' && value !== null && !Array.isArray(value);
}
function integer(value: unknown, min: number, max: number): value is number {
  return typeof value === 'number' && Number.isSafeInteger(value) && value >= min && value <= max;
}
export function isDiceType(value: unknown): value is DiceType {
  return typeof value === 'number' && DICE_TYPES.some((faces) => faces === value);
}
export function validateRollRequest(value: unknown): asserts value is RollRequest {
  if (!isRecord(value) || !Array.isArray(value['groups'])) throw new DiceError('INVALID_REQUEST');
  const groups: unknown[] = value['groups'];
  if (groups.length < 1 || groups.length > 20) throw new DiceError('INVALID_GROUP_COUNT');
  Array.from(groups).forEach((group: unknown, index) => {
    if (!isRecord(group)) throw new DiceError('INVALID_REQUEST', { groupIndex: index });
    if (!isDiceType(group['faces']))
      throw new DiceError('UNSUPPORTED_DICE_TYPE', { groupIndex: index });
    if (!integer(group['quantity'], 1, 100))
      throw new DiceError('INVALID_QUANTITY', { groupIndex: index });
    if (!integer(group['modifier'], DICE_LIMITS.minModifier, DICE_LIMITS.maxModifier))
      throw new DiceError('INVALID_REQUEST', { groupIndex: index, field: 'modifier' });
  });
}
export function parseRollResult(value: unknown): RollResult {
  const invalid = (): never => {
    throw new DiceError('INVALID_RESPONSE');
  };
  if (!isRecord(value) || !Array.isArray(value['groups']) || !Number.isSafeInteger(value['total']))
    return invalid();
  const groups: unknown[] = value['groups'];
  if (groups.length < 1 || groups.length > 20) return invalid();
  const parsed = Array.from(groups).map((group: unknown) => {
    if (!isRecord(group)) return invalid();
    const faces = group['faces'];
    const values: unknown = group['values'];
    const modifier = group['modifier'];
    const total = group['total'];
    if (
      !isDiceType(faces) ||
      !Array.isArray(values) ||
      values.length < 1 ||
      values.length > 100 ||
      !integer(modifier, DICE_LIMITS.minModifier, DICE_LIMITS.maxModifier) ||
      typeof total !== 'number' ||
      !Number.isSafeInteger(total)
    )
      return invalid();
    const bounds = DICE_BOUNDS[faces];
    const numbers = Array.from(values).map((entry: unknown) => {
      return integer(entry, bounds.minValue, bounds.maxValue) ? entry : invalid();
    });
    return { faces, values: numbers, modifier, total };
  });
  return createRollResult({ groups: parsed, total: value['total'] as number });
}
