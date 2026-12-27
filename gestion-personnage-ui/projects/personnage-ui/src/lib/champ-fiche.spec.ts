import { TestBed } from '@angular/core/testing';
import { ChampFiche } from './champ-fiche';
import { appliquerCatalogues } from './catalogues-creation';
import { Schema, Guide, Creation } from './gestion-personnage-api';
describe('Formulaires du gestionnaire', () => {
  it('refuse un ajout au-delà du quota ou hors catalogue mais laisse retirer un ancien choix invalide', async () => {
    const fixture = TestBed.createComponent(ChampFiche);
    fixture.componentRef.setInput('schema', {
      type: 'array',
      'x-choice-list': true,
      maxItems: 2,
      items: { type: 'string', enum: ['PERCEPTION', 'INTUITION', 'DISCRETION'] },
    });
    fixture.componentRef.setInput('value', ['PERCEPTION', 'ATHLETISME']);
    await fixture.whenStable();
    const emitted = vi.fn();
    fixture.componentInstance.valueChange.subscribe(emitted);
    fixture.componentInstance.basculer('INTUITION');
    fixture.componentInstance.basculer('RELIGION');
    expect(emitted).not.toHaveBeenCalled();
    const ancienChoix = fixture.nativeElement.querySelector(
      'input[type=checkbox]:checked',
    ) as HTMLInputElement;
    expect(ancienChoix.disabled).toBe(false);
    ancienChoix.click();
    expect(emitted).toHaveBeenLastCalledWith(['PERCEPTION']);
    fixture.componentRef.setInput('value', ['PERCEPTION']);
    await fixture.whenStable();
    fixture.componentInstance.basculer('INTUITION');
    expect(emitted).toHaveBeenLastCalledWith(['PERCEPTION', 'INTUITION']);
  });
  it('ordonne et sépare les maîtrises du don Doué avec un quota commun à toutes les catégories', async () => {
    const maitrises: Schema = { type: 'array', items: { type: 'string' } };
    const schema: Schema = {
      type: 'object',
      properties: {
        preparation: {
          type: 'object',
          properties: {
            dons: {
              type: 'array',
              'x-single-item': true,
              items: {
                type: 'object',
                properties: { identifiant: { type: 'string' }, maitrises },
              },
            },
          },
        },
      },
    };
    const guide: Guide = {
      system: 'DND_2024',
      name: 'D&D',
      links: {},
      actions: {},
      steps: [],
      limitations: [],
      options: {
        finalisation: {
          outils: ['LUTH', 'JEU_DE_DES', 'OUTILS_DE_VOLEUR', 'OUTILS_DE_MACON'],
          outilsParCategorie: {
            JEUX: ['JEU_DE_DES'],
            INSTRUMENTS_DE_MUSIQUE: ['LUTH'],
            OUTILS_D_ARTISAN: ['OUTILS_DE_MACON'],
          },
          outilsParDon: {
            DOUE: [
              'LUTH',
              'JEU_DE_DES',
              'OUTILS_DE_VOLEUR',
              'ACROBATIES',
              'OUTILS_DE_MACON',
              'PERCEPTION',
            ],
          },
        },
      },
    };
    appliquerCatalogues(schema, guide, null, { preparation: { dons: [{ identifiant: 'DOUE' }] } });
    const champ =
      schema.properties!['preparation'].properties!['dons'].items!.properties!['maitrises'];
    expect(champ.items?.enum).toEqual([
      'ACROBATIES',
      'PERCEPTION',
      'OUTILS_DE_MACON',
      'OUTILS_DE_VOLEUR',
      'JEU_DE_DES',
      'LUTH',
    ]);
    const fixture = TestBed.createComponent(ChampFiche);
    fixture.componentRef.setInput('schema', champ);
    fixture.componentRef.setInput('value', ['ACROBATIES', 'JEU_DE_DES', 'LUTH']);
    await fixture.whenStable();
    const page = fixture.nativeElement as HTMLElement;
    expect(
      [...page.querySelectorAll('.titre-groupe-choix')].map((e) => e.textContent.trim()),
    ).toEqual(['Compétences', 'Outils', 'Jeux', 'Instruments de musique']);
    expect(page.querySelectorAll('input:checked')).toHaveLength(3);
    expect(page.querySelectorAll('input:not(:checked):disabled')).toHaveLength(3);
  });
  it.each([true, false])(
    'distingue le don automatique du choix supplémentaire (espèce : %s)',
    async (donOrigineAuChoix) => {
      const schema: Schema = {
        type: 'object',
        properties: {
          preparation: {
            type: 'object',
            properties: {
              dons: {
                type: 'array',
                items: {
                  type: 'object',
                  properties: { identifiant: { type: 'string' } },
                },
              },
            },
          },
        },
      };
      const creation = {
        data: {
          donnees: {
            historique: { configuration: { donOrigine: 'VIGILANT' } },
            espece: { configuration: { donOrigineAuChoix } },
          },
        },
      } as Creation;
      const guide = {
        system: 'DND_2024',
        options: { finalisation: { donsOrigine: ['VIGILANT', 'DOUE', 'ROBUSTE'] } },
      } as Guide;
      const valeur = [{ identifiant: 'VIGILANT' }];
      appliquerCatalogues(schema, guide, creation, { preparation: { dons: valeur } });
      const dons = schema.properties!['preparation'].properties!['dons'];
      expect(dons.minItems).toBe(donOrigineAuChoix ? 2 : 1);
      expect(dons.maxItems).toBe(dons.minItems);
      const fixture = TestBed.createComponent(ChampFiche);
      fixture.componentRef.setInput('schema', dons);
      fixture.componentRef.setInput('label', 'Dons');
      fixture.componentRef.setInput('value', valeur);
      await fixture.whenStable();
      const page = fixture.nativeElement as HTMLElement;
      expect(page.textContent).toContain('Don d’historique acquis');
      expect(page.textContent).not.toContain('Retirer');
      expect(page.textContent).not.toContain('Ajouter Dons');
      const emitted = vi.fn();
      fixture.componentInstance.valueChange.subscribe(emitted);
      fixture.componentInstance.retirer(0);
      expect(emitted).not.toHaveBeenCalled();
      const bouton = page.querySelector<HTMLButtonElement>('button.ajouter');
      if (donOrigineAuChoix) {
        expect(bouton?.textContent?.trim()).toBe('Choisir un don');
        expect(page.textContent).toContain('1 don(s) supplémentaire(s)');
        expect(dons.prefixItems?.[1].properties?.['identifiant'].enum).toEqual(['DOUE', 'ROBUSTE']);
        bouton!.click();
        expect(emitted).toHaveBeenCalledWith([...valeur, {}]);
        fixture.componentRef.setInput('value', [...valeur, { identifiant: 'ROBUSTE' }]);
        await fixture.whenStable();
        expect(page.querySelector('button.ajouter')).toBeNull();
        expect(page.textContent).toContain('Retirer');
        expect(fixture.componentInstance.erreursLocales()).toEqual([]);
      } else {
        expect(bouton).toBeNull();
        expect(page.textContent).toContain('Votre espèce ne demande aucun autre don');
        expect(fixture.componentInstance.erreursLocales()).toEqual([]);
      }
    },
  );
  it('renders nested ability maps and catalog choices without exposing version fields', async () => {
    const fixture = TestBed.createComponent(ChampFiche);
    fixture.componentRef.setInput('schema', {
      type: 'object',
      properties: {
        version: { type: 'integer' },
        culture: { type: 'string', enum: ['HOBBIT'], 'x-labels': { HOBBIT: 'Hobbit de la Comté' } },
        scores: {
          type: 'object',
          propertyNames: { enum: ['FORCE'] },
          additionalProperties: { type: 'integer' },
        },
      },
    });
    fixture.componentRef.setInput('value', { version: 7, scores: { FORCE: 15 } });
    await fixture.whenStable();
    expect(fixture.nativeElement.textContent).toContain('Hobbit de la Comté');
    expect(fixture.nativeElement.textContent).not.toContain('version');
    expect(fixture.nativeElement.querySelector('input[type="number"]').value).toBe('15');
    const emitted = vi.fn();
    fixture.componentInstance.valueChange.subscribe(emitted);
    fixture.componentInstance.changer('culture', 'HOBBIT');
    expect(emitted).toHaveBeenCalledWith({ version: 7, scores: { FORCE: 15 }, culture: 'HOBBIT' });
  });
});

