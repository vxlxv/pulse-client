'use strict';
// Minecraft 1.21.11 with Fabric.
const path = require('node:path');
const { allowedOnWindows, mavenPath } = require('./libraries');
const { FABRIC_API } = require('./mods');
const versionInfo = require('./fabric-profile.json');

/** Arguments without those that need a feature such as the demo mode. */
function plain(list) {
  return list.flatMap((item) => {
    if (typeof item === 'string') return [item];
    return item.rules.some((rule) => rule.features) || !allowedOnWindows(item.rules) ? [] : item.value;
  });
}

module.exports = {
  id: '1.21.11',
  loader: 'fabric',
  loaderName: 'Fabric',
  profile: 'pulse-client-1.21.11',
  profileName: 'Pulse Client 1.21.11',
  manifest: {
    url: 'https://piston-meta.mojang.com/v1/packages/bda29aadf2d68522df61f4d69bd74fe17c32b354/1.21.11.json',
    sha1: 'bda29aadf2d68522df61f4d69bd74fe17c32b354'
  },
  java: 21,
  folders: { java: 'java-21', natives: 'natives-1.21.11', game: 'game-1.21.11' },
  bundled: 'pulse-client-1.21.11.jar',
  asset: /^pulse-client-mc1\.21\.11-(\d+(?:\.\d+)*)\.jar$/,
  libraries: versionInfo.libraries.map((library) => {
    const file = mavenPath(library.name);
    return { name: library.name, path: file, url: library.url + file, sha1: library.sha1, size: library.size };
  }),

  /** The client and most other mods need Fabric API. */
  downloads: (files) => [{
    url: 'https://cdn.modrinth.com/data/P7dR8mSH/versions/aBAd8A8F/fabric-api-0.141.7%2B1.21.11.jar',
    file: path.join(files.mods, FABRIC_API),
    checksum: 'sha1:e5805026aba354802b6117cc69ec483650909a73',
    size: 2426111
  }],

  finish() {},
  versionInfo: () => versionInfo,
  ownLibraries: [],

  start(files, vanilla) {
    return {
      id: versionInfo.id,
      mainClass: versionInfo.mainClass,
      jars: [],
      // The class path is added for every version in the same way.
      jvm: [...plain(vanilla.arguments.jvm).filter((argument) => argument !== '-cp' && argument !== '${classpath}'), ...versionInfo.arguments.jvm],
      game: [...plain(vanilla.arguments.game), ...versionInfo.arguments.game]
    };
  }
};
