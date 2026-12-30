'use strict';
// Minecraft 1.8.9 with Forge.
const fs = require('node:fs');
const path = require('node:path');
const { mavenPath } = require('./libraries');
const { extract, readZip } = require('./zip');
const libraries = require('./forge-libraries.json');

const FORGE = '1.8.9-11.15.1.2318-1.8.9';
const UNIVERSAL = mavenPath(`net.minecraftforge:forge:${FORGE}`);

const installer = (files) => path.join(files.root, 'versions', 'forge-installer.jar');
const universal = (files) => path.join(files.libraries, UNIVERSAL);

function installProfile(files) {
  const entry = readZip(installer(files)).find((candidate) => candidate.name === 'install_profile.json');
  return JSON.parse(entry.read().toString('utf8'));
}

const logSettings = (files) => path.join(files.root, 'versions', '1.8.9-log4j2.xml');

/** The filter is Mojang's: it closes the Log4Shell hole of this old version, which any chat message could use. */
const LOG_SETTINGS = `<?xml version="1.0" encoding="UTF-8"?>
<Configuration status="WARN">
  <Appenders>
    <Console name="SysOut" target="SYSTEM_OUT">
      <PatternLayout pattern="[%d{HH:mm:ss}] [%t/%level] (%logger{1}): %msg%n" />
    </Console>
    <RollingRandomAccessFile name="File" fileName="logs/latest.log" filePattern="logs/%d{yyyy-MM-dd}-%i.log.gz">
      <PatternLayout pattern="[%d{HH:mm:ss}] [%t/%level] (%logger{1}): %msg%n" />
      <Policies>
        <TimeBasedTriggeringPolicy />
        <OnStartupTriggeringPolicy />
      </Policies>
    </RollingRandomAccessFile>
  </Appenders>
  <Loggers>
    <Root level="info">
      <filters>
        <MarkerFilter marker="NETWORK_PACKETS" onMatch="DENY" onMismatch="NEUTRAL" />
        <RegexFilter regex="(?s).*\\$\\{[^}]*\\}.*" onMatch="DENY" onMismatch="NEUTRAL" />
      </filters>
      <AppenderRef ref="SysOut" />
      <AppenderRef ref="File" />
    </Root>
  </Loggers>
</Configuration>
`;

module.exports = {
  id: '1.8.9',
  loader: 'forge',
  loaderName: 'Forge',
  profile: 'pulse-client',
  profileName: 'Pulse Client',
  manifest: {
    url: 'https://piston-meta.mojang.com/v1/packages/d546f1707a3f2b7d034eece5ea2e311eda875787/1.8.9.json',
    sha1: 'd546f1707a3f2b7d034eece5ea2e311eda875787'
  },
  java: 8,
  // Without a version in their names, as in the first releases of the launcher.
  folders: { java: 'java', natives: 'natives', game: 'game' },
  bundled: 'pulse-client.jar',
  asset: /^pulse-client-(\d+(?:\.\d+)*)\.jar$/,
  libraries,

  downloads: (files) => [{
    url: `https://maven.minecraftforge.net/net/minecraftforge/forge/${FORGE}/forge-${FORGE}-installer.jar`,
    file: installer(files),
    checksum: 'sha256:f9fdf4945ca02d73ec6cc46300942f4e199e4add068877d517157b3677563656'
  }],

  /** Forge itself is packed into its installer. */
  finish(files) {
    fs.writeFileSync(logSettings(files), LOG_SETTINGS);
    const target = universal(files);
    if (fs.existsSync(target)) return;
    const profile = installProfile(files);
    extract(installer(files), path.dirname(target), (name) => (name === profile.install.filePath ? path.basename(target) : null));
  },

  /** The description of this version for the official launcher. */
  versionInfo: (files) => installProfile(files).versionInfo,

  /** Files the official launcher cannot download itself, by their path in the libraries folder. */
  ownLibraries: [UNIVERSAL],

  start(files) {
    const { id, mainClass, minecraftArguments } = installProfile(files).versionInfo;
    return {
      id,
      mainClass,
      jars: [universal(files)],
      jvm: [`-Dlog4j.configurationFile=${logSettings(files)}`, '-Dfml.ignorePatchDiscrepancies=true', '-Dfml.ignoreInvalidMinecraftCertificates=true', '-Djava.library.path=${natives_directory}'],
      game: minecraftArguments.split(' ')
    };
  }
};
