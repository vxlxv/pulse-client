'use strict';
const crypto = require('node:crypto');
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
const IRIS_PROJECT = 'YL57xq9U';
/** These belong to the launcher and are updated by it. */
const OWN = [PULSE, FABRIC_API];
const HEADERS = { 'User-Agent': 'pulse-launcher/1.0' };
const PAGE = 20;
const SORTINGS = ['relevance', 'downloads', 'follows', 'newest', 'updated'];

/** What the library offers, by Modrinth's project types. */
const KINDS = {
  mod: { folder: 'mods', extension: '.jar', loaders: (version) => [version.loader] },
  resourcepack: { folder: 'resourcepacks', extension: '.zip', loaders: () => ['minecraft'] },
  shader: { folder: 'shaderpacks', extension: '.zip', loaders: (version) => (version.loader === 'fabric' ? ['iris'] : ['optifine']) }
};

function isFileName(name, extension) { return /^[^\\/:*?"<>|]+$/.test(name) && !name.startsWith('.') && name.toLowerCase().endsWith(extension); }

function kindOf(kind) {
  if (!Object.hasOwn(KINDS, kind)) throw new Error('Unknown kind');
  return KINDS[kind];
}

/** Reads fabric.mod.json or mcmod.info, which mods write in several shapes and not always as valid JSON. */
function describe(file) {
  const fallback = { name: path.basename(file).replace(OFF, '').replace(/\.(jar|zip)$/i, ''), version: '' };
  if (!/\.jar(\.disabled)?$/i.test(file)) return fallback;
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

/** Mods, texture packs and shaders of one Minecraft version, and what Modrinth offers for it. */
class Library {
  /** `version` says which Minecraft and mod loader the game folder is for: {id, loader, loaderName}. */
  constructor(game, version, api = API) {
    this.game = game;
    this.version = version;
    this.api = api;
    this.record = path.join(game, 'library.json');
  }

  folder(kind) { return path.join(this.game, kindOf(kind).folder); }

  isValid(kind, name) { return isFileName(name, kindOf(kind).extension) && !(kind === 'mod' && OWN.includes(name)); }

  list(kind) {
    const folder = this.folder(kind);
    fs.mkdirSync(folder, { recursive: true });
    return fs.readdirSync(folder)
      .filter((name) => this.isValid(kind, name.replace(OFF, '')))
      .map((name) => ({ file: name.replace(OFF, ''), enabled: !name.endsWith(OFF), ...describe(path.join(folder, name)) }))
      .sort((a, b) => a.name.localeCompare(b.name));
  }

  /** Path of an installed file. Names come from the interface, so they are checked. */
  locate(kind, name) {
    if (!this.isValid(kind, name)) throw new Error('Unknown file');
    const file = path.join(this.folder(kind), name);
    return fs.existsSync(file) ? file : `${file}${OFF}`;
  }

  /** Only mods can be switched off here; packs and shaders are chosen in the game. */
  setEnabled(name, enabled) {
    const from = this.locate('mod', name);
    const to = path.join(this.folder('mod'), enabled ? name : `${name}${OFF}`);
    if (from !== to) fs.renameSync(from, to);
  }

  add(kind, source) {
    const name = path.basename(source);
    if (!this.isValid(kind, name)) throw new Error(`This needs a ${kindOf(kind).extension} file`);
    readZip(source);
    const folder = this.folder(kind);
    fs.mkdirSync(folder, { recursive: true });
    fs.rmSync(path.join(folder, `${name}${OFF}`), { force: true });
    fs.copyFileSync(source, path.join(folder, name));
  }

  /** Which project a file came from, to mark what is installed and to replace old versions. */
  installed() {
    let record = {};
    try {
      record = JSON.parse(fs.readFileSync(this.record, 'utf8'));
    } catch {
      // Nothing was installed from the library yet.
    }
    return Object.fromEntries(Object.entries(record).filter(([, { kind, file }]) => Object.hasOwn(KINDS, kind) && this.isValid(kind, String(file)) && fs.existsSync(this.locate(kind, file))));
  }

  categories(kind) {
    kindOf(kind);
    return getJson(`${this.api}/tag/category`, { headers: HEADERS }).then((list) => list.filter((entry) => entry.project_type === kind && entry.header === 'categories').map((entry) => entry.name));
  }

  /** Projects with a version for exactly this game. Without words these are the most popular ones. */
  async search({ kind, query = '', sort = 'relevance', category = '', offset = 0 }) {
    const facets = [[`versions:${this.version.id}`], [`project_type:${kind}`]];
    // Texture packs do not depend on a loader.
    if (kind !== 'resourcepack') facets.push(kindOf(kind).loaders(this.version).map((loader) => `categories:${loader}`));
    if (/^[\w-]+$/.test(category)) facets.push([`categories:${category}`]);
    const found = await getJson(`${this.api}/search?${new URLSearchParams({
      query: String(query).slice(0, 100),
      facets: JSON.stringify(facets),
      index: SORTINGS.includes(sort) ? sort : 'relevance',
      offset: String(Math.max(0, Math.floor(Number(offset)) || 0)),
      limit: String(PAGE)
    })}`, { headers: HEADERS });
    const installed = this.installed();
    return {
      total: found.total_hits,
      items: found.hits.map((hit) => ({
        id: hit.project_id, name: hit.title, author: hit.author, summary: hit.description, downloads: hit.downloads, icon: hit.icon_url || '',
        installed: hit.project_id === FABRIC_API_PROJECT || Object.hasOwn(installed, hit.project_id)
      }))
    };
  }

  /** Installs the newest version of a project together with the mods it requires. Returns the file names. */
  async install(kind, project, seen = new Set()) {
    const { loaders, extension } = kindOf(kind);
    if (!/^[\w-]+$/.test(project) || seen.has(project)) return [];
    seen.add(project);
    // Two copies of Fabric API would stop the game, and the launcher already installs one.
    if (project === FABRIC_API_PROJECT) return [];
    const query = new URLSearchParams({ game_versions: JSON.stringify([this.version.id]), loaders: JSON.stringify(loaders(this.version)) });
    const versions = await getJson(`${this.api}/project/${project}/version?${query}`, { headers: HEADERS });
    if (versions.length === 0) throw new Error(`There is no version for Minecraft ${this.version.id}${kind === 'mod' ? ` with ${this.version.loaderName}` : ''}`);
    const [version] = versions;
    const file = version.files.find((candidate) => candidate.primary) || version.files[0];
    if (!file?.url.startsWith(CDN) || !isFileName(file.filename, extension) || !this.isValid(kind, file.filename)) throw new Error('Modrinth returned an unexpected file');
    const names = [];
    if (kind === 'mod') {
      for (const dependency of version.dependencies || []) {
        if (dependency.dependency_type === 'required' && dependency.project_id) names.push(...await this.install('mod', dependency.project_id, seen));
      }
    }
    // Shaders do nothing without a mod that draws them.
    if (kind === 'shader' && this.version.loader === 'fabric' && !this.installed()[IRIS_PROJECT] && !this.list('mod').some((mod) => mod.name === 'Iris')) names.push(...await this.install('mod', IRIS_PROJECT, seen));
    const folder = this.folder(kind);
    await download({ url: file.url, file: path.join(folder, file.filename), checksum: `sha512:${file.hashes.sha512}` });
    fs.rmSync(path.join(folder, `${file.filename}${OFF}`), { force: true });
    const installed = this.installed();
    const before = installed[version.project_id];
    if (before && before.kind === kind && before.file !== file.filename) fs.rmSync(this.locate(kind, before.file), { force: true });
    installed[version.project_id] = { kind, file: file.filename };
    fs.writeFileSync(this.record, JSON.stringify(installed, null, 2));
    return [...names, file.filename];
  }

  /** Installs the versions for this game of all mods in another folder. Returns the names that are not available. */
  async installSame(other) {
    const mods = other.list('mod').map((mod) => ({ ...mod, hash: crypto.createHash('sha512').update(fs.readFileSync(other.locate('mod', mod.file))).digest('hex') }));
    if (!mods.length) return { installed: [], missing: [] };
    const known = await getJson(`${this.api}/version_files`, {
      method: 'POST',
      headers: { ...HEADERS, 'Content-Type': 'application/json' },
      body: JSON.stringify({ hashes: mods.map((mod) => mod.hash), algorithm: 'sha512' })
    });
    const seen = new Set();
    const installed = [];
    const missing = [];
    for (const mod of mods) {
      const project = known[mod.hash]?.project_id;
      try {
        if (!project) throw new Error('Not from Modrinth');
        await this.install('mod', project, seen);
        installed.push(mod.name);
        const entry = this.installed()[project];
        if (!mod.enabled && entry) this.setEnabled(entry.file, false);
      } catch {
        missing.push(mod.name);
      }
    }
    return { installed, missing };
  }
}

module.exports = { Library, KINDS, PULSE, FABRIC_API, FABRIC_API_PROJECT, HEADERS, isFileName, describe };
