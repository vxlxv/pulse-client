'use strict';
const fs = require('node:fs');
const path = require('node:path');
const { getJson, download, downloadAll } = require('./download');
const { mergeLibraries, vanillaLibraries } = require('./libraries');
const { extract } = require('./zip');

/** The Minecraft versions Pulse Client exists for. */
const VERSIONS = [require('./forge'), require('./fabric')];

function versionOf(id) {
  const version = VERSIONS.find((candidate) => candidate.id === id);
  if (!version) throw new Error(`Unknown version ${id}`);
  return version;
}

/** Folders below the launcher's data folder. Versions share libraries and assets, and have their own worlds and mods. */
function layout(root, id) {
  const version = versionOf(id);
  const java = path.join(root, version.folders.java);
  const game = path.join(root, version.folders.game);
  return {
    root,
    version,
    libraries: path.join(root, 'libraries'),
    assets: path.join(root, 'assets'),
    natives: path.join(root, version.folders.natives),
    java,
    game,
    mods: path.join(game, 'mods'),
    client: path.join(root, 'versions', `${id}.jar`),
    vanillaJson: path.join(root, 'versions', `${id}.json`),
    javaExe: path.join(java, 'bin', 'javaw.exe')
  };
}

/** Mojang's settings for the log of a version. For 1.8.9 they close the Log4Shell hole, which any chat message could use. */
const logSettings = (files, vanilla) => vanilla.logging?.client && path.join(files.assets, 'log_configs', path.basename(vanilla.logging.client.file.id));

const file = (folder, item) => ({ url: item.url, file: path.join(folder, item.path), checksum: item.sha1 && `sha1:${item.sha1}`, size: item.size });

/** Downloads or repairs everything the game needs. `report` receives (text, fraction or null). */
async function install(root, id, report = () => {}) {
  const files = layout(root, id);
  const { version } = files;
  const step = (text) => (done, total) => report(text, total ? Math.min(1, done / total) : null);

  report('Preparing', null);
  await downloadAll([{ url: version.manifest.url, file: files.vanillaJson, checksum: `sha1:${version.manifest.sha1}` }, ...version.downloads(files)]);
  const vanilla = JSON.parse(fs.readFileSync(files.vanillaJson, 'utf8'));

  if (!fs.existsSync(files.javaExe)) await installJava(files, step('Downloading Java'));

  const log = vanilla.logging?.client.file;
  if (log) await downloadAll([{ url: log.url, file: logSettings(files, vanilla), checksum: `sha1:${log.sha1}` }]);

  const libraries = vanillaLibraries(vanilla.libraries);
  const jars = mergeLibraries(libraries.classpath, version.libraries);
  await downloadAll([
    { url: vanilla.downloads.client.url, file: files.client, checksum: `sha1:${vanilla.downloads.client.sha1}`, size: vanilla.downloads.client.size },
    ...jars.map((item) => file(files.libraries, item)),
    ...libraries.natives.map((item) => file(files.libraries, item))
  ], step('Downloading Minecraft'));

  version.finish(files);
  fs.mkdirSync(files.natives, { recursive: true });
  for (const item of libraries.natives) extract(path.join(files.libraries, item.path), files.natives, (name) => (name.endsWith('.dll') ? path.basename(name) : null));

  const index = path.join(files.assets, 'indexes', `${vanilla.assetIndex.id}.json`);
  await downloadAll([{ url: vanilla.assetIndex.url, file: index, checksum: `sha1:${vanilla.assetIndex.sha1}` }]);
  const objects = Object.values(JSON.parse(fs.readFileSync(index, 'utf8')).objects);
  const assets = new Map(objects.map(({ hash, size }) => [hash, {
    url: `https://resources.download.minecraft.net/${hash.slice(0, 2)}/${hash}`,
    file: path.join(files.assets, 'objects', hash.slice(0, 2), hash),
    checksum: `sha1:${hash}`,
    size
  }]));
  await downloadAll([...assets.values()], step('Downloading sounds and languages'));
  fs.mkdirSync(files.mods, { recursive: true });
}

async function installJava(files, progress) {
  const [{ binary }] = await getJson(`https://api.adoptium.net/v3/assets/latest/${files.version.java}/hotspot?os=windows&architecture=x64&image_type=jre`);
  const archive = path.join(files.root, 'java.zip');
  let done = 0;
  await download({ url: binary.package.link, file: archive, checksum: `sha256:${binary.package.checksum}` }, (bytes) => {
    done += bytes;
    progress(done, binary.package.size);
  });
  // Unpack next to the target, so an interruption never leaves half a Java behind.
  const temporary = `${files.java}.new`;
  fs.rmSync(temporary, { recursive: true, force: true });
  extract(archive, temporary, (name) => name.split('/').slice(1).join('/'));
  fs.rmSync(files.java, { recursive: true, force: true });
  fs.renameSync(temporary, files.java);
  fs.rmSync(archive);
}

/** Java arguments for a signed-in session {name, uuid, accessToken}. */
function launchArguments(root, id, session, memoryMb) {
  const files = layout(root, id);
  const vanilla = JSON.parse(fs.readFileSync(files.vanillaJson, 'utf8'));
  const start = files.version.start(files, vanilla);
  const jars = mergeLibraries(vanillaLibraries(vanilla.libraries).classpath, files.version.libraries).map((item) => path.join(files.libraries, item.path));
  const values = {
    auth_player_name: session.name,
    version_name: start.id,
    version_type: 'release',
    game_directory: files.game,
    assets_root: files.assets,
    assets_index_name: vanilla.assetIndex.id,
    natives_directory: files.natives,
    launcher_name: 'pulse-client',
    launcher_version: '1',
    auth_uuid: session.uuid,
    auth_access_token: session.accessToken,
    auth_xuid: '',
    clientid: '',
    user_properties: '{}',
    user_type: 'msa'
  };
  const fill = (list) => list.map((part) => part.replace(/\$\{(\w+)\}/g, (whole, key) => values[key] ?? whole));
  return [
    `-Xmx${memoryMb}M`,
    '-XX:+UseG1GC',
    '-XX:MaxGCPauseMillis=50',
    ...(vanilla.logging?.client ? [vanilla.logging.client.argument.replace('${path}', () => logSettings(files, vanilla))] : []),
    ...fill(start.jvm),
    '-cp',
    [...start.jars, ...jars, files.client].join(path.delimiter),
    start.mainClass,
    ...fill(start.game)
  ];
}

module.exports = { VERSIONS, versionOf, layout, install, launchArguments };
