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
    expect(page.querySelector('details')).toBeNull();
  });

  it('distingue les trois états de maîtrise selon les données de la fiche, et non le bonus', async () => {
    const f = TestBed.createComponent(FicheFinalisee);
    f.componentRef.setInput('systeme', 'DND_2024');
    f.componentRef.setInput('value', {
      maitrises: ['ACROBATIES', 'DISCRETION', 'OUTILS_DE_VOLEUR'],
      caracteristiques: { DEXTERITE: 16 },
      bonusCompetences: { ACROBATIES: 5, ESCAMOTAGE: 5, DISCRETION: 7 },
      mecanique: { expertises: ['DISCRETION'] },
    });
    await f.whenStable();
    const page = f.nativeElement as HTMLElement;
    const ligne = (nom: string) =>
      [...page.querySelectorAll('.competences > div')].find((e) =>
        e.querySelector('dt')?.textContent?.includes(nom),
      )!;
    expect(ligne('Acrobaties').querySelector('[aria-label="Maîtrisée"]')?.textContent).toContain(
      '●',
    );
    expect(ligne('Acrobaties').classList.contains('competence-maitrisee')).toBe(true);
    expect(
      ligne('Escamotage').querySelector('[aria-label="Non maîtrisée"]')?.textContent,
    ).toContain('○');
    expect(ligne('Escamotage').classList.contains('competence-maitrisee')).toBe(false);
    expect(ligne('Discrétion').querySelector('[aria-label="Expertise"]')?.textContent).toContain(
      '★',
    );
    expect(ligne('Discrétion').classList.contains('competence-expertise')).toBe(true);
  });

  it('met en évidence les sauvegardes et liste uniquement les maîtrises hors compétences', async () => {
    const f = TestBed.createComponent(FicheFinalisee);
    f.componentRef.setInput('systeme', 'DND_2024');
    f.componentRef.setInput('value', {
      classe: { configuration: { sauvegardesMaitrisees: ['DEXTERITE'] } },
      caracteristiques: { DEXTERITE: 16 },
      jetsSauvegarde: { DEXTERITE: 5 },
      maitrises: ['ACROBATIES', 'OUTILS_DE_VOLEUR', 'ARMES_COURANTES', 'ARMURES_LEGERES'],
      formationsArmures: ['ARMURES_LEGERES'],
      aptitudesClasse: ['EXPERTISE', 'ARGOT'],
      equipement: ['DAGUE', 'CORDE'],
      langues: ['COMMUN', 'ELFIQUE'],
    });
    await f.whenStable();
    const page = f.nativeElement as HTMLElement;
    expect(page.querySelector('.sauvegarde.competence-maitrisee')?.textContent).toContain('●');
    expect(page.querySelectorAll('.sauvegarde.competence-maitrisee')).toHaveLength(1);
    const rubrique = (titre: string) =>
      [...page.querySelectorAll('.rubrique')].find(
        (e) => e.querySelector('h4')?.textContent === titre,
      )!;
    expect(rubrique('Maîtrises').querySelectorAll('p')).toHaveLength(2);
    expect(rubrique('Maîtrises').textContent).not.toContain('Acrobaties');
    expect(rubrique('Capacités de classe').querySelectorAll('p')).toHaveLength(2);
    expect(rubrique('Langues').querySelectorAll('p')).toHaveLength(2);
    expect(rubrique('Inventaire').querySelectorAll('p')).toHaveLength(2);
    expect(page.querySelector('details')).toBeNull();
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
