const matrix = {
  'personnage-core': [],
  'personnage-ui': ['personnage-core'],
  'personnage-app': ['personnage-core', 'personnage-ui'],
};
module.exports = {
  forbidden: [
    { name: 'no-cycles', severity: 'error', from: {}, to: { circular: true } },
    { name: 'no-unresolved', severity: 'error', from: {}, to: { couldNotResolve: true } },
    {
      name: 'dice-only-in-app',
      severity: 'error',
      from: { path: '^projects/personnage-(core|ui)/' },
      to: { path: '(^|/)node_modules/@thomas-schaller/dice-' },
    },
    ...Object.entries(matrix).map(([name, allowed]) => ({
      name: 'dependencies-' + name,
      severity: 'error',
      from: { path: `^projects/${name}/src/` },
      to: { path: `^projects/(?!(?:${[name, ...allowed].join('|')})/)` },
    })),
  ],
  options: {
    enhancedResolveOptions: {
      conditionNames: ['types', 'import', 'default'],
      exportsFields: ['exports'],
      mainFields: ['types', 'module', 'main'],
    },
    doNotFollow: { path: 'node_modules|/dist/' },
    tsPreCompilationDeps: true,
    tsConfig: { fileName: 'tsconfig.architecture.json' },
    exclude: { path: '\\.(spec|test)\\.ts$' },
  },
};
