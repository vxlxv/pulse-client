'use strict';
const assert = require('node:assert/strict');
const crypto = require('node:crypto');
const fs = require('node:fs');
const http = require('node:http');
const os = require('node:os');
const path = require('node:path');
const { after, before, beforeEach, test } = require('node:test');
const { ACCENTS, cleanAccent, clientAccent, syncAccent } = require('../src/accents');
const { Accounts } = require('../src/accounts');
const { Auth } = require('../src/auth');
const { downloadAll } = require('../src/download');
const { launchArguments, layout } = require('../src/game');
const { mavenPath, mergeLibraries, allowedOnWindows } = require('../src/libraries');
const { icoOf, removeOldIcons, saveIcon } = require('../src/icon');
const { Library, isFileName } = require('../src/library');
const { takeOver } = require('../src/takeover');
const { clientAsset, setupAsset } = require('../src/updates');
const { VERSIONS, addVersions, compareVersions, versionOf } = require('../src/versions');
const { extract } = require('../src/zip');

/** Automatic updates change it, so the tests do not name it. */
const NEWEST = VERSIONS[0].id;

let server;
let base;
let folder;
let answers;
let requests;

before(async () => {
  server = http.createServer((request, response) => {
    let body = '';
    request.on('data', (chunk) => { body += chunk; });
    request.on('end', () => {
      requests.push({ url: request.url, body, authorization: request.headers.authorization });
      const answer = answers[request.url];
      const [status, content] = Array.isArray(answer) && Array.isArray(answer[0]) ? answer.shift() : answer || [404, {}];
      response.writeHead(status);
      response.end(Buffer.isBuffer(content) ? content : JSON.stringify(content));
    });
  });
  await new Promise((resolve) => server.listen(0, '127.0.0.1', resolve));
  base = `http://127.0.0.1:${server.address().port}`;
});
after(() => server.close());
beforeEach(() => {
  answers = {};
  requests = [];
  folder = fs.mkdtempSync(path.join(os.tmpdir(), 'pulse-launcher-'));
});

/** A stored (uncompressed) zip with one entry. */
function zip(name, content) {
  const data = Buffer.from(content);
  const local = Buffer.alloc(30);
  local.writeUInt32LE(0x04034b50, 0);
  local.writeUInt16LE(name.length, 26);
  const central = Buffer.alloc(46);
  central.writeUInt32LE(0x02014b50, 0);
  central.writeUInt32LE(data.length, 20);
  central.writeUInt16LE(name.length, 28);
  const end = Buffer.alloc(22);
  end.writeUInt32LE(0x06054b50, 0);
  end.writeUInt16LE(1, 10);
  end.writeUInt32LE(30 + name.length + data.length, 16);
  return Buffer.concat([local, Buffer.from(name), data, central, Buffer.from(name), end]);
}

const auth = () => new Auth('client', { microsoft: `${base}/ms`, xbox: `${base}/xbl`, xsts: `${base}/xsts`, minecraft: base }, async () => {});

function acceptLogin() {
  answers['/xbl'] = [200, { Token: 'X' }];
  answers['/xsts'] = [200, { Token: 'S', DisplayClaims: { xui: [{ uhs: 'hash' }] } }];
  answers['/authentication/login_with_xbox'] = [200, { access_token: 'MC', expires_in: 86400 }];
  answers['/minecraft/profile'] = [200, { id: 'uuid', name: 'Steve' }];
}

test('device login waits for the user and returns the profile', async () => {
  acceptLogin();
  answers['/ms/devicecode'] = [200, { user_code: 'ABCD', verification_uri: 'https://microsoft.com/link', device_code: 'D', interval: 1, expires_in: 60 }];
  answers['/ms/token'] = [[400, { error: 'authorization_pending' }], [200, { access_token: 'M', refresh_token: 'R' }]];
  const code = await auth().begin();
  assert.equal(code.userCode, 'ABCD');
  const account = await code.finish();
  assert.equal(account.name, 'Steve');
  assert.equal(account.refreshToken, 'R');
  assert.match(requests.find((request) => request.url === '/xbl').body, /"RpsTicket":"d=M"/);
  assert.match(requests.find((request) => request.url.includes('login_with_xbox')).body, /XBL3\.0 x=hash;S/);
  assert.equal(requests.at(-1).authorization, 'Bearer MC');
});

