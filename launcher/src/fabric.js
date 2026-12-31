'use strict';
// Minecraft versions with Fabric. Each is only a description, so new ones can be added without a new launcher.
const path = require('node:path');
const { allowedOnWindows, mavenPath } = require('./libraries');
const { FABRIC_API } = require('./library');

const SOURCES = {
  manifest: ['https://piston-meta.mojang.com/'],
  fabricApi: ['https://cdn.modrinth.com/data/P7dR8mSH/'],
  library: ['https://maven.fabricmc.net/', 'https://libraries.minecraft.net/']
};
const SHA1 = /^[0-9a-f]{40}$/;

/** Arguments without those that need a feature such as the demo mode. */
function plain(list) {
  return list.flatMap((item) => {
    if (typeof item === 'string') return [item];
    return item.rules.some((rule) => rule.features) || !allowedOnWindows(item.rules) ? [] : item.value;
  });
}

const isTexts = (list) => Array.isArray(list) && list.every((item) => typeof item === 'string');
const isFile = (file, sources) => typeof file?.url === 'string' && sources.some((source) => file.url.startsWith(source)) && SHA1.test(file.sha1);

/** Whether a description is complete and only names the official sources. */
function isDescription(value) {
  const { id, java, manifest, fabricApi, profile } = value || {};
  return /^\d+(\.\d+){1,2}$/.test(id) && Number.isInteger(java) && java >= 21 && java < 100
    && isFile(manifest, SOURCES.manifest) && isFile(fabricApi, SOURCES.fabricApi)
    && /^fabric-loader-[\w.+-]+$/.test(profile?.id) && profile.inheritsFrom === id && /^net\.fabricmc\.[\w.]+$/.test(profile.mainClass)
    && isTexts(profile.arguments?.jvm) && isTexts(profile.arguments?.game)
    && Array.isArray(profile.libraries) && profile.libraries.every((library) => /^[\w.-]+:[\w.-]+:[\w.+-]+$/.test(library.name) && isFile(library, SOURCES.library));
}

function fabricVersion(description) {
  const { id, java, manifest, fabricApi, profile, client = null } = description;
  return {
    id,
    loader: 'fabric',
    loaderName: 'Fabric',
    profile: `pulse-client-${id}`,
    profileName: `Pulse Client ${id}`,
    manifest,
    java,
    folders: { java: `java-${java}`, natives: `natives-${id}`, game: `game-${id}` },
    bundled: client ? null : `pulse-client-${id}.jar`,
    client,
    asset: new RegExp(`^pulse-client-mc${id.replaceAll('.', '\\.')}-(\\d+(?:\\.\\d+)*)\\.jar$`),
    libraries: profile.libraries.map((library) => {
      const file = mavenPath(library.name);
      return { name: library.name, path: file, url: library.url + file, sha1: library.sha1, size: library.size };
    }),

    /** The client and most other mods need Fabric API. */
    downloads: (files) => [{ url: fabricApi.url, file: path.join(files.mods, FABRIC_API), checksum: `sha1:${fabricApi.sha1}`, size: fabricApi.size }],

    finish() {},
    versionInfo: () => profile,
    ownLibraries: [],

    start(files, vanilla) {
      return {
        id: profile.id,
        mainClass: profile.mainClass,
        jars: [],
        // The class path is added for every version in the same way.
        jvm: [...plain(vanilla.arguments.jvm).filter((argument) => argument !== '-cp' && argument !== '${classpath}'), ...profile.arguments.jvm],
        game: [...plain(vanilla.arguments.game), ...profile.arguments.game]
      };
    }
  };
}

module.exports = { fabricVersion, isDescription };
