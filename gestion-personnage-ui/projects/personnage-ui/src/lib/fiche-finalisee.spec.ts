import { TestBed } from '@angular/core/testing';
import { FicheFinalisee } from './fiche-finalisee';

describe('Fiche finalisée compacte', () => {
  it('regroupe les compétences D&D avec leurs caractéristiques et les PV calculés', async () => {
    const f = TestBed.createComponent(FicheFinalisee);
    f.componentRef.setInput('systeme', 'DND_2024');
    f.componentRef.setInput('value', {
      nom: 'Arthur',
      classe: { nom: 'Guerrier' },
      niveau: 1,
      caracteristiques: { DEXTERITE: 16 },
      bonusCompetences: { ACROBATIES: 5 },
      jetsSauvegarde: { DEXTERITE: 3 },
      pointsVie: 9,
      mecanique: { pointsVieMaximum: 12, bonusMaitrise: 2 },
    });
    await f.whenStable();
    const page = f.nativeElement as HTMLElement;
    expect(page.querySelector('.statistiques')?.textContent).toContain('9 / 12');
    const dex = [...page.querySelectorAll('.caracteristique')].find((e) =>
      e.textContent?.includes('Dextérité'),
    )!;
    expect(dex.textContent).toContain('Acrobaties');
    expect(dex.textContent).toContain('+5');
    expect(dex.textContent).toContain('Mod. +3');
    expect(page.querySelector('details')?.open).toBe(false);
  });

  it('présente les rangs, seuils et ressources de l’Anneau Unique', async () => {
    const f = TestBed.createComponent(FicheFinalisee);
    f.componentRef.setInput('systeme', 'THE_ONE_RING_2E');
    f.componentRef.setInput('value', {
      nom: 'Balin',
      attributs: { corps: 6, coeur: 4, esprit: 4 },
      seuilsReussite: { corps: 14 },
      endurance: 20,
      derivees: { enduranceMax: 24 },
      competences: { PRESENCE: 'EXPERT', HACHES: 'ADEPTE' },
      favorites: ['PRESENCE'],
    });
    await f.whenStable();
    const page = f.nativeElement as HTMLElement;
    expect(page.querySelectorAll('.caracteristique')).toHaveLength(3);
    expect(page.querySelector('.caracteristique')?.textContent).toContain('SR 14');
    expect(page.querySelector('.caracteristique .competences dt')?.textContent).toContain('★');
    expect(page.querySelector('.caracteristique .competences dd')?.textContent?.trim()).toBe('4');
    expect(page.querySelector('.statistiques')?.textContent).toContain('20 / 24');
    expect(page.querySelector('.rubriques .competences')?.textContent).toContain('Haches');
  });
});