test('login problems are explained', async () => {
  acceptLogin();
  answers['/xsts'] = [401, { XErr: 2148916233 }];
  await assert.rejects(auth().minecraft({}), /no Xbox profile/);
  acceptLogin();
  answers['/authentication/login_with_xbox'] = [403, {}];
  await assert.rejects(auth().minecraft({}), /not approved/);
  acceptLogin();
  answers['/minecraft/profile'] = [404, {}];
  await assert.rejects(auth().minecraft({}), /does not own/);
});

test('sessions are renewed, stored encrypted and forgotten when revoked', async () => {
  acceptLogin();
  const vault = { available: () => true, encrypt: (text) => Buffer.from(text).reverse(), decrypt: (data) => Buffer.from(data).reverse().toString() };
  const file = path.join(folder, 'account.bin');
  const accounts = new Accounts(file, auth(), vault);
  accounts.set({ name: 'Steve', uuid: 'uuid', accessToken: 'old', refreshToken: 'R', expiresAt: 0 });
  answers['/ms/token'] = [200, { access_token: 'M', refresh_token: 'R2' }];
  assert.equal((await accounts.session()).accessToken, 'MC');
  assert.equal(new Accounts(file, auth(), vault).account.refreshToken, 'R2');
  accounts.account.expiresAt = 0;
  answers['/ms/token'] = [400, { error: 'invalid_grant' }];
  await assert.rejects(accounts.session(), /sign in again/);
  assert.equal(accounts.current, null);
  assert.equal(fs.existsSync(file), false);
});

test('downloads verify checksums and skip complete files', async () => {
  const content = Buffer.from('hello');
  const sha1 = crypto.createHash('sha1').update(content).digest('hex');
  answers['/file'] = [200, content];
  const good = { url: `${base}/file`, file: path.join(folder, 'a', 'good'), checksum: `sha1:${sha1}`, size: 5 };
  let last;
  assert.equal(await downloadAll([good], (done, total) => { last = [done, total]; }), 1);
  assert.deepEqual(last, [5, 5]);
  assert.equal(await downloadAll([good]), 0);
  const bad = { ...good, file: path.join(folder, 'bad'), checksum: `sha1:${'0'.repeat(40)}` };
  await assert.rejects(downloadAll([bad]), /wrong checksum/);
  assert.deepEqual(fs.readdirSync(folder), ['a']);
});

test('archives cannot write outside their folder', () => {
  const file = path.join(folder, 'evil.zip');
  fs.writeFileSync(file, zip('../evil.txt', 'x'));
  assert.throws(() => extract(file, path.join(folder, 'out')), /Unsafe path/);
  fs.writeFileSync(file, zip('ok.txt', 'fine'));
  extract(file, path.join(folder, 'out'));
  assert.equal(fs.readFileSync(path.join(folder, 'out', 'ok.txt'), 'utf8'), 'fine');
});

