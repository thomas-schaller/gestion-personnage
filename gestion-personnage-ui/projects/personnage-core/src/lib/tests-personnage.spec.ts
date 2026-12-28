import { groupesTest, resoudreTest, TestPersonnage } from './tests-personnage';

describe('Tests de jeu', () => {
  const dnd: TestPersonnage = { systeme: 'DND_2024', bonus: 5 };
  const anneau: TestPersonnage = { systeme: 'THE_ONE_RING_2E', rang: 2, seuil: 14, favori: true };
  it('applique une seule fois le bonus et compare au DD inclusivement', () => {
    expect(resoudreTest(dnd, { mode: 'normal', difficulte: 15 }, [[10]])).toMatchObject({
      total: 15,
      reussite: true,
    });
  });
  it('ne déclare pas de réussite sans DD et ne traite pas le 20 naturel comme une réussite automatique', () => {
    expect(resoudreTest(dnd, { mode: 'normal' }, [[20]]).reussite).toBeNull();
    expect(resoudreTest(dnd, { mode: 'normal', difficulte: 30 }, [[20]]).reussite).toBe(false);
    expect(resoudreTest(dnd, { mode: 'normal', difficulte: 5 }, [[1]]).reussite).toBe(true);
  });
  it('retient le meilleur ou le pire d20, avec un bonus négatif', () => {
    const test = { ...dnd, bonus: -2 };
    expect(groupesTest(test, { mode: 'avantage' })).toEqual([{ faces: 20, quantity: 2 }]);
    expect(resoudreTest(test, { mode: 'avantage' }, [[4, 17]]).total).toBe(15);
    expect(resoudreTest(test, { mode: 'desavantage' }, [[4, 17]]).total).toBe(2);
  });
  it('lance le dé du destin et les dés de maîtrise, y compris au rang zéro', () => {
    expect(groupesTest(anneau, { mode: 'avantage' })).toEqual([
      { faces: 12, quantity: 2 },
      { faces: 6, quantity: 2 },
    ]);
    expect(groupesTest({ ...anneau, rang: 0 }, { mode: 'normal' })).toEqual([
      { faces: 12, quantity: 1 },
    ]);
  });
  it('traite Gandalf, l’Œil et les réussites supplémentaires', () => {
    expect(
      resoudreTest(anneau, { mode: 'avantage' }, [
        [11, 12],
        [6, 6],
      ]),
    ).toMatchObject({ deRetenu: 12, reussite: true, tengwar: 2 });
    expect(
      resoudreTest(anneau, { mode: 'desavantage' }, [
        [3, 11],
        [6, 6],
      ]),
    ).toMatchObject({ deRetenu: 11, total: 12, reussite: false });
    expect(
      resoudreTest({ ...anneau, seuil: 10 }, { mode: 'normal', melancolique: true }, [
        [11],
        [6, 6],
      ]),
    ).toMatchObject({ reussite: false });
  });
  it('ignore les valeurs 1 à 3 des dés de maîtrise lorsque le héros est épuisé', () => {
    expect(resoudreTest(anneau, { mode: 'normal', epuise: true }, [[9], [3, 4]])).toMatchObject({
      total: 13,
      reussite: false,
    });
  });
  it('refuse les résultats incomplets, les faces impossibles et les seuils invalides', () => {
    expect(() => resoudreTest(dnd, { mode: 'normal' }, [[21]])).toThrow();
    expect(() => resoudreTest(anneau, { mode: 'normal' }, [[10]])).toThrow();
    expect(() => groupesTest(dnd, { mode: 'normal', difficulte: 2.5 })).toThrow();
  });
});
