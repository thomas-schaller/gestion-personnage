/** Les dés sont fournis par l'hôte ; le calcul des règles ne dépend ni du réseau ni d'Angular. */
export type ModeJet = 'normal' | 'avantage' | 'desavantage';

export type TestPersonnage =
  | { systeme: 'DND_2024'; bonus: number }
  | { systeme: 'THE_ONE_RING_2E'; rang: number; seuil: number; favori: boolean };

export interface OptionsJet {
  mode: ModeJet;
  difficulte?: number;
  epuise?: boolean;
  melancolique?: boolean;
}

export interface GroupeDesTest {
  faces: 6 | 12 | 20;
  quantity: number;
}

export interface ResultatTestPersonnage {
  des: number[][];
  deRetenu: number;
  total: number | null;
  reussite: boolean | null;
  tengwar: number;
}

export function groupesTest(test: TestPersonnage, options: OptionsJet): GroupeDesTest[] {
  const quantity = options.mode === 'normal' ? 1 : 2;
  if (test.systeme === 'DND_2024') {
    if (!Number.isSafeInteger(test.bonus)) throw new Error('Modificateur invalide.');
    if (
      options.difficulte !== undefined &&
      (!Number.isSafeInteger(options.difficulte) || options.difficulte < 0)
    ) {
      throw new Error('Degré de difficulté invalide.');
    }
    return [{ faces: 20, quantity }];
  }
  if (
    !Number.isInteger(test.rang) ||
    test.rang < 0 ||
    test.rang > 6 ||
    !Number.isSafeInteger(test.seuil) ||
    test.seuil <= 0
  ) {
    throw new Error('Rang ou seuil invalide.');
  }
  return [
    { faces: 12, quantity },
    ...(test.rang > 0 ? [{ faces: 6 as const, quantity: test.rang }] : []),
  ];
}

export function resoudreTest(
  test: TestPersonnage,
  options: OptionsJet,
  des: number[][],
): ResultatTestPersonnage {
  const groupes = groupesTest(test, options);
  if (
    des.length !== groupes.length ||
    groupes.some(
      (g, i) =>
        des[i].length !== g.quantity ||
        des[i].some((v) => !Number.isInteger(v) || v < 1 || v > g.faces),
    )
  ) {
    throw new Error('Résultat de tirage invalide.');
  }
  // Pour l'Anneau Unique, l'Œil (11) est inférieur à toutes les autres faces.
  const valeur = (v: number) => (test.systeme === 'THE_ONE_RING_2E' && v === 11 ? 0 : v);
  const deRetenu = des[0].reduce((retenu, de) =>
    (options.mode === 'avantage' && valeur(de) > valeur(retenu)) ||
    (options.mode === 'desavantage' && valeur(de) < valeur(retenu))
      ? de
      : retenu,
  );
  if (test.systeme === 'DND_2024') {
    const total = deRetenu + test.bonus;
    return {
      des,
      deRetenu,
      total,
      reussite: options.difficulte === undefined ? null : total >= options.difficulte,
      tengwar: 0,
    };
  }
  const maitrise = des[1] ?? [];
  // Gandalf n'a pas de valeur numérique : il donne directement la réussite.
  const total =
    deRetenu === 12
      ? null
      : valeur(deRetenu) +
        maitrise.reduce((sum, de) => sum + (options.epuise && de <= 3 ? 0 : de), 0);
  const reussite =
    total === null || (!(options.melancolique && deRetenu === 11) && total >= test.seuil);
  return {
    des,
    deRetenu,
    total,
    reussite,
    tengwar: reussite ? maitrise.filter((de) => de === 6).length : 0,
  };
}
