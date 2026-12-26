import {
  createRollRequest,
  DiceError,
  normalizeDiceError,
  validateRollRequest,
  type DiceAnimationPort,
  type DiceRollerPort,
  type RollRequest,
  type RollResult,
} from '@thomas-schaller/dice-contracts';
import { validateResult } from './validate-result.js';
import { runPhase } from './phase.js';
export type RollPhase = 'IDLE' | 'ROLLING' | 'ANIMATING' | 'COMPLETED' | 'FAILED' | 'CANCELLED';
export interface RollState {
  readonly phase: RollPhase;
  readonly result: RollResult | null;
  readonly error: DiceError | null;
  readonly warning: DiceError | null;
}
export interface DiceRollerOptions {
  readonly engineTimeoutMs?: number;
  readonly animationTimeoutMs?: number;
}
interface Operation {
  engine: AbortController;
  animation: AbortController;
  skipped: boolean;
}
const initialState = (): RollState =>
  Object.freeze({ phase: 'IDLE', result: null, error: null, warning: null });
export class DiceRollerService {
  private current = initialState();
  private readonly listeners = new Set<(state: RollState) => void>();
  private active: Operation | undefined;
  private disposed = false;
  private readonly engineTimeoutMs: number;
  private readonly animationTimeoutMs: number;
  constructor(
    private readonly engine: DiceRollerPort,
    private readonly animation: DiceAnimationPort,
    options: DiceRollerOptions = {},
  ) {
    this.engineTimeoutMs = options.engineTimeoutMs ?? 6000;
    this.animationTimeoutMs = options.animationTimeoutMs ?? 6000;
    if (
      ![this.engineTimeoutMs, this.animationTimeoutMs].every(
        (value) => Number.isFinite(value) && value > 0,
      )
    )
      throw new DiceError('INVALID_CONFIGURATION', { field: 'timeout' });
  }
  get state(): RollState {
    return this.current;
  }
  subscribe(listener: (state: RollState) => void): () => void {
    if (this.disposed) throw new DiceError('DISPOSED');
    this.listeners.add(listener);
    return () => this.listeners.delete(listener);
  }
  private publish(change: Partial<RollState>): void {
    if (this.disposed) return;
    this.current = Object.freeze({ ...this.current, ...change });
    for (const listener of this.listeners) {
      try {
        listener(this.current);
      } catch {
        /* An observer cannot interrupt the operation. */
      }
    }
  }
  async roll(request: RollRequest): Promise<RollResult> {
    if (this.disposed) throw new DiceError('DISPOSED');
    if (this.active) throw new DiceError('BUSY');
    try {
      validateRollRequest(request);
    } catch (error) {
      const normalized = normalizeDiceError(error, 'INVALID_REQUEST');
      this.publish({ phase: 'FAILED', error: normalized, warning: null });
      throw normalized;
    }
    const input = createRollRequest(request);
    const operation: Operation = {
      engine: new AbortController(),
      animation: new AbortController(),
      skipped: false,
    };
    this.active = operation;
    this.publish({ phase: 'ROLLING', error: null, warning: null });
    try {
      const received = await runPhase(
        (signal) => this.engine.roll(input, signal),
        operation.engine,
        this.engineTimeoutMs,
        'engine',
      );
      if (this.active !== operation || this.disposed) throw new DiceError('CANCELLED');
      const result = validateResult(received, input);
      this.publish({ phase: 'ANIMATING', result });
      let warning: DiceError | null = null;
      try {
        await runPhase(
          (signal) => this.animation.animate(result, signal),
          operation.animation,
          this.animationTimeoutMs,
          'animation',
        );
      } catch (error) {
        if (!operation.skipped) warning = normalizeDiceError(error, 'ANIMATION_ERROR');
      }
      if (this.active !== operation || this.disposed) throw new DiceError('CANCELLED');
      this.publish({ phase: 'COMPLETED', warning });
      return result;
    } catch (error) {
      const normalized = normalizeDiceError(error);
      if (this.active === operation)
        this.publish({
          phase: normalized.code === 'CANCELLED' ? 'CANCELLED' : 'FAILED',
          error: normalized,
        });
      throw normalized;
    } finally {
      if (this.active === operation) this.active = undefined;
    }
  }
  cancel(): void {
    if (this.current.phase === 'ROLLING') this.active?.engine.abort();
    else this.skipAnimation();
  }
  skipAnimation(): void {
    if (this.current.phase !== 'ANIMATING' || !this.active) return;
    this.active.skipped = true;
    this.active.animation.abort();
  }
  reset(): void {
    const operation = this.active;
    this.active = undefined;
    operation?.engine.abort();
    operation?.animation.abort();
    this.publish(initialState());
  }
  dispose(): void {
    this.disposed = true;
    this.listeners.clear();
    this.active?.engine.abort();
    this.active?.animation.abort();
  }
}
