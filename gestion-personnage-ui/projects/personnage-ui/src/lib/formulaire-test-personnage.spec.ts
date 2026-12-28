import { TestBed } from '@angular/core/testing';
import { FormulaireTestPersonnage } from './formulaire-test-personnage';
import type { DefinitionTest } from '@thomas-schaller/personnage-core';

describe('Formulaire générique de test', () => {
  it('présente les valeurs prédéfinies et conserve un choix sans seuil explicite', async () => {
    const f = TestBed.createComponent(FormulaireTestPersonnage);
    f.componentRef.setInput('version', 1);
    f.componentRef.setInput('definition', {
      id: 'test',
      libelle: 'Test',
      categorie: 'Groupe',
      options: [
        {
          id: 'seuil',
          libelle: 'Seuil',
          type: 'integer',
          defaut: '15',
          minimum: 0,
          maximum: 1000,
          choix: [{ valeur: '15', libelle: 'Moyenne' }],
        },
        {
          id: 'bonus',
          libelle: 'Bonus',
          type: 'integer',
          defaut: '0',
          minimum: -1000,
          maximum: 1000,
          choix: [],
          avancee: true,
        },
      ],
    });
    const recevoir = vi.fn();
    f.componentInstance.demande.subscribe(recevoir);
    await f.whenStable();
    const page = f.nativeElement as HTMLElement;
    const select = page.querySelector('select')!;
    expect(select.value).toBe('15');
    expect(page.querySelector('details')?.open).toBe(false);
    select.value = 'none';
    select.dispatchEvent(new Event('change'));
    await f.whenStable();
    page.querySelector('button')!.click();
    expect(recevoir).toHaveBeenLastCalledWith({
      version: 1,
      test: 'test',
      options: { seuil: 'none', bonus: '0' },
    });
    select.value = 'custom';
    select.dispatchEvent(new Event('change'));
    await f.whenStable();
    const nombre = page.querySelector<HTMLInputElement>('input[type=number]')!;
    nombre.value = '17';
    nombre.dispatchEvent(new Event('input'));
    page.querySelector('button')!.click();
    expect(recevoir).toHaveBeenLastCalledWith({
      version: 1,
      test: 'test',
      options: { seuil: '17', bonus: '0' },
    });
  });

  it('transmet les options décrites sans connaître les règles du système', async () => {
    const definition: DefinitionTest = {
      id: 'opaque',
      libelle: 'Test',
      categorie: 'Groupe',
      options: [
        {
          id: 'choix',
          libelle: 'Choix',
          type: 'select',
          defaut: 'b',
          minimum: null,
          maximum: null,
          choix: [
            { valeur: 'a', libelle: 'A' },
            { valeur: 'b', libelle: 'B' },
          ],
        },
        {
          id: 'nombre',
          libelle: 'Nombre',
          type: 'integer',
          defaut: null,
          minimum: 0,
          maximum: 5,
          choix: [],
        },
        {
          id: 'etat',
          libelle: 'État',
          type: 'boolean',
          defaut: 'false',
          minimum: null,
          maximum: null,
          choix: [],
        },
      ],
    };
    const f = TestBed.createComponent(FormulaireTestPersonnage);
    f.componentRef.setInput('definition', definition);
    f.componentRef.setInput('version', 12);
    const recevoir = vi.fn();
    f.componentInstance.demande.subscribe(recevoir);
    await f.whenStable();
    const page = f.nativeElement as HTMLElement;
    expect(page.querySelector('select')?.value).toBe('b');
    const nombre = page.querySelector<HTMLInputElement>('input[type=number]')!;
    nombre.value = '3';
    nombre.dispatchEvent(new Event('input'));
    const etat = page.querySelector<HTMLInputElement>('input[type=checkbox]')!;
    etat.click();
    page.querySelector('button')!.click();
    expect(recevoir).toHaveBeenCalledWith({
      version: 12,
      test: 'opaque',
      options: { choix: 'b', nombre: '3', etat: 'true' },
    });
  });
});
