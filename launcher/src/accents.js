'use strict';
const fs = require('node:fs');
const path = require('node:path');

/** The same colour pairs as AccentSettings in the client; the first is the default. */
const ACCENTS = {
  Pulse: ['#8b5cff', '#22d3ee'],
  Ocean: ['#3b82f6', '#2dd4bf'],
  Emerald: ['#10b981', '#a3e635'],
  Sunset: ['#f43f5e', '#fb923c'],
  Gold: ['#f59e0b', '#fde047'],
  Crimson: ['#dc2626', '#f87171'],
  Rose: ['#ec4899', '#c084fc'],
  Silver: ['#8e9aaf', '#d5dbe7']
};
const CUSTOM = 'Custom';

const isColor = (text) => typeof text === 'string' && /^#[0-9a-f]{6}$/i.test(text);

/** The accent part of the settings; anything unknown becomes the default. */
function cleanAccent({ accent, accentColors }) {
  return {
    accent: accent === CUSTOM || Object.hasOwn(ACCENTS, String(accent)) ? accent : 'Pulse',
    accentColors: Array.isArray(accentColors) && accentColors.length === 2 && accentColors.every(isColor) ? accentColors : ACCENTS.Pulse
  };
}

const sameAccent = (a, b) => a.accent === b.accent && (a.accent !== CUSTOM || a.accentColors.join().toLowerCase() === b.accentColors.join().toLowerCase());

function readClient(file) {
  try {
    const json = JSON.parse(fs.readFileSync(file, 'utf8'));
    return json && typeof json === 'object' && !Array.isArray(json) ? json : null;
  } catch {
    return null;
  }
}

/** The accent stored in a client's settings, or null if there is none this launcher knows. */
function clientAccent(file) {
  const stored = readClient(file)?.client?.interface;
  if (!stored || stored.accent !== CUSTOM && !Object.hasOwn(ACCENTS, String(stored.accent))) return null;
  // The client writes #AARRGGBB.
  const colors = [stored.accentFirst, stored.accentSecond].map((color) => String(color).replace(/^#[0-9a-f]{2}(?=[0-9a-f]{6}$)/i, '#').toLowerCase());
  return cleanAccent({ accent: stored.accent, accentColors: colors });
}

/** Stores the accent in a client's settings and leaves everything else as it is. */
function setClientAccent(file, { accent, accentColors }) {
  const json = fs.existsSync(file) ? readClient(file) : {};
  // The client repairs a damaged file itself.
  if (!json) return;
  const isObject = (value) => value && typeof value === 'object' && !Array.isArray(value);
  if (!isObject(json.client)) json.client = {};
  if (!isObject(json.client.interface)) json.client.interface = {};
  json.client.interface.accent = accent;
  if (accent === CUSTOM) [json.client.interface.accentFirst, json.client.interface.accentSecond] = accentColors.map((color) => `#FF${color.slice(1).toUpperCase()}`);
  fs.mkdirSync(path.dirname(file), { recursive: true });
  fs.writeFileSync(`${file}.new`, JSON.stringify(json, null, 2));
  fs.renameSync(`${file}.new`, file);
}

/**
 * Makes the launcher and all clients share one accent and returns it. A client that differs from the accent shared
 * last was changed by the player, so its choice wins; the newest one if there are several.
 */
function syncAccent(shared, files, { adopt = true } = {}) {
  const known = files.map((file) => ({ file, accent: clientAccent(file) }));
  let current = shared;
  if (adopt) {
    const changed = known.filter(({ accent }) => accent && !sameAccent(accent, shared));
    changed.sort((a, b) => fs.statSync(b.file).mtimeMs - fs.statSync(a.file).mtimeMs);
    if (changed.length) current = changed[0].accent.accent === CUSTOM ? changed[0].accent : { ...changed[0].accent, accentColors: shared.accentColors };
  }
  for (const { file, accent } of known) if (!accent || !sameAccent(accent, current)) setClientAccent(file, current);
  return current;
}

module.exports = { ACCENTS, cleanAccent, clientAccent, sameAccent, syncAccent };
