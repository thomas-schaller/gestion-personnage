export const DICE_ERROR_CODES = [
  'INVALID_REQUEST',
  'INVALID_GROUP_COUNT',
  'INVALID_QUANTITY',
  'UNSUPPORTED_DICE_TYPE',
  'INVALID_RESPONSE',
  'NETWORK_ERROR',
  'SERVER_ERROR',
  'TIMEOUT',
  'CANCELLED',
  'NATIVE_ERROR',
  'ANIMATION_ERROR',
  'INVALID_CONFIGURATION',
  'BUSY',
  'DISPOSED',
  'UNKNOWN_ERROR',
] as const;
export type DiceErrorCode = (typeof DICE_ERROR_CODES)[number];
export type DiceErrorParameters = Readonly<Record<string, string | number | boolean>>;
export class DiceError extends Error {
  readonly parameters: DiceErrorParameters;
  constructor(
    readonly code: DiceErrorCode,
    parameters: DiceErrorParameters = {},
    options?: ErrorOptions,
  ) {
    super(code, options);
    this.name = 'DiceError';
    this.parameters = Object.freeze({ ...parameters });
  }
}
export function normalizeDiceError(
  error: unknown,
  fallback: DiceErrorCode = 'UNKNOWN_ERROR',
): DiceError {
  if (error instanceof DiceError) return error;
  return new DiceError(fallback, {}, { cause: error });
}
