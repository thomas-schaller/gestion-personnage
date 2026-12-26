import {
  DestroyRef,
  EnvironmentProviders,
  Injectable,
  InjectionToken,
  Provider,
  inject,
  makeEnvironmentProviders,
  signal,
} from '@angular/core';
import type { DiceAnimationPort, DiceRollerPort } from '@thomas-schaller/dice-contracts';
import { DiceRollerService, type DiceRollerOptions } from '@thomas-schaller/dice-application';
export const DICE_ROLLER = new InjectionToken<DiceRollerPort>('DICE_ROLLER');
export const DICE_ANIMATION = new InjectionToken<DiceAnimationPort>('DICE_ANIMATION');
export const DICE_OPTIONS = new InjectionToken<DiceRollerOptions>('DICE_OPTIONS', {
  factory: () => ({}),
});
export function provideDiceRoller(options: DiceRollerOptions = {}): EnvironmentProviders {
  return makeEnvironmentProviders([
    { provide: DICE_OPTIONS, useValue: Object.freeze({ ...options }) },
  ]);
}
@Injectable()
export class DiceRollerFacade {
  readonly service = inject(DiceRollerService);
  private readonly current = signal(this.service.state);
  readonly state = this.current.asReadonly();
  constructor() {
    const unsubscribe = this.service.subscribe((state) => this.current.set(state));
    inject(DestroyRef).onDestroy(() => {
      unsubscribe();
    });
  }
}
export function provideDiceRollerInstance(): Provider[] {
  return [
    {
      provide: DiceRollerService,
      useFactory: () => {
        const service = new DiceRollerService(
          inject(DICE_ROLLER),
          inject(DICE_ANIMATION),
          inject(DICE_OPTIONS),
        );
        inject(DestroyRef).onDestroy(() => service.dispose());
        return service;
      },
    },
    DiceRollerFacade,
  ];
}
