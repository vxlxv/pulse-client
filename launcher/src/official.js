'use strict';
const fs = require('node:fs');
const path = require('node:path');
const { FORGE, forgeProfile, layout, mavenPath } = require('./game');

const PROFILE = 'pulse-client';

/**
 * Adds a "Pulse Client" installation to the official Minecraft Launcher, which then handles login and start.
 * Other installations stay as they are; the old profile file is kept as a backup.
 */
function addInstallation(root, minecraftFolder, memoryMb) {
  const files = layout(root);
  const { versionInfo } = forgeProfile(files);
  const versionFolder = path.join(minecraftFolder, 'versions', versionInfo.id);
  fs.mkdirSync(versionFolder, { recursive: true });
  fs.writeFileSync(path.join(versionFolder, `${versionInfo.id}.json`), JSON.stringify(versionInfo, null, 2));
  const forge = mavenPath(`net.minecraftforge:forge:${FORGE}`);
  const library = path.join(minecraftFolder, 'libraries', forge);
  fs.mkdirSync(path.dirname(library), { recursive: true });
  fs.copyFileSync(path.join(files.libraries, forge), library);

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
      [PROFILE]: {
        created: data.profiles?.[PROFILE]?.created || now,
        gameDir: files.game,
        icon: 'Diamond_Block',
        javaDir: files.javaExe,
        javaArgs: `-Xmx${memoryMb}M -XX:+UseG1GC`,
        lastUsed: now,
        lastVersionId: versionInfo.id,
        name: 'Pulse Client',
        type: 'custom'
      }
    };
    fs.writeFileSync(`${file}.tmp`, JSON.stringify(data, null, 2));
    fs.renameSync(`${file}.tmp`, file);
  }
}

module.exports = { addInstallation, PROFILE };
