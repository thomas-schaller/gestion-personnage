import { Component, computed, input, linkedSignal, output } from '@angular/core';
import { NgTemplateOutlet } from '@angular/common';
import type { DefinitionTest, DemandeTestPersonnage, OptionTest } from '@thomas-schaller/personnage-core';

/** Présente la définition publiée sans connaître le système de règles ni le lanceur. */
@Component({
  selector: 'app-formulaire-test-personnage',
  imports: [NgTemplateOutlet],
  styleUrl: './formulaire-test-personnage.scss',
  template: `
    <form (submit)="$event.preventDefault(); valider()">
      @for (option of optionsSimples(); track option.id) {
        <ng-container *ngTemplateOutlet="champ; context: { $implicit: option }" />
      }
      @if (optionsAvancees().length) {
        <details>
          <summary>Options avancées</summary>
          @for (option of optionsAvancees(); track option.id) {
            <ng-container *ngTemplateOutlet="champ; context: { $implicit: option }" />
          }
        </details>
      }
      <button type="submit" [disabled]="disabled()">{{ libelleBouton() }}</button>
    </form>
    <ng-template #champ let-option>

        <label>
          {{ option.libelle }}
          @switch (option.type) {
            @case ('select') {
              <select
                [value]="options()[option.id] ?? ''"
                [disabled]="disabled()"
                (change)="modifier(option.id, $any($event.target).value)"
              >
                @for (choix of option.choix; track choix.valeur) {
                  <option [value]="choix.valeur" [selected]="options()[option.id] === choix.valeur">
                    {{ choix.libelle }}
                  </option>
                }
              </select>
            }
            @case ('integer') {
              @if (option.choix.length) {
                <select
                  [value]="choixEntier(option)"
                  [disabled]="disabled()"
                  (change)="modifierChoix(option.id, $any($event.target).value)"
                >
                  <option value="" [selected]="choixEntier(option) === ''">Sans seuil de difficulté</option>
                  @for (choix of option.choix; track choix.valeur) {
                    <option [value]="choix.valeur" [selected]="choixEntier(option) === choix.valeur">
                      {{ choix.libelle }}
                    </option>
                  }
                  <option value="custom" [selected]="choixEntier(option) === 'custom'">
                    Difficulté personnalisée
                  </option>
                </select>
              }
              @if (!option.choix.length || choixEntier(option) === 'custom') {
              <input
                type="number"
                step="1"
                [attr.min]="option.minimum"
                [attr.max]="option.maximum"
                [value]="options()[option.id] ?? ''"
                [disabled]="disabled()"
                (input)="modifier(option.id, $any($event.target).value)"
                [required]="option.choix.length > 0"
                aria-label="Valeur personnalisée"
              />
              }
            }
            @case ('boolean') {
              <input
                type="checkbox"
                [checked]="options()[option.id] === 'true'"
                [disabled]="disabled()"
                (change)="modifier(option.id, $any($event.target).checked ? 'true' : 'false')"
              />
            }
          }
        </label>
    </ng-template>
  `,
})
export class FormulaireTestPersonnage {
  readonly definition = input.required<DefinitionTest>();
  readonly version = input.required<number>();
  readonly disabled = input(false);
  readonly libelleBouton = input('Préparer le test');
  readonly demande = output<DemandeTestPersonnage>();
  readonly options = linkedSignal<Record<string, string>>(() => {
    this.version();
    return Object.fromEntries(
      this.definition()
        .options.filter((option) => option.defaut != null)
        .map((option) => [option.id, option.defaut!]),
    );
  });

  readonly optionsSimples = computed(() =>
    this.definition().options.filter((o) => !o.avancee),
  );
  readonly optionsAvancees = computed(() =>
    this.definition().options.filter((o) => o.avancee),
  );
  readonly personnalises = linkedSignal<Record<string, boolean>>(() => {
    this.definition();
    this.version();
    return {};
  });

  choixEntier(option: OptionTest): string {
    if (this.personnalises()[option.id]) return 'custom';
    return this.options()[option.id] ?? '';
  }

  modifierChoix(id: string, valeur: string) {
    this.personnalises.update((options) => ({ ...options, [id]: valeur === 'custom' }));
    this.modifier(id, valeur === 'custom' ? '' : valeur);
  }

  modifier(id: string, valeur: string) {
    this.options.update((options) => ({ ...options, [id]: valeur }));
  }

  valider() {
    if (this.disabled() || Object.entries(this.personnalises()).some(([id, actif]) => actif && !this.options()[id])) return;
    this.demande.emit({
      version: this.version(),
      test: this.definition().id,
      options: Object.fromEntries(
        Object.entries(this.options()).filter(([, value]) => value !== ''),
      ),
    });
  }
}
