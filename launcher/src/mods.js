'use strict';
const fs = require('node:fs');
const path = require('node:path');
const { getJson, download } = require('./download');
const { readZip } = require('./zip');

const API = 'https://api.modrinth.com/v2';
const CDN = 'https://cdn.modrinth.com/';
const OFF = '.disabled';
const PULSE = 'pulse-client.jar';
const FABRIC_API = 'fabric-api.jar';
const FABRIC_API_PROJECT = 'P7dR8mSH';
/** These belong to the launcher and are updated by it. */
const OWN = [PULSE, FABRIC_API];
const HEADERS = { 'User-Agent': 'forge-mod-launcher/1.0' };

function isModName(name) { return /^[^\\/:*?"<>|]+\.jar$/i.test(name) && !name.startsWith('.'); }

/** Reads fabric.mod.json or mcmod.info, which mods write in several shapes and not always as valid JSON. */
function describe(file) {
  const fallback = { name: path.basename(file).replace(OFF, '').replace(/\.jar$/i, ''), version: '' };
  try {
    const entry = readZip(file).find((candidate) => candidate.name === 'mcmod.info' || candidate.name === 'fabric.mod.json');
    if (!entry) return fallback;
    const info = JSON.parse(entry.read().toString('utf8').replace(/[\r\n\t]/g, ' '));
    const mod = Array.isArray(info) ? info[0] : entry.name === 'fabric.mod.json' ? info : info.modList?.[0];
    const version = String(mod?.version ?? '');
    return { name: String(mod?.name || fallback.name), version: version.includes('${') ? '' : version };
  } catch {
    return fallback;
  }
}

class Mods {
  /** `version` says which Minecraft and mod loader the folder is for: {id, loader, loaderName}. */
  constructor(folder, version) {
    this.folder = folder;
    this.version = version;
  }

  list() {
    fs.mkdirSync(this.folder, { recursive: true });
    return fs.readdirSync(this.folder)
      .filter((name) => isModName(name.replace(OFF, '')) && !OWN.includes(name.replace(OFF, '')))
      .map((name) => ({ file: name.replace(OFF, ''), enabled: !name.endsWith(OFF), ...describe(path.join(this.folder, name)) }))
      .sort((a, b) => a.name.localeCompare(b.name));
  }

  /** Path of an installed mod. Names come from the interface, so they are checked. */
  locate(name) {
    if (!isModName(name) || OWN.includes(name)) throw new Error('Unknown mod');
    const file = path.join(this.folder, name);
    return fs.existsSync(file) ? file : `${file}${OFF}`;
  }

  setEnabled(name, enabled) {
    const from = this.locate(name);
    const to = path.join(this.folder, enabled ? name : `${name}${OFF}`);
    if (from !== to) fs.renameSync(from, to);
  }

  add(source) {
    const name = path.basename(source);
    if (!isModName(name) || OWN.includes(name)) throw new Error('Mods are .jar files');
    readZip(source);
    fs.mkdirSync(this.folder, { recursive: true });
    fs.rmSync(path.join(this.folder, `${name}${OFF}`), { force: true });
    fs.copyFileSync(source, path.join(this.folder, name));
  }

  /** Mods for exactly this game version on Modrinth. */
  async search(query) {
    const facets = JSON.stringify([[`versions:${this.version.id}`], [`categories:${this.version.loader}`], ['project_type:mod']]);
    const found = await getJson(`${API}/search?${new URLSearchParams({ query, facets, limit: '20' })}`, { headers: HEADERS });
    return found.hits.map((hit) => ({ id: hit.project_id, name: hit.title, author: hit.author, summary: hit.description, downloads: hit.downloads, icon: hit.icon_url || '' }));
  }

  /** Installs the newest version of a project together with the mods it requires. Returns the file names. */
  async install(project, seen = new Set()) {
    if (!/^[\w-]+$/.test(project) || seen.has(project)) return [];
    seen.add(project);
    // Two copies of Fabric API would stop the game, and the launcher already installs one.
    if (project === FABRIC_API_PROJECT) return [];
    const query = new URLSearchParams({ game_versions: JSON.stringify([this.version.id]), loaders: JSON.stringify([this.version.loader]) });
    const versions = await getJson(`${API}/project/${project}/version?${query}`, { headers: HEADERS });
    if (versions.length === 0) throw new Error(`There is no version for Minecraft ${this.version.id} with ${this.version.loaderName}`);
    const [version] = versions;
    const file = version.files.find((candidate) => candidate.primary) || version.files[0];
    if (!file.url.startsWith(CDN) || !isModName(file.filename)) throw new Error('Modrinth returned an unexpected file');
    const names = [];
    for (const dependency of version.dependencies || []) {
      if (dependency.dependency_type === 'required' && dependency.project_id) names.push(...await this.install(dependency.project_id, seen));
    }
    await download({ url: file.url, file: path.join(this.folder, file.filename), checksum: `sha512:${file.hashes.sha512}` });
    fs.rmSync(path.join(this.folder, `${file.filename}${OFF}`), { force: true });
    return [...names, file.filename];
  }
}

module.exports = { Mods, PULSE, FABRIC_API, isModName, describe };
