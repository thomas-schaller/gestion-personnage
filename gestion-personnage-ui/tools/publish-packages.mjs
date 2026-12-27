import { execFileSync, spawnSync } from 'node:child_process';
import { readFileSync, mkdtempSync, rmSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join, resolve } from 'node:path';

const registry = 'https://npm.pkg.github.com';
const release = JSON.parse(readFileSync('release.json', 'utf8'));
const packages = ['personnage-core', 'personnage-ui'];
const dryRun = process.argv.includes('--dry-run');
const tmp = mkdtempSync(join(tmpdir(), 'personnage-packages-'));

function npm(args, options = {}) {
  return execFileSync('npm', args, { encoding: 'utf8', ...options });
}

try {
  // Validate both packages before starting any publication.
  const artifacts = packages.map((name) => {
    const dir = resolve('dist', name);
    const manifest = JSON.parse(readFileSync(join(dir, 'package.json'), 'utf8'));
    if (
      manifest.name !== '@thomas-schaller/' + name ||
      manifest.version !== release[name] ||
      manifest.publishConfig?.registry !== registry ||
      !manifest.exports?.['.']?.types ||
      !manifest.exports?.['.']?.default ||
      (name === 'personnage-ui' &&
        manifest.peerDependencies?.['@thomas-schaller/personnage-core'] !==
          '^' + release['personnage-core'])
    ) {
      throw new Error('Invalid release manifest: ' + name);
    }
    const [pack] = JSON.parse(npm(['pack', dir, '--json', '--pack-destination', tmp]));
    if (
      !pack.files.some((f) => f.path === manifest.exports['.'].types.replace(/^\.\//, '')) ||
      !pack.files.some((f) => f.path === manifest.exports['.'].default.replace(/^\.\//, '')) ||
      pack.files.some((f) => f.path.includes('vendor/') || f.path.endsWith('.spec.ts'))
    ) {
      throw new Error('Invalid package contents: ' + name);
    }
    console.log(pack.name + '@' + pack.version + ': ' + pack.files.length + ' files');
    return { spec: manifest.name + '@' + manifest.version, ...pack };
  });

  if (!dryRun) {
    for (const artifact of artifacts) {
      const args = ['view', artifact.spec, 'dist.integrity', '--json', '--registry', registry];
      const lookup = spawnSync('npm', args, { encoding: 'utf8' });
      if (lookup.error) throw lookup.error;
      if (lookup.status === 0) {
        if (JSON.parse(lookup.stdout) !== artifact.integrity) {
          throw new Error('Version already published with different contents: ' + artifact.spec);
        }
        console.log('Already published with identical integrity: ' + artifact.spec);
      } else {
        // Never interpret an authentication or network failure as absence.
        if (!/\bE404\b/.test(lookup.stderr + lookup.stdout)) {
          throw new Error('Registry lookup failed for ' + artifact.spec + ': ' + lookup.stderr);
        }
        npm(['publish', join(tmp, artifact.filename), '--registry', registry], {
          stdio: 'inherit',
        });
      }
      const integrity = JSON.parse(npm(args));
      if (integrity !== artifact.integrity) throw new Error('Integrity mismatch: ' + artifact.spec);
      console.log('Verified on GitHub Packages: ' + artifact.spec);
      console.log(
        artifact.spec +
          ' dist: ' +
          npm(['view', artifact.spec, 'dist', '--json', '--registry', registry]),
      );
    }
  }
} finally {
  rmSync(tmp, { recursive: true, force: true });
}
