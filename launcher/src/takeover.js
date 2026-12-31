'use strict';
const fs = require('node:fs');
const path = require('node:path');
const { Library } = require('./library');
const { VERSIONS, compareVersions } = require('./versions');
const { layout } = require('./game');

const COPIED = ['servers.dat', 'config', 'pulse', 'resourcepacks', 'shaderpacks', 'saves'];
/** A hosted server keeps its world where it is, and a half finished update is of no use. */
const LEFT = ['server', 'update'];
const OPTIONS = 'options.txt';
const RESERVE = 2 * 1024 ** 3;

const hasPlayed = (files) => fs.existsSync(path.join(files.game, OPTIONS));

function size(folder) {
  let sum = 0;
  for (const entry of fs.readdirSync(folder, { recursive: true, withFileTypes: true })) if (entry.isFile()) sum += fs.statSync(path.join(entry.parentPath, entry.name)).size;
  return sum;
}

/** The newest older version with Fabric that has been played, or null when there is none or `id` is in use already. */
function sourceFor(root, id) {
  const target = layout(root, id);
  if (target.version.loader !== 'fabric' || hasPlayed(target)) return null;
  return VERSIONS.filter((version) => version.loader === 'fabric' && compareVersions(version.id, id) < 0).map((version) => layout(root, version.id)).find(hasPlayed) || null;
}

/**
 * Copies settings, servers, packs and worlds to a version that is started for the first time and gets the same mods for it.
 * The old version keeps everything, because a world cannot go back once a newer game has opened it. Returns a summary, or ''.
 */
async function takeOver(root, id, report = () => {}, createLibrary = (files) => new Library(files.game, files.version)) {
  const source = sourceFor(root, id);
  if (!source) return '';
  const target = layout(root, id);
  const notes = [];
  fs.mkdirSync(target.game, { recursive: true });
  for (const name of COPIED) {
    const from = path.join(source.game, name);
    if (!fs.existsSync(from)) continue;
    report(name === 'saves' ? 'Copying your worlds' : 'Taking over your settings', null);
    if (name === 'saves') {
      const { bavail, bsize } = fs.statfsSync(target.game);
      if (size(from) + RESERVE > bavail * bsize) {
        notes.push('There is not enough space for a copy of your worlds, they stay in the old version');
        continue;
      }
    }
    await fs.promises.cp(from, path.join(target.game, name), { recursive: true, force: true, filter: (file) => !(name === 'pulse' && LEFT.includes(path.relative(from, file))) });
  }
  report('Looking for your mods', null);
  try {
    const { missing } = await createLibrary(target).installSame(createLibrary(source));
    if (missing.length) notes.push(`Not available for ${id} yet: ${missing.join(', ')}`);
  } catch {
    notes.push('Your mods could not be looked up. Install them in the library');
  }
  // Last, because it marks the version as used: an interrupted copy starts again.
  fs.copyFileSync(path.join(source.game, OPTIONS), path.join(target.game, OPTIONS));
  return [`Settings and worlds were copied from ${source.version.id}`, ...notes].join('. ');
}

module.exports = { takeOver, sourceFor };
