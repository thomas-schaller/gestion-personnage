import { ApplicationConfig, provideZonelessChangeDetection } from '@angular/core';
import { provideHttpClient } from '@angular/common/http';
import { providePersonnageHttp } from '@thomas-schaller/personnage-core';
import { provideHttpDiceRoller } from '@thomas-schaller/dice-adapter-http';
import { provideTirageDice, provideTirageTest } from './tirage-dice';
export const appConfig: ApplicationConfig = {
  providers: [
    provideZonelessChangeDetection(),
    provideHttpClient(),
    provideHttpDiceRoller('/api/v1'),
    provideTirageDice(),
    provideTirageTest(),
    ...providePersonnageHttp(window.location.origin),
  ],
};
