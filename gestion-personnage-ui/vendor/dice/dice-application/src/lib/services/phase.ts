import { DiceError, normalizeDiceError } from '@thomas-schaller/dice-contracts';
export function runPhase<T>(
  work: (signal: AbortSignal) => Promise<T>,
  controller: AbortController,
  timeoutMs: number,
  phase: string,
): Promise<T> {
  return new Promise<T>((resolve, reject) => {
    const signal = controller.signal;
    if (signal.aborted) {
      reject(new DiceError('CANCELLED'));
      return;
    }
    let settled = false;
    const finish = (action: () => void): void => {
      if (settled) return;
      settled = true;
      clearTimeout(timer);
      signal.removeEventListener('abort', abort);
      action();
    };
    const abort = (): void => finish(() => reject(new DiceError('CANCELLED', { phase })));
    signal.addEventListener('abort', abort, { once: true });
    const timer = setTimeout(() => {
      finish(() => reject(new DiceError('TIMEOUT', { phase })));
      controller.abort();
    }, timeoutMs);
    try {
      void work(signal).then(
        (value) => finish(() => resolve(value)),
        (error: unknown) =>
          finish(() =>
            reject(
              normalizeDiceError(
                error,
                phase === 'animation' ? 'ANIMATION_ERROR' : 'UNKNOWN_ERROR',
              ),
            ),
          ),
      );
    } catch (error) {
      finish(() =>
        reject(
          normalizeDiceError(error, phase === 'animation' ? 'ANIMATION_ERROR' : 'UNKNOWN_ERROR'),
        ),
      );
    }
  });
}
