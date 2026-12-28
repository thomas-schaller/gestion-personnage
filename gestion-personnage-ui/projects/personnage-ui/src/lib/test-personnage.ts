import { Component, DestroyRef, inject, input, linkedSignal, output, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  groupesTest,
  ModeJet,
  OptionsJet,
  ResultatTestPersonnage,
  resoudreTest,
  TestPersonnage,
  TIRAGE_TEST,
} from '@thomas-schaller/personnage-core';
import { defer, finalize, map, take } from 'rxjs';

@Component({
  selector: 'app-test-personnage',
  styleUrl: './test-personnage.scss',
  template: `
    <section class="test" [attr.aria-label]="label()">
      <strong>{{ label() }}</strong>
      <label
        >Mode
        <select
          [value]="mode()"
          [disabled]="busy()"
          (change)="changerMode($any($event.target).value)"
        >
          <option value="normal">Normal</option>
          <option value="avantage">{{ dnd() ? 'Avantage' : 'Favorisé' }}</option>
          <option value="desavantage">{{ dnd() ? 'Désavantage' : 'Défavorisé' }}</option>
        </select>
      </label>
      @if (dnd()) {
        <label
          >DD (facultatif)
          <input
            type="number"
            min="0"
            step="1"
            [value]="dd()"
            [disabled]="busy()"
            (input)="dd.set($any($event.target).value); effacer()"
          />
        </label>
      } @else {
        <label
          ><input
            type="checkbox"
            [checked]="epuise()"
            [disabled]="busy()"
            (change)="epuise.set($any($event.target).checked); effacer()"
          />
          Épuisé</label
        >
        <label
          ><input
            type="checkbox"
            [checked]="melancolique()"
            [disabled]="busy()"
            (change)="melancolique.set($any($event.target).checked); effacer()"
          />
          Mélancolique</label
        >
      }
      <div class="actions">
        <button type="button" [disabled]="busy()" (click)="lancer()">
          {{ busy() ? 'Lancer…' : 'Lancer les dés' }}
        </button>
        <button type="button" (click)="fermer.emit()">Fermer</button>
      </div>
      @if (erreur()) {
        <p role="alert">{{ erreur() }}</p>
      }
      @if (resultat(); as r) {
        <div class="resultat" role="status">
          <div>
            {{ dnd() ? 'd20' : 'Dé du destin' }} : {{ faces(r.des[0]) }} · Retenu :
            {{ face(r.deRetenu) }}
          </div>
          @if (dnd()) {
            <div>Modificateur : {{ bonus() }}</div>
          } @else {
            <div>Dés de maîtrise : {{ r.des[1]?.join(', ') || 'aucun' }}</div>
          }
          @if (r.total !== null) {
            <strong>Total : {{ r.total }}</strong>
          }
          @if (r.reussite !== null) {
            <strong>
              —
              {{
                r.total === null ? 'Réussite automatique' : r.reussite ? 'Réussite' : 'Échec'
              }}</strong
            >
          }
          @if (!dnd() && r.reussite && r.tengwar) {
            <div>Symboles de réussite supplémentaires : {{ r.tengwar }}</div>
          }
        </div>
      }
    </section>
  `,
})
export class TestPersonnagePanel {
  readonly test = input.required<TestPersonnage>();
  readonly label = input.required<string>();
  readonly fermer = output<void>();
  private readonly port = inject(TIRAGE_TEST);
  private readonly destroyRef = inject(DestroyRef);
  readonly mode = linkedSignal<ModeJet>(() => {
    const test = this.test();
    return test.systeme === 'THE_ONE_RING_2E' && test.favori ? 'avantage' : 'normal';
  });
  readonly dd = signal('');
  readonly epuise = signal(false);
  readonly melancolique = signal(false);
  readonly busy = signal(false);
  readonly erreur = signal('');
  readonly resultat = signal<ResultatTestPersonnage | null>(null);

  dnd() {
    return this.test().systeme === 'DND_2024';
  }
  bonus() {
    const test = this.test();
    return test.systeme === 'DND_2024' ? test.bonus : 0;
  }
  face(de: number): string {
    if (!this.dnd() && de === 12) return 'Gandalf';
    if (!this.dnd() && de === 11) return 'Œil';
    return String(de);
  }
  faces(des: number[]) {
    return des.map((de) => this.face(de)).join(', ');
  }
  changerMode(mode: ModeJet) {
    this.mode.set(mode);
    this.effacer();
  }
  effacer() {
    this.resultat.set(null);
    this.erreur.set('');
  }

  lancer() {
    if (this.busy()) return;
    this.effacer();
    const test = this.test();
    const options: OptionsJet = {
      mode: this.mode(),
      difficulte: this.dnd() && this.dd() !== '' ? Number(this.dd()) : undefined,
      epuise: this.epuise(),
      melancolique: this.melancolique(),
    };
    this.busy.set(true);
    defer(() => this.port.tirerTest(groupesTest(test, options)))
      .pipe(
        map((des) => resoudreTest(test, options, des)),
        take(1),
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.busy.set(false)),
      )
      .subscribe({
        next: (result) => this.resultat.set(result),
        error: () =>
          this.erreur.set(
            'Jet impossible. Vérifiez les paramètres et la connexion, puis réessayez.',
          ),
      });
  }
}
