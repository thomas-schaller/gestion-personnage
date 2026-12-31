import { Component, signal } from '@angular/core';
import { CatalogueRegles } from './catalogue-regles/catalogue-regles';
import { FicheExterne } from '@thomas-schaller/personnage-ui';
@Component({
  selector: 'app-root',
  imports: [FicheExterne, CatalogueRegles],
  templateUrl: './app.html',
  styleUrl: './app.scss',
})
export class App {
  vue = signal<'personnages' | 'regles'>('personnages');
  nom = signal('');
  systeme = signal('DND_2024');
  reference = signal('');
  ouvert = signal(false);
}
