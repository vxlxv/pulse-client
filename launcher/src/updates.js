'use strict';
const fs = require('node:fs');
const path = require('node:path');
const { getJson, download, downloadAll } = require('./download');
const { PULSE } = require('./library');
const { addVersions, compareVersions } = require('./versions');

/** Finds the client JAR whose name matches `pattern` in a GitHub release; only accepts files GitHub published a checksum for. */
function clientAsset(release, pattern) {
  for (const asset of release.assets || []) {
    const match = pattern.exec(asset.name);
    if (match && /^sha256:[0-9a-f]{64}$/.test(asset.digest || '')) return { version: match[1], url: asset.browser_download_url, checksum: asset.digest, size: asset.size };
  }
  return null;
}

/** Finds a setup file in a release that is newer than this launcher. */
function setupAsset(release, version) {
  const newer = /^v(\d+(?:\.\d+)*)$/.exec(release.tag_name || '');
  if (!newer || compareVersions(newer[1], version) <= 0) return null;
  const asset = (release.assets || []).find((candidate) => candidate.name === 'PulseClientSetup.exe');
  if (!asset || !/^sha256:[0-9a-f]{64}$/.test(asset.digest || '')) return null;
  return { version: newer[1], url: asset.browser_download_url, checksum: asset.digest, size: asset.size };
}

/**
 * Downloads a newer setup and returns its path, or null. Each version is tried once a day at most,
 * so that a setup that cannot be installed does not restart the launcher again and again.
 */
async function downloadSetup({ folder, version, repository, report = () => {}, now = Date.now() }) {
  if (!repository) return null;
  const asset = setupAsset(await getJson(`https://api.github.com/repos/${repository}/releases/latest`), version);
  const memory = path.join(folder, 'attempt.json');
  if (!asset) {
    fs.rmSync(folder, { recursive: true, force: true });
    return null;
  }
  let last = {};
  try {
    last = JSON.parse(fs.readFileSync(memory, 'utf8'));
  } catch {
    // No attempt yet.
  }
  if (last.version === asset.version && now - last.at < 24 * 60 * 60 * 1000) return null;
  const file = path.join(folder, `PulseClientSetup-${asset.version}.exe`);
  await downloadAll([{ url: asset.url, file, checksum: asset.checksum, size: asset.size }], (done, total) => report(`Updating the launcher to ${asset.version}`, done / total));
  fs.writeFileSync(memory, JSON.stringify({ version: asset.version, at: now }));
  return file;
}

function installedVersion(modsFolder) {
  const file = path.join(modsFolder, '..', 'pulse-client.version');
  return fs.existsSync(path.join(modsFolder, PULSE)) && fs.existsSync(file) ? fs.readFileSync(file, 'utf8').trim() : null;
}

function setInstalled(modsFolder, version) { fs.writeFileSync(path.join(modsFolder, '..', 'pulse-client.version'), version); }

/**
 * Learns about Minecraft versions that came out after this launcher. The list is an asset of the newest release and
 * kept in `file` for starts without a connection. Returns whether there is a new version.
 */
async function updateVersions({ file, repository }) {
  if (!repository) return false;
  const release = await getJson(`https://api.github.com/repos/${repository}/releases/latest`);
  const asset = (release.assets || []).find((candidate) => candidate.name === 'versions.json' && /^sha256:[0-9a-f]{64}$/.test(candidate.digest || ''));
  if (!asset) return false;
  await downloadAll([{ url: asset.browser_download_url, file, checksum: asset.digest }]);
  return addVersions(JSON.parse(fs.readFileSync(file, 'utf8')), repository);
}

/** Installs the bundled client if it is newer, then a newer release if there is one and the network allows. */
async function updateClient({ modsFolder, bundled, published, pattern, repository, report = () => {} }) {
  fs.mkdirSync(modsFolder, { recursive: true });
  const target = path.join(modsFolder, PULSE);
  let version = installedVersion(modsFolder);
  if (bundled && (!version || compareVersions(bundled.version, version) > 0)) {
    fs.copyFileSync(bundled.file, target);
    version = bundled.version;
    setInstalled(modsFolder, version);
  }
  const candidates = published ? [{ ...published, checksum: `sha256:${published.sha256}` }] : [];
  try {
    if (repository) candidates.unshift(clientAsset(await getJson(`https://api.github.com/repos/${repository}/releases/latest`), pattern));
  } catch {
    // Offline or no release yet: the installed version still works.
  }
  for (const asset of candidates) {
    if (!asset || version && compareVersions(asset.version, version) <= 0) continue;
    report(`Updating Pulse Client to ${asset.version}`, null);
    try {
      await download({ url: asset.url, file: target, checksum: asset.checksum });
      version = asset.version;
      setInstalled(modsFolder, version);
    } catch (error) {
      if (!version) throw error;
    }
  }
  return version;
}

module.exports = { clientAsset, setupAsset, downloadSetup, installedVersion, updateClient, updateVersions };