test('mods can be added, switched off and on', () => {
  const library = new Library(folder, versionOf('1.8.9'));
  const source = path.join(folder, 'Cool-1.0.jar');
  fs.writeFileSync(source, zip('mcmod.info', '[{"name":"Cool Mod","version":"1.0"}]'));
  library.add('mod', source);
  assert.deepEqual(library.list('mod'), [{ file: 'Cool-1.0.jar', enabled: true, name: 'Cool Mod', version: '1.0' }]);
  library.setEnabled('Cool-1.0.jar', false);
  assert.equal(library.list('mod')[0].enabled, false);
  library.setEnabled('Cool-1.0.jar', true);
  assert.equal(library.list('mod')[0].enabled, true);
  assert.throws(() => library.setEnabled('..\\other.jar', false), /Unknown file/);
  assert.throws(() => library.setEnabled('pulse-client.jar', false), /Unknown file/);
  assert.throws(() => library.add('resourcepack', source), /\.zip/);
  assert.throws(() => library.list('constructor'), /Unknown kind/);
  assert.equal(isFileName('../x.jar', '.jar'), false);
});

test('Fabric mods show their name, and Fabric API belongs to the launcher', async () => {
  const library = new Library(folder, versionOf('1.21.11'));
  const source = path.join(folder, 'cool-fabric.jar');
  fs.writeFileSync(source, zip('fabric.mod.json', '{"schemaVersion":1,"id":"cool","name":"Cool","version":"2.0"}'));
  library.add('mod', source);
  fs.copyFileSync(source, path.join(folder, 'mods', 'fabric-api.jar'));
  assert.deepEqual(library.list('mod'), [{ file: 'cool-fabric.jar', enabled: true, name: 'Cool', version: '2.0' }]);
  assert.throws(() => library.setEnabled('fabric-api.jar', false), /Unknown file/);
  assert.deepEqual(await library.install('mod', 'P7dR8mSH'), []);
});

/** Answers like Modrinth, whose files are fetched from its real address only. */
function modrinth(project, version, filename, dependencies = []) {
  const content = Buffer.from(`${project} ${version}`);
  const file = { url: `https://cdn.modrinth.com/${filename}`, filename, primary: true, hashes: { sha512: crypto.createHash('sha512').update(content).digest('hex') } };
  files[file.url] = content;
  return [{ project_id: project, version_number: version, files: [file], dependencies: dependencies.map((id) => ({ project_id: id, dependency_type: 'required' })) }];
}
const files = {};
async function withModrinth(action) {
  const real = globalThis.fetch;
  globalThis.fetch = (url, options) => (files[url] ? Promise.resolve(new Response(files[url])) : real(url, options));
  try {
    return await action();
  } finally {
    globalThis.fetch = real;
  }
}
const versionsAddress = (project, id, loader) => `/project/${project}/version?${new URLSearchParams({ game_versions: JSON.stringify([id]), loaders: JSON.stringify([loader]) })}`;

test('the library searches for the chosen version and marks what is installed', async () => {
  const library = new Library(folder, versionOf(NEWEST), base);
  const query = (facets, sort) => `/search?${new URLSearchParams({ query: 'x', facets: JSON.stringify(facets), index: sort, offset: '20', limit: '20' })}`;
  const hits = { total_hits: 21, hits: [{ project_id: 'pack', title: 'Pack', author: 'A', description: 'D', downloads: 3, icon_url: null }] };
  answers[query([[`versions:${NEWEST}`], ['project_type:resourcepack'], ['categories:realistic']], 'downloads')] = [200, hits];
  answers[versionsAddress('pack', NEWEST, 'minecraft')] = [200, modrinth('pack', '1', 'Pack 1.zip')];
  const search = () => library.search({ kind: 'resourcepack', query: 'x', sort: 'downloads', category: 'realistic', offset: 20 });
  assert.deepEqual((await search()).items, [{ id: 'pack', name: 'Pack', author: 'A', summary: 'D', downloads: 3, icon: '', installed: false }]);
  await withModrinth(() => library.install('resourcepack', 'pack'));
  assert.ok(fs.existsSync(path.join(folder, 'resourcepacks', 'Pack 1.zip')));
  assert.equal((await search()).items[0].installed, true);
  answers[query([[`versions:${NEWEST}`], ['project_type:shader'], ['categories:iris']], 'relevance')] = [200, { total_hits: 0, hits: [] }];
  assert.equal((await library.search({ kind: 'shader', query: 'x', sort: 'nonsense', category: '"]', offset: 20 })).total, 0);
});

