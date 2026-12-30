'use strict';
const fs = require('node:fs');
const path = require('node:path');
const { layout } = require('./game');

/**
 * Adds an installation of Pulse Client to the official Minecraft Launcher, which then handles login and start.
 * Other installations stay as they are; the old profile file is kept as a backup.
 */
function addInstallation(root, id, minecraftFolder, memoryMb) {
  const files = layout(root, id);
  const { profile, profileName, ownLibraries } = files.version;
  const versionInfo = files.version.versionInfo(files);
  const versionFolder = path.join(minecraftFolder, 'versions', versionInfo.id);
  fs.mkdirSync(versionFolder, { recursive: true });
  fs.writeFileSync(path.join(versionFolder, `${versionInfo.id}.json`), JSON.stringify(versionInfo, null, 2));
  for (const name of ownLibraries) {
    const library = path.join(minecraftFolder, 'libraries', name);
    fs.mkdirSync(path.dirname(library), { recursive: true });
    fs.copyFileSync(path.join(files.libraries, name), library);
  }

  const names = ['launcher_profiles.json', 'launcher_profiles_microsoft_store.json'].filter((name) => fs.existsSync(path.join(minecraftFolder, name)));
  for (const name of names.length ? names : ['launcher_profiles.json']) {
    const file = path.join(minecraftFolder, name);
    let data = { profiles: {}, settings: {}, version: 3 };
    if (fs.existsSync(file)) {
      try {
        data = JSON.parse(fs.readFileSync(file, 'utf8'));
      } catch {
        throw new Error('The profile list of the Minecraft Launcher is damaged');
      }
      fs.copyFileSync(file, `${file}.pulse-backup`);
    }
    const now = new Date().toISOString();
    data.profiles = {
      ...data.profiles,
      [profile]: {
        created: data.profiles?.[profile]?.created || now,
        gameDir: files.game,
        icon: 'Diamond_Block',
        javaDir: files.javaExe,
        javaArgs: `-Xmx${memoryMb}M -XX:+UseG1GC`,
        lastUsed: now,
        lastVersionId: versionInfo.id,
        name: profileName,
        type: 'custom'
      }
    };
    fs.writeFileSync(`${file}.tmp`, JSON.stringify(data, null, 2));
    fs.renameSync(`${file}.tmp`, file);
  }
}

module.exports = { addInstallation };
