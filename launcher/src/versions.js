'use strict';
const fs = require('node:fs');
const path = require('node:path');
const { fabricVersion, isDescription } = require('./fabric');

/** -1, 0 or 1 for "1.2.10" style versions. */
function compareVersions(a, b) {
  const left = a.split('.').map(Number);
  const right = b.split('.').map(Number);
  for (let i = 0; i < Math.max(left.length, right.length); i++) {
    const difference = (left[i] || 0) - (right[i] || 0);
    if (difference) return Math.sign(difference);
  }
  return 0;
}

const sort = (list) => list.sort((a, b) => compareVersions(b.id, a.id));
const folder = path.join(__dirname, 'versions');

/** The Minecraft versions Pulse Client exists for, the newest first. Those below come with the launcher. */
const VERSIONS = sort([require('./forge'), ...fs.readdirSync(folder).map((name) => fabricVersion(require(path.join(folder, name))))]);

function versionOf(id) {
  const version = VERSIONS.find((candidate) => candidate.id === id);
  if (!version) throw new Error(`Unknown version ${id}`);
  return version;
}

function isClient(client, repository) {
  return typeof client?.url === 'string' && client.url.startsWith(`https://github.com/${repository}/releases/download/`)
    && /^\d+(\.\d+)*$/.test(client.version) && /^[0-9a-f]{64}$/.test(client.sha256);
}

/** Adds versions that were published after this launcher. Returns whether there was a new one. */
function addVersions(descriptions, repository) {
  let added = false;
  for (const description of Array.isArray(descriptions) ? descriptions : []) {
    if (!isDescription(description) || !isClient(description.client, repository)) continue;
    const index = VERSIONS.findIndex(({ id }) => id === description.id);
    // What comes with the launcher has been tested with it.
    if (index >= 0 && !VERSIONS[index].client) continue;
    if (index >= 0) VERSIONS[index] = fabricVersion(description);
    else {
      VERSIONS.push(fabricVersion(description));
      added = true;
    }
  }
  sort(VERSIONS);
  return added;
}

module.exports = { VERSIONS, addVersions, compareVersions, versionOf };
