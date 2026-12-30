'use strict';
// Writes src/forge-libraries.json: where each library of the Forge version is and its checksum.
// Usage: node scripts/pin-forge.js <forge-installer.jar>
const crypto = require('node:crypto');
const fs = require('node:fs');
const path = require('node:path');
const { mavenPath } = require('../src/game');
const { readZip } = require('../src/zip');

const SOURCES = ['https://libraries.minecraft.net/', 'https://maven.minecraftforge.net/'];

async function pin(library) {
  for (const source of SOURCES) {
    const url = source + mavenPath(library.name);
    const response = await fetch(url);
    if (!response.ok) continue;
    const data = Buffer.from(await response.arrayBuffer());
    const sha1 = crypto.createHash('sha1').update(data).digest('hex');
    // Forge lists the checksums it knows; a difference has to be looked at by a person.
    if (library.checksums && !library.checksums.includes(sha1)) console.warn(`${library.name}: ${sha1} is not in Forge's list`);
    return { name: library.name, path: mavenPath(library.name), url, sha1, size: data.length };
  }
  throw new Error(`No source has ${library.name}`);
}

(async () => {
  const profile = JSON.parse(readZip(process.argv[2]).find((entry) => entry.name === 'install_profile.json').read().toString('utf8'));
  const wanted = profile.versionInfo.libraries.filter((library) => library.clientreq !== false && library.name !== profile.install.path);
  const pinned = await Promise.all(wanted.map(pin));
  fs.writeFileSync(path.join(__dirname, '..', 'src', 'forge-libraries.json'), `${JSON.stringify(pinned, null, 2)}\n`);
  console.log(`${pinned.length} libraries`);
})();
