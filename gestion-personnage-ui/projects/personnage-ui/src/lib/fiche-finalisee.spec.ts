import { TestBed } from '@angular/core/testing';
import { DefinitionTest, PERSONNAGE_API, TIRAGE_TEST } from '@thomas-schaller/personnage-core';
import { Observable, of, Subject, throwError } from 'rxjs';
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

describe('Jets depuis une fiche finalisée via le serveur', () => {
  const dnd = {
    caracteristiques: { DEXTERITE: 16 },
    bonusCompetences: { ACROBATIES: 7 },
    jetsSauvegarde: { DEXTERITE: 5 },
  };
  const definition = (id: string, defaut = 'normal'): DefinitionTest => ({
    id,
    libelle: id,
    categorie: 'Tests',
    options: [
      {
        id: 'mode',
        libelle: 'Mode',
        type: 'select',
        defaut,
        minimum: null,
        maximum: null,
        choix: [
          { valeur: 'normal', libelle: 'Normal' },
          { valeur: 'favorable', libelle: 'Favorisé' },
        ],
      },
    ],
  });
  async function fiche(
    value: unknown,
    systeme: string,
    tirerTest: ReturnType<typeof vi.fn>,
    tests: DefinitionTest[],
    groupes = [{ faces: 20, quantity: 1 }],
    resoudre: (body?: unknown) => Observable<unknown> = vi.fn(() =>
      of({ total: 99, reussite: null, description: 'Interprétation serveur', details: {} }),
    ),
  ) {
    const appeler = vi.fn((lien: { href: string; method: string }, body?: unknown) => {
      if (lien.method === 'GET') return of({ version: 8, tests });
      if (lien.href.endsWith('/prepare')) return of({ version: 8, test: 'test', groupes });
      return resoudre(body);
    });
    TestBed.configureTestingModule({
      providers: [
        { provide: TIRAGE_TEST, useValue: { tirerTest } },
        { provide: PERSONNAGE_API, useValue: { appeler } },
      ],
    });
    const f = TestBed.createComponent(FicheFinalisee);
    f.componentRef.setInput('systeme', systeme);
    f.componentRef.setInput('value', value);
    f.componentRef.setInput('referenceId', 'fiche-id');
    await f.whenStable();
    const page = f.nativeElement as HTMLElement;
    const bouton = (texte: string) =>
      [...page.querySelectorAll('app-test-personnage button')].find((e) =>
        e.textContent?.includes(texte),
      ) as HTMLButtonElement;
    return {
      f,
      page,
      appeler,
      bouton,
      click: async (nom: string) => {
        page.querySelector<HTMLButtonElement>('[aria-label="' + nom + '"]')!.click();
        await f.whenStable();
      },
      lancer: async () => {
        bouton('Lancer les dés').click();
        await f.whenStable();
      },
    };
  }
  it.each([
    ['Test de caractéristique : Dextérité', 'caracteristique:DEXTERITE'],
    ['Test de compétence : Acrobaties', 'competence:ACROBATIES'],
    ['Jet de sauvegarde : Dextérité', 'sauvegarde:DEXTERITE'],
  ])('utilise le catalogue et le résultat distant : %s', async (nom, id) => {
    const tirer = vi.fn(() => of([[10]]));
    const { page, click, lancer, appeler } = await fiche(dnd, 'DND_2024', tirer, [definition(id)]);
    await click(nom);
    await lancer();
    const demande = { version: 8, test: id, options: { mode: 'normal' } };
    expect(appeler).toHaveBeenCalledWith(
      { href: '/api/v1/character-creations/fiche-id/tests/prepare', method: 'POST' },
      demande,
    );
    expect(tirer).toHaveBeenCalledWith([{ faces: 20, quantity: 1 }]);
    expect(appeler).toHaveBeenCalledWith(
      { href: '/api/v1/character-creations/fiche-id/tests/resolve', method: 'POST' },
      { demande, des: [[10]] },
    );
    expect(page.querySelector('.resultat')?.textContent).toContain('Total : 99');
  });

  it('affiche et lance deux tests configurables homonymes via les contrats existants', async () => {
    const tirer = vi.fn(() => of([[40]]));
    const { click, lancer, appeler, page } = await fiche(
      {
        family: 'CONFIGURABLE',
        name: 'Arthur',
        system: 'DEMO',
        publication: 1,
        attributes: [{ id: 'FORCE', label: 'Force', value: 3, roll: null, dice: [] }],
        skills: [{ id: 'FORCE', label: 'Forcer', value: 55, roll: null, dice: [] }],
      },
      'DEMO',
      tirer,
      [
        {
          id: 'caracteristique:FORCE',
          libelle: 'Force',
          categorie: 'Caractéristiques',
          options: [
            {
              id: 'difficulte',
              libelle: 'Difficulté',
              type: 'integer',
              defaut: '15',
              minimum: -2147483648,
              maximum: 2147483647,
              choix: [],
            },
          ],
        },
        { id: 'competence:FORCE', libelle: 'Forcer', categorie: 'Compétences', options: [] },
      ],
      [{ faces: 100, quantity: 1 }],
    );
    expect(page.textContent).toContain('Version du système : 1');
    await click('Test de caractéristique : Force');
    expect(page.querySelector<HTMLInputElement>('app-test-personnage input')?.value).toBe('15');
    await click('Test de compétence : Forcer');
    expect(page.querySelectorAll('app-test-personnage')).toHaveLength(1);
    expect(page.querySelector('app-test-personnage input')).toBeNull();
    await lancer();
    const demande = { version: 8, test: 'competence:FORCE', options: {} };
    expect(appeler).toHaveBeenCalledWith(
      { href: '/api/v1/character-creations/fiche-id/tests/prepare', method: 'POST' },
      demande,
    );
    expect(tirer).toHaveBeenCalledWith([{ faces: 100, quantity: 1 }]);
    expect(appeler).toHaveBeenCalledWith(
      { href: '/api/v1/character-creations/fiche-id/tests/resolve', method: 'POST' },
      { demande, des: [[40]] },
    );
    expect(page.querySelector('.resultat')?.textContent).toContain('Total : 99');
  });

  it('désactive les tests dans une fiche intégrée sans supprimer les ports de tirage', async () => {
    const tirer = vi.fn(() => of([[10]]));
    const { f, page, appeler } = await fiche(dnd, 'DND_2024', tirer, [
      definition('competence:ACROBATIES'),
    ]);
    f.componentRef.setInput('testsActifs', false);
    await f.whenStable();
    expect(page.querySelector('.bouton-jet')).toBeNull();
    expect(page.querySelector('app-test-personnage')).toBeNull();
    appeler.mockClear();
    f.componentRef.setInput('referenceId', 'autre-fiche');
    await f.whenStable();
    expect(appeler).not.toHaveBeenCalled();
    expect(tirer).not.toHaveBeenCalled();
  });

  it('ne propose pas un test sans définition publiée', async () => {
    const { page } = await fiche(dnd, 'DND_2024', vi.fn(), []);
    expect(page.querySelector('.bouton-jet')).toBeNull();
  });

  it('restitue le mode par défaut et les groupes de dés fournis par le serveur', async () => {
    const tirer = vi.fn(() =>
      of([
        [11, 12],
        [6, 3],
      ]),
    );
    const resoudre = vi.fn(() =>
      of({ total: null, reussite: true, description: 'Gandalf', details: {} }),
    );
    const groupes = [
      { faces: 12, quantity: 2 },
      { faces: 6, quantity: 2 },
    ];
    const { page, click, lancer, appeler } = await fiche(
      { competences: { PRESENCE: 'APPRENTI' } },
      'THE_ONE_RING_2E',
      tirer,
      [definition('competence:PRESENCE', 'favorable')],
      groupes,
      resoudre,
    );
    await click('Test de compétence : Presence');
    expect(page.querySelector<HTMLSelectElement>('app-test-personnage select')?.value).toBe(
      'favorable',
    );
    await lancer();
    expect(tirer).toHaveBeenCalledWith(groupes);
    expect(appeler).toHaveBeenCalledWith(
      expect.objectContaining({ href: expect.stringContaining('/prepare') }),
      { version: 8, test: 'competence:PRESENCE', options: { mode: 'favorable' } },
    );
    expect(page.querySelector('.resultat')?.textContent).toContain('Gandalf');
  });

  it('empêche les doubles lancers en cours et annule en fermant', async () => {
    const resultat = new Subject<number[][]>();
    const tirer = vi.fn(() => resultat);
    const { page, f, click, lancer, bouton } = await fiche(dnd, 'DND_2024', tirer, [
      definition('competence:ACROBATIES'),
    ]);
    await click('Test de compétence : Acrobaties');
    await lancer();
    expect(bouton('Lancer…').disabled).toBe(true);
    expect(tirer).toHaveBeenCalledTimes(1);
    bouton('Fermer').click();
    await f.whenStable();
    expect(page.querySelector('app-test-personnage')).toBeNull();
    expect(resultat.observed).toBe(false);
  });

  it('conserve les dés après une erreur de résolution et réessaie sans relancer', async () => {
    const tirer = vi.fn(() => of([[10]]));
    const resoudre = vi
      .fn()
      .mockReturnValueOnce(throwError(() => new Error('réseau')))
      .mockReturnValueOnce(of({ total: 15, reussite: true, description: 'Réussite', details: {} }));
    const { page, f, click, lancer, bouton } = await fiche(
      dnd,
      'DND_2024',
      tirer,
      [definition('competence:ACROBATIES')],
      undefined,
      resoudre,
    );
    await click('Test de compétence : Acrobaties');
    await lancer();
    expect(page.querySelector('[role="alert"]')?.textContent).toContain('Les dés sont conservés');
    expect(bouton('Lancer les dés').disabled).toBe(true);
    bouton('Réessayer la résolution').click();
    await f.whenStable();
    expect(tirer).toHaveBeenCalledTimes(1);
    expect(resoudre).toHaveBeenCalledTimes(2);
    expect(resoudre.mock.calls[0]).toEqual(resoudre.mock.calls[1]);
    expect(page.querySelector('.resultat')?.textContent).toContain('Total : 15');
  });
});
