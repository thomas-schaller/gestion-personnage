import { EnvironmentProviders, inject, makeEnvironmentProviders } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { firstValueFrom, fromEvent, takeUntil, timeout, TimeoutError } from 'rxjs';
import { DICE_ROLLER } from '@thomas-schaller/dice-angular';
import {
  DiceError,
  DICE_ERROR_CODES,
  isRecord,
  normalizeDiceError,
  parseRollResult,
  validateRollRequest,
  type DiceErrorParameters,
  type DiceRollerPort,
  type RollRequest,
  type RollResult,
} from '@thomas-schaller/dice-contracts';
interface RollRequestDto {
  groups: { faces: number; quantity: number; modifier: number }[];
}
export function normalizeBaseUrl(baseUrl: string): string {
  if (
    !baseUrl ||
    baseUrl.trim() !== baseUrl ||
    baseUrl.startsWith('//') ||
    baseUrl.includes('\\') ||
    baseUrl.includes('?') ||
    baseUrl.includes('#')
  )
    throw new DiceError('INVALID_CONFIGURATION', { field: 'baseUrl' });
  let parsed: URL;
  try {
    parsed = new URL(baseUrl, 'https://dice.invalid');
  } catch {
    throw new DiceError('INVALID_CONFIGURATION', { field: 'baseUrl' });
  }
  if (
    (!baseUrl.startsWith('/') && !/^https?:\/\//i.test(baseUrl)) ||
    !['http:', 'https:'].includes(parsed.protocol) ||
    parsed.username ||
    parsed.password ||
    parsed.search ||
    parsed.hash
  )
    throw new DiceError('INVALID_CONFIGURATION', { field: 'baseUrl' });
  return baseUrl.replace(/\/+$/, '');
}
function parameters(value: unknown): DiceErrorParameters {
  if (!isRecord(value)) return {};
  return Object.fromEntries(
    Object.entries(value).filter((entry): entry is [string, string | number | boolean] =>
      ['string', 'number', 'boolean'].includes(typeof entry[1]),
    ),
  );
}
export class HttpDiceRollerAdapter implements DiceRollerPort {
  private readonly baseUrl: string;
  constructor(
    private readonly http: HttpClient,
    baseUrl: string,
    private readonly timeoutMs = 5000,
  ) {
    this.baseUrl = normalizeBaseUrl(baseUrl);
    if (!Number.isFinite(timeoutMs) || timeoutMs <= 0)
      throw new DiceError('INVALID_CONFIGURATION', { field: 'timeoutMs' });
  }
  async roll(request: RollRequest, signal: AbortSignal): Promise<RollResult> {
    if (signal.aborted) throw new DiceError('CANCELLED');
    validateRollRequest(request);
    const body: RollRequestDto = { groups: request.groups.map((group) => ({ ...group })) };
    try {
      const response = await firstValueFrom(
        this.http
          .post<unknown>(this.baseUrl + '/rolls', body)
          .pipe(timeout({ first: this.timeoutMs }), takeUntil(fromEvent(signal, 'abort'))),
      );
      return parseRollResult(response);
    } catch (error) {
      if (signal.aborted) throw new DiceError('CANCELLED', {}, { cause: error });
      if (error instanceof TimeoutError)
        throw new DiceError('TIMEOUT', { phase: 'http' }, { cause: error });
      if (error instanceof HttpErrorResponse) {
        const payload: unknown = error.error;
        if (isRecord(payload)) {
          const code = DICE_ERROR_CODES.find((code) => code === payload['code']);
          if (code) throw new DiceError(code, parameters(payload['parameters']), { cause: error });
        }
        // Legacy ProblemDetail has no code: status is used, never its human-readable detail.
        throw new DiceError(
          error.status === 0
            ? 'NETWORK_ERROR'
            : error.status >= 500
              ? 'SERVER_ERROR'
              : 'INVALID_REQUEST',
          { status: error.status },
          { cause: error },
        );
      }
      throw normalizeDiceError(error);
    }
  }
}
export function provideHttpDiceRoller(baseUrl: string, timeoutMs = 5000): EnvironmentProviders {
  const normalized = normalizeBaseUrl(baseUrl);
  return makeEnvironmentProviders([
    {
      provide: DICE_ROLLER,
      useFactory: () => new HttpDiceRollerAdapter(inject(HttpClient), normalized, timeoutMs),
    },
  ]);
}
