import { Component, signal } from '@angular/core';
import { FicheExterne } from '@thomas-schaller/personnage-ui';
@Component({
  selector: 'app-root',
  imports: [FicheExterne],
  templateUrl: './app.html',
  styleUrl: './app.scss',
})
export class App {
  nom = signal('');
  systeme = signal('DND_2024');
  reference = signal('');
  ouvert = signal(false);
}
