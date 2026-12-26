import {
  DiceError,
  InvalidRollResponseError,
  isRecord,
  parseRollResult,
  type RollRequest,
  type RollResult,
} from '@thomas-schaller/dice-contracts';
export function validateResult(value: RollResult, request: RollRequest): RollResult {
  if (
    isRecord(value) &&
    Array.isArray(value.groups) &&
    value.groups.length !== request.groups.length
  ) {
    throw new InvalidRollResponseError({
      expectedGroupCount: request.groups.length,
      actualGroupCount: value.groups.length,
    });
  }
  const result = parseRollResult(value);
  let total = 0;
  result.groups.forEach((group, index) => {
    const expected = request.groups[index];
    if (
      !expected ||
      group.faces !== expected.faces ||
      group.modifier !== expected.modifier ||
      group.values.length !== expected.quantity
    )
      throw new DiceError('INVALID_RESPONSE', { groupIndex: index, reason: 'GROUP_MISMATCH' });
    const sum = group.values.reduce((acc, value) => acc + value, group.modifier);
    if (sum !== group.total)
      throw new DiceError('INVALID_RESPONSE', {
        groupIndex: index,
        reason: 'GROUP_TOTAL_MISMATCH',
      });
    total += group.total;
  });
  if (total !== result.total) throw new DiceError('INVALID_RESPONSE', { reason: 'TOTAL_MISMATCH' });
  return result;
}
