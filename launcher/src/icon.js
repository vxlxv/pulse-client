'use strict';
const crypto = require('node:crypto');
const fs = require('node:fs');
const path = require('node:path');

const PNG = Buffer.from([0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a]);
const HEADER = 6;
const ENTRY = 16;

/** Joins square PNG pictures into one Windows icon. */
function icoOf(pictures) {
  const directory = Buffer.alloc(HEADER + ENTRY * pictures.length);
  directory.writeUInt16LE(1, 2);
  directory.writeUInt16LE(pictures.length, 4);
  let offset = directory.length;
  pictures.forEach((picture, index) => {
    if (picture.length < 24 || !picture.subarray(0, 8).equals(PNG)) throw new Error('The icon is not a PNG picture');
    const size = picture.readUInt32BE(16);
    if (size < 1 || size > 256 || picture.readUInt32BE(20) !== size) throw new Error('The icon has a wrong size');
    const entry = HEADER + ENTRY * index;
    // 256 is written as 0.
    directory.writeUInt8(size % 256, entry);
    directory.writeUInt8(size % 256, entry + 1);
    directory.writeUInt16LE(1, entry + 4);
    directory.writeUInt16LE(32, entry + 6);
    directory.writeUInt32LE(picture.length, entry + 8);
    directory.writeUInt32LE(offset, entry + 12);
    offset += picture.length;
  });
  return Buffer.concat([directory, ...pictures]);
}

/** Writes the icon and returns its path. Windows remembers icons by path, so every look has its own name. */
function saveIcon(folder, pictures) {
  const content = icoOf(pictures);
  const file = path.join(folder, `icon-${crypto.createHash('sha256').update(content).digest('hex').slice(0, 12)}.ico`);
  if (!fs.existsSync(file)) fs.writeFileSync(file, content);
  return file;
}

/** Removes the icons of earlier colours. */
function removeOldIcons(folder, current) {
  for (const name of fs.readdirSync(folder)) {
    if (/^icon-[0-9a-f]{12}\.ico$/.test(name) && path.join(folder, name) !== current) fs.rmSync(path.join(folder, name), { force: true });
  }
}

module.exports = { icoOf, saveIcon, removeOldIcons };
