'use strict';
// Collects what the launcher shares with the client: fonts, icon and the release JARs.
const fs = require('node:fs');
const path = require('node:path');

const launcher = path.join(__dirname, '..');
const project = path.join(launcher, '..');
const assets = path.join(launcher, 'assets');
const version = /^version=(.+)$/m.exec(fs.readFileSync(path.join(project, 'gradle.properties'), 'utf8'))[1].trim();
const jars = {
  'pulse-client.jar': path.join(project, 'build', 'libs', `pulse-client-${version}.jar`),
  'pulse-client-1.21.11.jar': path.join(project, 'fabric', 'build', 'libs', `pulse-client-mc1.21.11-${version}.jar`)
};
const latest = /^minecraft=(.+)$/m.exec(fs.readFileSync(path.join(project, 'latest', 'gradle.properties'), 'utf8'))[1].trim();
jars[`pulse-client-${latest}.jar`] = path.join(project, 'latest', 'build', 'libs', `pulse-client-mc${latest}-${version}.jar`);
for (const jar of Object.values(jars)) if (!fs.existsSync(jar)) throw new Error(`Build all clients first (gradlew build here, in fabric and in latest): ${jar} is missing`);

// Launcher and client are released together under one version, which the automatic update compares.
const manifest = path.join(launcher, 'package.json');
fs.writeFileSync(manifest, fs.readFileSync(manifest, 'utf8').replace(/"version": "[^"]+"/, `"version": "${version}"`));

fs.mkdirSync(assets, { recursive: true });
for (const name of fs.readdirSync(assets)) if (name.endsWith('.jar')) fs.rmSync(path.join(assets, name));
for (const name of fs.readdirSync(path.join(launcher, 'src', 'versions'))) if (!jars[`pulse-client-${name.replace(/\.json$/, '')}.jar`]) throw new Error(`${name} has no client`);
for (const [name, jar] of Object.entries(jars)) fs.copyFileSync(jar, path.join(assets, name));
fs.writeFileSync(path.join(assets, 'client.json'), JSON.stringify({ version }));
const fonts = path.join(project, 'src', 'main', 'resources', 'assets', 'pulse', 'fonts');
for (const name of ['Inter-Regular.ttf', 'Inter-Medium.ttf', 'Inter-SemiBold.ttf', 'lucide.ttf']) fs.copyFileSync(path.join(fonts, name), path.join(assets, name));
fs.copyFileSync(path.join(launcher, 'icon.ico'), path.join(assets, 'icon.ico'));
fs.cpSync(path.join(fonts, '..', 'licenses'), path.join(assets, 'licenses'), { recursive: true });

// The interface uses icons by name through CSS classes.
const codes = JSON.parse(fs.readFileSync(path.join(fonts, 'lucide.json'), 'utf8'));
const used = new Set();
for (const name of ['index.html', 'app.js']) {
  for (const match of fs.readFileSync(path.join(launcher, 'ui', name), 'utf8').matchAll(/i-([a-z0-9-]+)/g)) used.add(match[1]);
}
const rules = [...used].map((name) => {
  if (!codes[name]) throw new Error(`Unknown icon ${name}`);
  const code = typeof codes[name] === 'number' ? codes[name].toString(16) : String(codes[name]);
  return `.i-${name}::before { content: "\\${code}"; }`;
});
fs.writeFileSync(path.join(assets, 'icons.css'), `${rules.join('\n')}\n`);
