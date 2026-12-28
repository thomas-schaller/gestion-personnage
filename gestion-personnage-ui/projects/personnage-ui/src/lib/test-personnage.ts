import { Component, DestroyRef, inject, input, output, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  DefinitionTest,
  DemandeTestPersonnage,
  PERSONNAGE_API,
  ResolutionTestPersonnage,
  ResultatTestPersonnage,
  TestsPersonnageApi,
  TIRAGE_TEST,
} from '@thomas-schaller/personnage-core';
import { defer, finalize, map, switchMap, take, tap } from 'rxjs';
import { FormulaireTestPersonnage } from './formulaire-test-personnage';
import { messageErreur } from './gestion-personnage-api';

@Component({
  selector: 'app-test-personnage',
  imports: [FormulaireTestPersonnage],
  styleUrl: './test-personnage.scss',
  template: `
    <section class="test" [attr.aria-label]="label()">
      <strong>{{ label() }}</strong>
      <app-formulaire-test-personnage
        [definition]="test()"
        [version]="version()"
        [disabled]="busy() || !!pending()"
        [libelleBouton]="busy() ? 'Lancer…' : 'Lancer les dés'"
        (demande)="lancer($event)"
      />
      <div class="actions">
        @if (pending() && !busy()) {
          <button type="button" (click)="reprendre()">Réessayer la résolution</button>
        }
        <button type="button" (click)="fermer.emit()">Fermer</button>
      </div>
      @if (erreur()) {
        <p role="alert">{{ erreur() }}</p>
      }
      @if (pending(); as tirage) {
        <p>Résultats bruts conservés : {{ tirage.des }}</p>
      }
      @if (resultat(); as r) {
        <div class="resultat" role="status">
          <div>{{ r.description }}</div>
          @if (r.total !== null) {
            <strong>Total : {{ r.total }}</strong>
          }
          @if (r.reussite !== null) {
            <strong> — {{ r.reussite ? 'Réussite' : 'Échec' }}</strong>
          }
        </div>
      }
    </section>
  `,
})
export class TestPersonnagePanel {
  readonly creationId = input.required<string>();
  readonly version = input.required<number>();
  readonly test = input.required<DefinitionTest>();
  readonly label = input.required<string>();
  readonly fermer = output<void>();
  private readonly api = inject(PERSONNAGE_API);
  private readonly port = inject(TIRAGE_TEST);
  private readonly destroyRef = inject(DestroyRef);
  readonly busy = signal(false);
  readonly erreur = signal('');
  readonly resultat = signal<ResultatTestPersonnage | null>(null);
  readonly pending = signal<ResolutionTestPersonnage | null>(null);

  lancer(demande: DemandeTestPersonnage) {
    if (this.busy() || this.pending()) return;
    this.resultat.set(null);
    this.erreur.set('');
    this.busy.set(true);
    const api = new TestsPersonnageApi(this.api, this.creationId());
    defer(() => api.preparer(demande))
      .pipe(
        take(1),
        switchMap((plan) => this.port.tirerTest(plan.groupes).pipe(take(1))),
        map((des) => ({ demande, des })),
        tap((resolution) => this.pending.set(resolution)),
        switchMap((resolution) => api.resoudre(resolution).pipe(take(1))),
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.busy.set(false)),
      )
      .subscribe({
        next: (resultat) => this.recevoir(resultat),
        error: (e: unknown) => this.echec(e),
      });
  }

  reprendre() {
    const resolution = this.pending();
    if (this.busy() || !resolution) return;
    this.busy.set(true);
    this.erreur.set('');
    const api = new TestsPersonnageApi(this.api, this.creationId());
    defer(() => api.resoudre(resolution))
      .pipe(
        take(1),
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.busy.set(false)),
      )
      .subscribe({
        next: (resultat) => this.recevoir(resultat),
        error: (e: unknown) => this.echec(e),
      });
  }

  private recevoir(resultat: ResultatTestPersonnage) {
    this.resultat.set(resultat);
    this.pending.set(null);
  }

  private echec(e: unknown) {
    this.erreur.set(
      messageErreur(e) +
        (this.pending()
          ? ' Les dés sont conservés ; réessayez la résolution sans relancer.'
          : ' Réessayez.'),
    );
  }
}
