'use strict';
// Describes a Minecraft version with Fabric for the launcher: where everything comes from, with checksums.
// Usage: node scripts/describe.js <minecraft> <fabric loader> <fabric api> <java> [output file]
const crypto = require('node:crypto');
const fs = require('node:fs');
const path = require('node:path');
const { FABRIC_API_PROJECT, HEADERS } = require('../src/library');
const { getJson } = require('../src/download');
const { mavenPath } = require('../src/libraries');

/** Fabric's own libraries have no checksum in the profile; the repository publishes it next to the file. */
async function checked({ name, url, sha1, size }) {
  if (sha1 && size) return { name, url, sha1, size };
  const address = url + mavenPath(name);
  const [file, expected] = await Promise.all([fetch(address), fetch(`${address}.sha1`)]);
  if (!file.ok || !expected.ok) throw new Error(`Fabric's repository does not have ${name}`);
  const content = Buffer.from(await file.arrayBuffer());
  const actual = crypto.createHash('sha1').update(content).digest('hex');
  if (actual !== (await expected.text()).trim()) throw new Error(`Wrong checksum for ${name}`);
  return { name, url, sha1: actual, size: content.length };
}

async function describe(minecraft, loader, fabricApi, java) {
  const manifest = await getJson('https://piston-meta.mojang.com/mc/game/version_manifest_v2.json');
  const entry = manifest.versions.find((version) => version.id === minecraft);
  if (!entry) throw new Error(`Mojang does not list ${minecraft}`);
  const profile = await getJson(`https://meta.fabricmc.net/v2/versions/loader/${minecraft}/${loader}/profile/json`);
  const versions = await getJson(`https://api.modrinth.com/v2/project/${FABRIC_API_PROJECT}/version?${new URLSearchParams({ game_versions: JSON.stringify([minecraft]), loaders: '["fabric"]' })}`, { headers: HEADERS });
  const api = versions.find((version) => version.version_number === fabricApi);
  if (!api) throw new Error(`Modrinth does not have Fabric API ${fabricApi}`);
  const file = api.files.find((candidate) => candidate.primary) || api.files[0];
  return {
    id: minecraft,
    java: Number(java),
    manifest: { url: entry.url, sha1: entry.sha1 },
    fabricApi: { url: file.url, sha1: file.hashes.sha1, size: file.size },
    profile: {
      ...profile,
      releaseTime: entry.releaseTime,
      time: entry.releaseTime,
      libraries: await Promise.all(profile.libraries.map(checked))
    }
  };
}

module.exports = { describe };

if (require.main === module) {
  const [minecraft, loader, fabricApi, java, output = path.join(__dirname, '..', 'src', 'versions', `${minecraft}.json`)] = process.argv.slice(2);
  describe(minecraft, loader, fabricApi, java).then((version) => {
    fs.writeFileSync(output, `${JSON.stringify(version, null, 2)}\n`);
    console.log(`Described ${minecraft} in ${output}`);
  }).catch((error) => {
    console.error(error.message);
    process.exit(1);
  });
}