test('installing brings what is needed and replaces the old version', async () => {
  const library = new Library(folder, versionOf(NEWEST), base);
  answers[versionsAddress('main', NEWEST, 'fabric')] = [200, modrinth('main', '1', 'main-1.jar', ['needed', 'P7dR8mSH'])];
  answers[versionsAddress('needed', NEWEST, 'fabric')] = [200, modrinth('needed', '1', 'needed-1.jar')];
  answers[versionsAddress('shader', NEWEST, 'iris')] = [200, modrinth('shader', '1', 'shader-1.zip')];
  answers[versionsAddress('YL57xq9U', NEWEST, 'fabric')] = [200, modrinth('YL57xq9U', '1', 'iris-1.jar')];
  await withModrinth(async () => {
    assert.deepEqual(await library.install('mod', 'main'), ['needed-1.jar', 'main-1.jar']);
    answers[versionsAddress('main', NEWEST, 'fabric')] = [200, modrinth('main', '2', 'main-2.jar')];
    await library.install('mod', 'main');
    assert.deepEqual(await library.install('shader', 'shader'), ['iris-1.jar', 'shader-1.zip']);
  });
  assert.deepEqual(library.list('mod').map((mod) => mod.file), ['iris-1.jar', 'main-2.jar', 'needed-1.jar']);
  answers[versionsAddress('bad', NEWEST, 'fabric')] = [200, [{ project_id: 'bad', files: [{ url: 'https://example.com/bad.jar', filename: 'bad.jar', hashes: {} }] }]];
  await assert.rejects(library.install('mod', 'bad'), /unexpected file/);
  await assert.rejects(library.install('mod', '../x').then((names) => { if (!names.length) throw new Error('refused'); }), /refused/);
});

test('a new version takes over settings, worlds and mods', async () => {
  const [from, to] = ['1.21.11', NEWEST].map((id) => layout(folder, id));
  const write = (file, text) => {
    fs.mkdirSync(path.dirname(file), { recursive: true });
    fs.writeFileSync(file, text);
  };
  assert.equal(await takeOver(folder, NEWEST), '');
  write(path.join(from.game, 'options.txt'), 'fov:0.5');
  write(path.join(from.game, 'saves', 'World', 'level.dat'), 'world');
  write(path.join(from.game, 'pulse', 'config.json'), '{}');
  write(path.join(from.game, 'pulse', 'server', 'server.jar'), 'x');
  const [good, unknown] = [zip('fabric.mod.json', '{"name":"Good"}'), zip('fabric.mod.json', '{"name":"Unknown"}')];
  write(path.join(from.mods, 'good.jar'), good);
  write(path.join(from.mods, 'unknown.jar'), unknown);
  answers['/version_files'] = [200, { [crypto.createHash('sha512').update(good).digest('hex')]: { project_id: 'good' } }];
  answers[versionsAddress('good', NEWEST, 'fabric')] = [200, modrinth('good', '2', 'good-2.jar')];
  const notice = await withModrinth(() => takeOver(folder, NEWEST, () => {}, (files) => new Library(files.game, files.version, base)));
  assert.match(notice, /copied from 1\.21\.11.*Not available for [\d.]+ yet: Unknown/);
  assert.equal(fs.readFileSync(path.join(to.game, 'saves', 'World', 'level.dat'), 'utf8'), 'world');
  assert.ok(fs.existsSync(path.join(from.game, 'saves', 'World', 'level.dat')));
  assert.ok(fs.existsSync(path.join(to.game, 'pulse', 'config.json')) && !fs.existsSync(path.join(to.game, 'pulse', 'server')));
  assert.deepEqual(fs.readdirSync(to.mods), ['good-2.jar']);
  assert.equal(await takeOver(folder, NEWEST), '');
});

