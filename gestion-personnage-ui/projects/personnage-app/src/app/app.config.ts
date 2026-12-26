import { ApplicationConfig, provideZonelessChangeDetection } from '@angular/core';
import { provideHttpClient } from '@angular/common/http';
import { providePersonnageHttp } from '@thomas-schaller/personnage-core';
export const appConfig: ApplicationConfig = {
  providers: [
    provideZonelessChangeDetection(),
    provideHttpClient(),
    ...providePersonnageHttp(window.location.origin),
  ],
};
