import { TestBed } from '@angular/core/testing';
import { App } from './app';
describe('Personnage-app', () => {
  it('demande le nom ou une référence avant d’ouvrir le parcours', () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    const bouton = fixture.nativeElement.querySelector('button') as HTMLButtonElement;
    expect(bouton.disabled).toBe(true);
    fixture.componentInstance.nom.set('Arthur');
    fixture.detectChanges();
    expect(bouton.disabled).toBe(false);
  });
});