test('new Minecraft versions are added, but only from the official sources', () => {
  const known = require(`../src/versions/${NEWEST}.json`);
  const next = structuredClone(known);
  next.id = '99.1';
  next.profile.inheritsFrom = '99.1';
  next.client = { version: '1.4.0', url: 'https://github.com/a/b/releases/download/v1.4.0/pulse-client-mc99.1-1.4.0.jar', sha256: 'a'.repeat(64), size: 1 };
  const changed = (change) => {
    const copy = structuredClone(next);
    change(copy);
    return [copy];
  };
  for (const change of [
    (copy) => { copy.id = '../99.1'; },
    (copy) => { copy.manifest.url = 'https://example.com/x.json'; },
    (copy) => { copy.client.url = 'https://github.com/other/b/releases/download/v1/x.jar'; },
    (copy) => { copy.profile.libraries[0].name = 'a:..\\..\\b:1'; },
    (copy) => { copy.profile.libraries[0].sha1 = ''; },
    (copy) => { delete copy.client; }
  ]) assert.equal(addVersions(changed(change), 'a/b'), false);
  const before = VERSIONS.length;
  // The version that comes with the launcher is not replaced.
  assert.equal(addVersions([{ ...known, client: next.client }], 'a/b'), false);
  assert.equal(versionOf(NEWEST).client, null);
  assert.equal(addVersions([next], 'a/b'), true);
  assert.equal(addVersions([next], 'a/b'), false);
  assert.equal(VERSIONS.length, before + 1);
  assert.equal(VERSIONS[0].id, '99.1');
  assert.equal(layout(folder, '99.1').version.client.version, '1.4.0');
  VERSIONS.shift();
});

test('versions keep their games apart', () => {
  const [modern, old] = [NEWEST, '1.8.9'].map((id) => layout(folder, id));
  assert.deepEqual(VERSIONS.map(({ id }) => id), [VERSIONS[0].id, '1.21.11', '1.8.9']);
  for (const key of ['game', 'mods', 'java', 'natives', 'client', 'vanillaJson']) assert.notEqual(old[key], modern[key]);
  assert.equal(old.game, path.join(folder, 'game'));
  assert.throws(() => layout(folder, '1.7.10'), /Unknown version/);
});

test('modern start arguments are complete and leave out optional features', () => {
  const files = layout(folder, '1.21.11');
  fs.mkdirSync(path.dirname(files.vanillaJson), { recursive: true });
  fs.writeFileSync(files.vanillaJson, JSON.stringify({
    assetIndex: { id: '29' },
    libraries: [{ name: 'g:a:1', downloads: { artifact: { path: 'g/a/1/a-1.jar' } } }],
    arguments: {
      jvm: ['-Dn=${natives_directory}', { rules: [{ action: 'allow', os: { arch: 'x86' } }], value: ['-Xss1M'] }, { rules: [{ action: 'allow', os: { name: 'windows' } }], value: '-Dwindows' }, '-cp', '${classpath}'],
      game: ['--username', '${auth_player_name}', '--xuid', '${auth_xuid}', { rules: [{ action: 'allow', features: { is_demo_user: true } }], value: '--demo' }]
    }
  }));
  const list = launchArguments(folder, '1.21.11', { name: 'Steve', uuid: 'u', accessToken: 't' }, 2048);
  assert.ok(list.includes(`-Dn=${files.natives}`) && list.includes('-Dwindows'));
  assert.ok(!list.includes('--demo') && !list.includes('-Xss1M'));
  assert.equal(list.filter((part) => part === '-cp').length, 1);
  assert.match(list[list.indexOf('-cp') + 1], /fabric-loader-0\.20\.1\.jar.*a-1\.jar.*1\.21\.11\.jar$/);
  assert.equal(list[list.indexOf('-cp') + 2], 'net.fabricmc.loader.impl.launch.knot.KnotClient');
  assert.deepEqual(list.slice(-4), ['--username', 'Steve', '--xuid', '']);
});