describe('Libellés des choix', () => {
  it('utilise les traductions du guide dans les champs imbriqués', async () => {
    const fixture = TestBed.createComponent(ChampFiche);
    fixture.componentRef.setInput('labels', { TREASURE_HUNTER: 'Chasseur de trésors' });
    fixture.componentRef.setInput('schema', {
      type: 'object',
      properties: {
        calling: { type: 'string', enum: ['TREASURE_HUNTER'] },
        methode: {
          type: 'string',
          enum: ['TABLEAU_STANDARD', 'ACHAT_DE_POINTS', 'TIRAGE_AUX_DES'],
        },
      },
    });
    await fixture.whenStable();
    const texte = fixture.nativeElement.textContent;
    expect(texte).toContain('Vocation');
    expect(texte).toContain('Chasseur de trésors');
    expect(texte).toContain('Tableau standard');
    expect(texte).toContain('Achat de points');
    expect(texte).toContain('Tirage aux dés');
    expect(texte).not.toContain('treasure');
  });
  it('réserve la saisie libre aux descriptions explicitement facultatives', async () => {
    const fixture = TestBed.createComponent(ChampFiche);
    fixture.componentRef.setInput('schema', { type: 'string' });
    await fixture.whenStable();
    expect(fixture.nativeElement.querySelector('textarea')).toBeNull();
    fixture.componentRef.setInput('schema', { type: 'string', 'x-free-text': true });
    await fixture.whenStable();
    expect(fixture.nativeElement.querySelector('textarea')).not.toBeNull();
  });
});
