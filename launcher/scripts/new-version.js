'use strict';
// Looks for a newer Minecraft release and, when Fabric is ready for it, moves the client in `latest` to it.
// Usage: node scripts/new-version.js [--force]   Prints "version=<id>" when there is something to build, otherwise "version=".
// --force describes and builds the current version again, to try the whole process.
const fs = require('node:fs');
const path = require('node:path');
const { getJson } = require('../src/download');
const { FABRIC_API_PROJECT, HEADERS } = require('../src/library');
const { compareVersions } = require('../src/versions');
const { describe } = require('./describe');

const project = path.join(__dirname, '..', '..');
const propertiesFile = path.join(project, 'latest', 'gradle.properties');

function property(text, name) { return new RegExp(`^${name}=(.*)$`, 'm').exec(text)[1].trim(); }

function withProperties(text, values) {
  return Object.entries(values).reduce((result, [name, value]) => result.replace(new RegExp(`^${name}=.*$`, 'm'), `${name}=${value}`), text);
}

async function main(force) {
  const text = fs.readFileSync(propertiesFile, 'utf8');
  const current = property(text, 'minecraft');
  const { latest, versions } = await getJson('https://piston-meta.mojang.com/mc/game/version_manifest_v2.json');
  const id = force ? current : latest.release;
  if (!force && compareVersions(id, current) <= 0) return { id: '', reason: `${current} is still the newest` };

  const loaders = await getJson(`https://meta.fabricmc.net/v2/versions/loader/${id}`);
  const loader = (loaders.find((entry) => entry.loader.stable) || loaders[0])?.loader.version;
  if (!loader) return { id: '', reason: `Fabric is not ready for ${id} yet` };
  const query = new URLSearchParams({ game_versions: JSON.stringify([id]), loaders: '["fabric"]' });
  const [api] = await getJson(`https://api.modrinth.com/v2/project/${FABRIC_API_PROJECT}/version?${query}`, { headers: HEADERS });
  if (!api) return { id: '', reason: `Fabric API is not ready for ${id} yet` };

  const game = await getJson(versions.find((version) => version.id === id).url);
  const java = game.javaVersion.majorVersion;
  const { sha1, size } = game.downloads.server;
  fs.writeFileSync(propertiesFile, withProperties(text, { minecraft: id, java, loader, fabricApi: api.version_number, serverSha1: sha1, serverSize: size }));

  const folder = path.join(__dirname, '..', 'src', 'versions');
  const description = await describe(id, loader, api.version_number, java);
  fs.rmSync(path.join(folder, `${current}.json`), { force: true });
  fs.writeFileSync(path.join(folder, `${id}.json`), `${JSON.stringify(description, null, 2)}\n`);

  // The website lists every version, the newest first.
  const site = path.join(project, 'site', 'versions.json');
  const listed = JSON.parse(fs.readFileSync(site, 'utf8')).filter((version) => version.id !== id).map(({ id: other, loader: name }) => ({ id: other, loader: name }));
  fs.writeFileSync(site, `${JSON.stringify([{ id, loader: 'fabric', newest: true }, ...listed])}\n`);
  return { id, reason: `Moved from ${current} to ${id}` };
}

module.exports = { withProperties };

if (require.main === module) {
  main(process.argv.includes('--force')).then(({ id, reason }) => {
    console.error(reason);
    console.log(`version=${id}`);
  }).catch((error) => {
    console.error(error);
    process.exit(1);
  });
}