test('library rules', () => {
  assert.equal(mavenPath('a.b:c:1'), 'a/b/c/1/c-1.jar');
  assert.deepEqual(mergeLibraries([{ name: 'g:a:1' }, { name: 'g:b:1' }], [{ name: 'g:a:2' }]).map((library) => library.name), ['g:a:2', 'g:b:1']);
  assert.equal(allowedOnWindows([{ action: 'allow' }, { action: 'disallow', os: { name: 'osx' } }]), true);
  assert.equal(allowedOnWindows([{ action: 'allow', os: { name: 'osx' } }]), false);
});

test('updates need a newer version and a published checksum', () => {
  assert.equal(compareVersions('0.10.0', '0.9.9'), 1);
  assert.equal(compareVersions('1.0', '1.0.0'), 0);
  const asset = { name: 'pulse-client-1.1.0.jar', browser_download_url: 'u', digest: `sha256:${'a'.repeat(64)}`, size: 1 };
  const modern = { ...asset, name: 'pulse-client-mc1.21.11-1.2.0.jar' };
  const [forge, fabric] = ['1.8.9', '1.21.11'].map((id) => versionOf(id).asset);
  assert.equal(clientAsset({ assets: [modern, asset] }, forge).version, '1.1.0');
  assert.equal(clientAsset({ assets: [asset, modern] }, fabric).version, '1.2.0');
  assert.equal(clientAsset({ assets: [asset] }, fabric), null);
  assert.equal(clientAsset({ assets: [{ ...asset, digest: null }] }, forge), null);
});

test('the launcher only updates to a newer setup with a checksum', () => {
  const setup = { name: 'PulseClientSetup.exe', browser_download_url: 'u', digest: `sha256:${'b'.repeat(64)}`, size: 1 };
  assert.equal(setupAsset({ tag_name: 'v1.1.0', assets: [setup] }, '1.0.0').version, '1.1.0');
  assert.equal(setupAsset({ tag_name: 'v1.1.0', assets: [setup] }, '1.1.0'), null);
  assert.equal(setupAsset({ tag_name: 'v1.1.0', assets: [{ ...setup, digest: null }] }, '1.0.0'), null);
  assert.equal(setupAsset({ tag_name: 'nightly', assets: [setup] }, '1.0.0'), null);
});

test('a new version replaces the current one in the build and keeps older clients available', () => {
  const { withProperties } = require('../scripts/new-version');
  const { mergeDescriptions } = require('../scripts/release');
  assert.equal(withProperties('version=1\nminecraft=26.4.1\njava=25\n', { minecraft: '26.5', java: 26 }), 'version=1\nminecraft=26.5\njava=26\n');
  const merged = mergeDescriptions([{ id: '26.4.1', client: 'old' }, { id: '1.21.11', client: 'old' }], [{ id: '26.10', client: 'new' }, { id: '1.21.11', client: 'new' }]);
  assert.deepEqual(merged.map(({ id, client }) => `${id} ${client}`), ['26.10 new', '26.4.1 old', '1.21.11 new']);
});

