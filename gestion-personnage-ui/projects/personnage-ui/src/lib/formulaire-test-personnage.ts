import { Component, input, linkedSignal, output } from '@angular/core';
import type { DefinitionTest, DemandeTestPersonnage } from '@thomas-schaller/personnage-core';

/** Présente la définition publiée sans connaître le système de règles ni le lanceur. */
@Component({
  selector: 'app-formulaire-test-personnage',
  styleUrl: './formulaire-test-personnage.scss',
  template: `
    <form (submit)="$event.preventDefault(); valider()">
      @for (option of definition().options; track option.id) {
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
              <input
                type="number"
                step="1"
                [attr.min]="option.minimum"
                [attr.max]="option.maximum"
                [value]="options()[option.id] ?? ''"
                [disabled]="disabled()"
                (input)="modifier(option.id, $any($event.target).value)"
              />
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
      }
      <button type="submit" [disabled]="disabled()">{{ libelleBouton() }}</button>
    </form>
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

  modifier(id: string, valeur: string) {
    this.options.update((options) => ({ ...options, [id]: valeur }));
  }

  valider() {
    if (this.disabled()) return;
    this.demande.emit({
      version: this.version(),
      test: this.definition().id,
      options: Object.fromEntries(
        Object.entries(this.options()).filter(([, value]) => value !== ''),
      ),
    });
  }
}
