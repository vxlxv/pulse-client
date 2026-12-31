'use strict';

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

module.exports = { ACCENTS, cleanAccent };
