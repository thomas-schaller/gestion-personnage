import { inject, Provider } from '@angular/core';
import { DICE_ROLLER } from '@thomas-schaller/dice-angular';
import { DiceError, type DiceRollerPort } from '@thomas-schaller/dice-contracts';
import {
  TIRAGE_CARACTERISTIQUES,
  TIRAGE_TEST,
  type TirageTestPort,
  type GroupeDesTest,
  type TirageCaracteristiquesPort,
} from '@thomas-schaller/personnage-core';
import { Observable } from 'rxjs';

export class TirageDiceAdapter implements TirageCaracteristiquesPort, TirageTestPort {
  constructor(private readonly dice: DiceRollerPort) {}

  tirerCaracteristiques(): Observable<number[][]> {
    return this.tirerTest(Array.from({ length: 6 }, () => ({ faces: 6, quantity: 4 })));
  }

  tirerTest(groupes: GroupeDesTest[]): Observable<number[][]> {
    return new Observable((subscriber) => {
      const controller = new AbortController();
      this.dice
        .roll({ groups: groupes.map((g) => ({ ...g, modifier: 0 })) }, controller.signal)
        .then((result) => {
          if (
            result.groups.length !== groupes.length ||
            result.groups.some(
              (g, i) =>
                g.faces !== groupes[i].faces ||
                g.values.length !== groupes[i].quantity ||
                g.values.some((v) => !Number.isInteger(v) || v < 1 || v > g.faces) ||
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

export function provideTirageTest(): Provider {
  return {
    provide: TIRAGE_TEST,
    useFactory: () => new TirageDiceAdapter(inject(DICE_ROLLER)),
  };
}
