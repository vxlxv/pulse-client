'use strict';
const assert = require('node:assert/strict');
const crypto = require('node:crypto');
const fs = require('node:fs');
const http = require('node:http');
const os = require('node:os');
const path = require('node:path');
const { after, before, beforeEach, test } = require('node:test');
const { Accounts } = require('../src/accounts');
const { Auth } = require('../src/auth');
const { downloadAll } = require('../src/download');
const { VERSIONS, launchArguments, layout, versionOf } = require('../src/game');
const { mavenPath, mergeLibraries, allowedOnWindows } = require('../src/libraries');
const { Mods, isModName } = require('../src/mods');
const { clientAsset, compareVersions, setupAsset } = require('../src/updates');
const { extract } = require('../src/zip');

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
  const mods = new Mods(path.join(folder, 'mods'), versionOf('1.8.9'));
  const source = path.join(folder, 'Cool-1.0.jar');
  fs.writeFileSync(source, zip('mcmod.info', '[{"name":"Cool Mod","version":"1.0"}]'));
  mods.add(source);
  assert.deepEqual(mods.list(), [{ file: 'Cool-1.0.jar', enabled: true, name: 'Cool Mod', version: '1.0' }]);
  mods.setEnabled('Cool-1.0.jar', false);
  assert.equal(mods.list()[0].enabled, false);
  mods.setEnabled('Cool-1.0.jar', true);
  assert.equal(mods.list()[0].enabled, true);
  assert.throws(() => mods.setEnabled('..\\other.jar', false), /Unknown mod/);
  assert.throws(() => mods.setEnabled('pulse-client.jar', false), /Unknown mod/);
  assert.equal(isModName('../x.jar'), false);
});

test('Fabric mods show their name, and Fabric API belongs to the launcher', async () => {
  const mods = new Mods(path.join(folder, 'mods'), versionOf('1.21.11'));
  const source = path.join(folder, 'cool-fabric.jar');
  fs.writeFileSync(source, zip('fabric.mod.json', '{"schemaVersion":1,"id":"cool","name":"Cool","version":"2.0"}'));
  mods.add(source);
  fs.copyFileSync(source, path.join(folder, 'mods', 'fabric-api.jar'));
  assert.deepEqual(mods.list(), [{ file: 'cool-fabric.jar', enabled: true, name: 'Cool', version: '2.0' }]);
  assert.throws(() => mods.setEnabled('fabric-api.jar', false), /Unknown mod/);
  assert.deepEqual(await mods.install('P7dR8mSH'), []);
});

test('versions keep their games apart', () => {
  const [old, modern] = VERSIONS.map(({ id }) => layout(folder, id));
  for (const key of ['game', 'mods', 'java', 'natives', 'client', 'vanillaJson']) assert.notEqual(old[key], modern[key]);
  assert.equal(old.game, path.join(folder, 'game'));
  assert.throws(() => layout(folder, '1.7.10'), /Unknown version/);
});

test('modern start arguments are complete and leave out optional features', () => {
  const files = layout(folder, '1.21.11');
  fs.mkdirSync(path.dirname(files.vanillaJson), { recursive: true });
  fs.writeFileSync(files.vanillaJson, JSON.stringify({
    assetIndex: { id: '29' },
    logging: { client: { argument: '-Dlog=${path}', file: { id: '../log.xml' } } },
    libraries: [{ name: 'g:a:1', downloads: { artifact: { path: 'g/a/1/a-1.jar' } } }],
    arguments: {
      jvm: ['-Dn=${natives_directory}', { rules: [{ action: 'allow', os: { arch: 'x86' } }], value: ['-Xss1M'] }, { rules: [{ action: 'allow', os: { name: 'windows' } }], value: '-Dwindows' }, '-cp', '${classpath}'],
      game: ['--username', '${auth_player_name}', '--xuid', '${auth_xuid}', { rules: [{ action: 'allow', features: { is_demo_user: true } }], value: '--demo' }]
    }
  }));
  const list = launchArguments(folder, '1.21.11', { name: 'Steve', uuid: 'u', accessToken: 't' }, 2048);
  assert.ok(list.includes(`-Dn=${files.natives}`) && list.includes('-Dwindows'));
  assert.ok(list.includes(`-Dlog=${path.join(files.assets, 'log_configs', 'log.xml')}`));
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
  const [forge, fabric] = VERSIONS.map((version) => version.asset);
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
