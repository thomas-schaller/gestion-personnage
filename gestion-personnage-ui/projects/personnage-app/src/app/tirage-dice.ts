import { inject, Provider } from '@angular/core';
import { DICE_ROLLER } from '@thomas-schaller/dice-angular';
import { DiceError, type DiceRollerPort } from '@thomas-schaller/dice-contracts';
import {
  TIRAGE_CARACTERISTIQUES,
  type TirageCaracteristiquesPort,
} from '@thomas-schaller/personnage-core';
import { Observable } from 'rxjs';

export class TirageDiceAdapter implements TirageCaracteristiquesPort {
  constructor(private readonly dice: DiceRollerPort) {}

  tirerCaracteristiques(): Observable<number[][]> {
    return new Observable((subscriber) => {
      const controller = new AbortController();
      this.dice
        .roll(
          { groups: Array.from({ length: 6 }, () => ({ faces: 6, quantity: 4, modifier: 0 })) },
          controller.signal,
        )
        .then((result) => {
          if (
            result.groups.length !== 6 ||
            result.groups.some(
              (g) =>
                g.faces !== 6 ||
                g.values.length !== 4 ||
                g.modifier !== 0 ||
                g.values.reduce((sum, value) => sum + value, 0) !== g.total,
            ) ||
            result.groups.reduce((sum, group) => sum + group.total, 0) !== result.total
          ) {
            throw new Error('Résultat de tirage invalide.');
          }
          subscriber.next(result.groups.map((g) => [...g.values]));
          subscriber.complete();
        })
        .catch((error: unknown) => {
          if (subscriber.closed) return;
          const message =
            error instanceof DiceError &&
            ['TIMEOUT', 'NETWORK_ERROR', 'SERVER_ERROR'].includes(error.code)
              ? 'Le service n’a pas pu lancer les dés. Vérifiez la connexion puis réessayez.'
              : 'Résultat de tirage invalide ou service indisponible.';
          subscriber.error(new Error(message, { cause: error }));
        });
      return () => controller.abort();
    });
  }
}

export function provideTirageDice(): Provider {
  return {
    provide: TIRAGE_CARACTERISTIQUES,
    useFactory: () => new TirageDiceAdapter(inject(DICE_ROLLER)),
  };
}
