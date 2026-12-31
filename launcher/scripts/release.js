'use strict';
// Writes versions.json, from which launchers learn about Minecraft versions that are newer than they are.
// Usage: node scripts/release.js <release tag> <output file> [previous versions.json]
const crypto = require('node:crypto');
const fs = require('node:fs');
const path = require('node:path');
const { compareVersions } = require('../src/versions');

const project = path.join(__dirname, '..', '..');
const { repository } = require('../config.json');

/** Versions that are not built any more keep the client of the release they were last part of. */
function mergeDescriptions(previous, current) {
  const ids = new Set(current.map(({ id }) => id));
  return [...current, ...previous.filter(({ id }) => !ids.has(id))].sort((a, b) => compareVersions(b.id, a.id));
}

function clientOf(id, tag) {
  for (const name of ['latest', 'fabric']) {
    const folder = path.join(project, name, 'build', 'libs');
    const version = /^version=(.+)$/m.exec(fs.readFileSync(path.join(project, name, 'gradle.properties'), 'utf8'))[1].trim();
    const file = `pulse-client-mc${id}-${version}.jar`;
    if (!fs.existsSync(path.join(folder, file))) continue;
    const content = fs.readFileSync(path.join(folder, file));
    return { version, url: `https://github.com/${repository}/releases/download/${tag}/${file}`, sha256: crypto.createHash('sha256').update(content).digest('hex'), size: content.length };
  }
  return null;
}

module.exports = { mergeDescriptions };

if (require.main === module) {
  const [tag, output, previousFile] = process.argv.slice(2);
  const previous = previousFile && fs.existsSync(previousFile) ? JSON.parse(fs.readFileSync(previousFile, 'utf8')) : [];
  const folder = path.join(__dirname, '..', 'src', 'versions');
  const current = fs.readdirSync(folder).map((name) => JSON.parse(fs.readFileSync(path.join(folder, name), 'utf8')))
    .map((description) => ({ ...description, client: clientOf(description.id, tag) }))
    // A version that was not built now is already in the previous list.
    .filter(({ client }) => client);
  const all = mergeDescriptions(previous, current);
  if (!all.length) throw new Error('No client has been built');
  fs.writeFileSync(output, JSON.stringify(all));
  console.log(all.map(({ id, client }) => `${id}: client ${client.version}`).join('\n'));
}