test('the launcher offers the accent colours of the client and refuses broken ones', () => {
  for (const root of ['src', 'fabric/src']) {
    const source = fs.readFileSync(path.join(__dirname, '../..', root, 'main/java/dev/pulse/client/config/AccentSettings.java'), 'utf8');
    const pairs = [...source.matchAll(/PAIRS\.put\("(\w+)", new int\[\] \{0xFF(\w{6}), 0xFF(\w{6})\}/g)].map(([, name, a, b]) => [name, [`#${a.toLowerCase()}`, `#${b.toLowerCase()}`]]);
    assert.deepEqual([['Pulse', ['#8b5cff', '#22d3ee']], ...pairs], Object.entries(ACCENTS));
  }
  assert.equal(cleanAccent({}).accent, 'Pulse');
  assert.equal(cleanAccent({ accent: 'constructor' }).accent, 'Pulse');
  assert.deepEqual(cleanAccent({ accent: 'Custom', accentColors: ['#123456', '#ABCDEF'] }), { accent: 'Custom', accentColors: ['#123456', '#ABCDEF'] });
  assert.deepEqual(cleanAccent({ accentColors: ['red;', '#123456'] }).accentColors, ACCENTS.Pulse);
});

test('launcher and clients share one accent, and a change on either side wins', () => {
  const folder = fs.mkdtempSync(path.join(os.tmpdir(), 'pulse-accent-'));
  try {
    const [a, b, fresh] = ['a', 'b', 'fresh'].map((name) => path.join(folder, name, 'pulse', 'client.json'));
    const write = (file, options) => { fs.mkdirSync(path.dirname(file), { recursive: true }); fs.writeFileSync(file, JSON.stringify(options)); };
    const emerald = { accent: 'Emerald', accentColors: ACCENTS.Pulse };
    write(a, { profile: 'PvP', client: { general: { notifications: false }, interface: { uiScale: 1.2, accent: 'Pulse' } } });
    // An older client knows no accent, a new installation has no file: both take the shared one.
    write(b, { client: { interface: { uiScale: 1 } } });
    assert.deepEqual(syncAccent(emerald, [a, b, fresh], { adopt: false }), emerald);
    for (const file of [a, b, fresh]) assert.equal(clientAccent(file).accent, 'Emerald');
    const kept = JSON.parse(fs.readFileSync(a, 'utf8'));
    assert.deepEqual([kept.profile, kept.client.general.notifications, kept.client.interface.uiScale], ['PvP', false, 1.2]);
    // The player picks own colours in one client.
    write(b, { client: { interface: { accent: 'Custom', accentFirst: '#FF123456', accentSecond: '#80ABCDEF' } } });
    const custom = syncAccent(emerald, [a, b, fresh]);
    assert.deepEqual(custom, { accent: 'Custom', accentColors: ['#123456', '#abcdef'] });
    assert.deepEqual(clientAccent(a), custom);
    assert.deepEqual(syncAccent(custom, [a, b, fresh]), custom);
    // Unknown names and damaged files are left alone.
    fs.writeFileSync(a, '{ damaged');
    assert.deepEqual(syncAccent(custom, [a, b]), custom);
    assert.equal(fs.readFileSync(a, 'utf8'), '{ damaged');
  } finally {
    fs.rmSync(folder, { recursive: true, force: true });
  }
});

test('icons are written as Windows expects them and old ones are removed', () => {
  const picture = (size) => {
    const png = Buffer.alloc(40);
    Buffer.from([0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a]).copy(png);
    png.writeUInt32BE(size, 16);
    png.writeUInt32BE(size, 20);
    return png;
  };
  const icon = icoOf([picture(16), picture(256)]);
  assert.deepEqual([icon.readUInt16LE(2), icon.readUInt16LE(4), icon[6], icon[22], icon.readUInt32LE(18), icon.readUInt32LE(34)], [1, 2, 16, 0, 38, 78]);
  assert.throws(() => icoOf([Buffer.from('not a picture, but long enough')]));
  assert.throws(() => icoOf([picture(300)]));
  const folder = fs.mkdtempSync(path.join(os.tmpdir(), 'pulse-icon-'));
  try {
    const first = saveIcon(folder, [picture(16)]);
    const second = saveIcon(folder, [picture(32)]);
    fs.writeFileSync(path.join(folder, 'icon-mine.ico'), '');
    removeOldIcons(folder, second);
    assert.deepEqual([fs.existsSync(first), fs.existsSync(second), fs.existsSync(path.join(folder, 'icon-mine.ico'))], [false, true, true]);
  } finally {
    fs.rmSync(folder, { recursive: true, force: true });
  }
});
