export type DiceType = 4 | 6 | 8 | 10 | 12 | 20 | 100;
export const DICE_TYPES: readonly DiceType[] = Object.freeze([4, 6, 8, 10, 12, 20, 100]);
export interface DiceBounds {
  readonly minValue: number;
  readonly maxValue: number;
}

export const DICE_BOUNDS: Readonly<Record<DiceType, DiceBounds>> = Object.freeze({
  4: Object.freeze({ minValue: 1, maxValue: 4 }),
  6: Object.freeze({ minValue: 1, maxValue: 6 }),
  8: Object.freeze({ minValue: 1, maxValue: 8 }),
  10: Object.freeze({ minValue: 0, maxValue: 9 }),
  12: Object.freeze({ minValue: 1, maxValue: 12 }),
  20: Object.freeze({ minValue: 1, maxValue: 20 }),
  100: Object.freeze({ minValue: 0, maxValue: 99 }),
});
