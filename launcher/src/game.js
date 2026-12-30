'use strict';
const fs = require('node:fs');
const path = require('node:path');
const { getJson, download, downloadAll } = require('./download');
const { extract, readZip } = require('./zip');
const forgeLibraries = require('./forge-libraries.json');

const MINECRAFT = '1.8.9';
const MINECRAFT_JSON = 'https://piston-meta.mojang.com/v1/packages/d546f1707a3f2b7d034eece5ea2e311eda875787/1.8.9.json';
const MINECRAFT_JSON_SHA1 = 'd546f1707a3f2b7d034eece5ea2e311eda875787';
const FORGE = '1.8.9-11.15.1.2318-1.8.9';
const FORGE_INSTALLER = `https://maven.minecraftforge.net/net/minecraftforge/forge/${FORGE}/forge-${FORGE}-installer.jar`;
const FORGE_INSTALLER_SHA256 = 'f9fdf4945ca02d73ec6cc46300942f4e199e4add068877d517157b3677563656';
const JAVA_INFO = 'https://api.adoptium.net/v3/assets/latest/8/hotspot?os=windows&architecture=x64&image_type=jre';

/** Folders below the launcher's data folder. */
function layout(root) {
  return {
    root,
    libraries: path.join(root, 'libraries'),
    assets: path.join(root, 'assets'),
    natives: path.join(root, 'natives'),
    java: path.join(root, 'java'),
    game: path.join(root, 'game'),
    mods: path.join(root, 'game', 'mods'),
    client: path.join(root, 'versions', `${MINECRAFT}.jar`),
    vanillaJson: path.join(root, 'versions', `${MINECRAFT}.json`),
    forgeInstaller: path.join(root, 'versions', 'forge-installer.jar'),
    javaExe: path.join(root, 'java', 'bin', 'javaw.exe')
  };
}

/** "group:name:version[:classifier]" to its path in a Maven repository. */
function mavenPath(name) {
  const [group, artifact, version, classifier] = name.split(':');
  return `${group.replaceAll('.', '/')}/${artifact}/${version}/${artifact}-${version}${classifier ? `-${classifier}` : ''}.jar`;
}

function allowedOnWindows(rules) {
  if (!rules) return true;
  let allowed = false;
  for (const rule of rules) if (!rule.os || rule.os.name === 'windows') allowed = rule.action === 'allow';
  return allowed;
}

/** Splits the vanilla library list into classpath entries and archives with DLLs. */
function vanillaLibraries(libraries) {
  const result = { classpath: [], natives: [] };
  for (const library of libraries) {
    if (!allowedOnWindows(library.rules)) continue;
    const { artifact, classifiers } = library.downloads;
    if (artifact) result.classpath.push({ name: library.name, ...artifact });
    const key = library.natives?.windows?.replace('${arch}', '64');
    if (key && classifiers?.[key]) result.natives.push(classifiers[key]);
  }
  return result;
}

/** Libraries by "group:artifact"; Forge's versions replace those of the game. */
function mergeLibraries(vanilla, forge) {
  const key = (name) => name.split(':').slice(0, 2).join(':');
  const replaced = new Set(forge.map((library) => key(library.name)));
  return [...forge, ...vanilla.filter((library) => !replaced.has(key(library.name)))];
}

function forgeProfile(files) {
  const entry = readZip(files.forgeInstaller).find((candidate) => candidate.name === 'install_profile.json');
  return JSON.parse(entry.read().toString('utf8'));
}

const file = (folder, item) => ({ url: item.url, file: path.join(folder, item.path), checksum: item.sha1 && `sha1:${item.sha1}`, size: item.size });

/** Downloads or repairs everything the game needs. `report` receives (text, fraction or null). */
async function install(root, report = () => {}) {
  const files = layout(root);
  const step = (text) => (done, total) => report(text, total ? Math.min(1, done / total) : null);

  report('Preparing', null);
  await downloadAll([
    { url: MINECRAFT_JSON, file: files.vanillaJson, checksum: `sha1:${MINECRAFT_JSON_SHA1}` },
    { url: FORGE_INSTALLER, file: files.forgeInstaller, checksum: `sha256:${FORGE_INSTALLER_SHA256}` }
  ]);
  const vanilla = JSON.parse(fs.readFileSync(files.vanillaJson, 'utf8'));

  if (!fs.existsSync(files.javaExe)) await installJava(files, step('Downloading Java'));

  const libraries = vanillaLibraries(vanilla.libraries);
  const jars = mergeLibraries(libraries.classpath, forgeLibraries);
  await downloadAll([
    { url: vanilla.downloads.client.url, file: files.client, checksum: `sha1:${vanilla.downloads.client.sha1}`, size: vanilla.downloads.client.size },
    ...jars.map((item) => file(files.libraries, item)),
    ...libraries.natives.map((item) => file(files.libraries, item))
  ], step('Downloading Minecraft'));

  const universal = path.join(files.libraries, mavenPath(`net.minecraftforge:forge:${FORGE}`));
  if (!fs.existsSync(universal)) {
    const profile = forgeProfile(files);
    extract(files.forgeInstaller, path.dirname(universal), (name) => (name === profile.install.filePath ? path.basename(universal) : null));
  }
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
  const [{ binary }] = await getJson(JAVA_INFO);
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
function launchArguments(root, session, memoryMb) {
  const files = layout(root);
  const vanilla = JSON.parse(fs.readFileSync(files.vanillaJson, 'utf8'));
  const { versionInfo } = forgeProfile(files);
  const jars = mergeLibraries(vanillaLibraries(vanilla.libraries).classpath, forgeLibraries).map((item) => path.join(files.libraries, item.path));
  const values = {
    auth_player_name: session.name,
    version_name: versionInfo.id,
    game_directory: files.game,
    assets_root: files.assets,
    assets_index_name: vanilla.assetIndex.id,
    auth_uuid: session.uuid,
    auth_access_token: session.accessToken,
    user_properties: '{}',
    user_type: 'msa'
  };
  return [
    `-Xmx${memoryMb}M`,
    '-XX:+UseG1GC',
    '-XX:MaxGCPauseMillis=50',
    '-Dfml.ignorePatchDiscrepancies=true',
    '-Dfml.ignoreInvalidMinecraftCertificates=true',
    `-Djava.library.path=${files.natives}`,
    '-cp',
    [path.join(files.libraries, mavenPath(`net.minecraftforge:forge:${FORGE}`)), ...jars, files.client].join(path.delimiter),
    versionInfo.mainClass,
    ...versionInfo.minecraftArguments.split(' ').map((part) => part.replace(/\$\{(\w+)\}/g, (whole, key) => values[key] ?? whole))
  ];
}

module.exports = { MINECRAFT, FORGE, layout, mavenPath, allowedOnWindows, mergeLibraries, forgeProfile, install, launchArguments };
