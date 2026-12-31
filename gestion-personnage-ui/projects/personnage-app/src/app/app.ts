import { Component, effect, inject, signal, untracked } from '@angular/core';
import { Guide, PERSONNAGE_API } from '@thomas-schaller/personnage-core';
import { ConfigurationSystemes } from './configuration-systemes/configuration-systemes';
import { CatalogueRegles } from './catalogue-regles/catalogue-regles';
import { FicheExterne } from '@thomas-schaller/personnage-ui';
@Component({
  selector: 'app-root',
  imports: [FicheExterne, CatalogueRegles, ConfigurationSystemes],
  templateUrl: './app.html',
  styleUrl: './app.scss',
})
export class App {
  vue = signal<'personnages' | 'regles' | 'systemes'>('personnages');
  nom = signal('');
  systeme = signal('DND_2024');
  reference = signal('');
  ouvert = signal(false);
  private api = inject(PERSONNAGE_API);
  guides = signal<Guide[]>([]);
  erreurSystemes = signal('');
  chargementSystemes = signal(false);
  private actualisationSystemes = signal(0);

  constructor() {
    effect((onCleanup) => {
      if (this.vue() !== 'personnages' || this.ouvert()) return;
      this.actualisationSystemes();
      this.chargementSystemes.set(true);
      this.erreurSystemes.set('');
      const abonnement = this.api
        .appeler<Guide[]>({ href: '/api/v1/rule-systems', method: 'GET' })
        .subscribe({
          next: (guides) => {
            this.guides.set(guides);
            if (!guides.some((g) => g.system === untracked(this.systeme))) {
              this.systeme.set(guides[0]?.system ?? '');
            }
            this.chargementSystemes.set(false);
          },
          error: () => {
            this.guides.set([]);
            this.erreurSystemes.set('Impossible de charger les systèmes de jeu.');
            this.chargementSystemes.set(false);
          },
        });
      onCleanup(() => abonnement.unsubscribe());
    });
  }

  rechargerSystemes() {
    this.actualisationSystemes.update((n) => n + 1);
  }
}
