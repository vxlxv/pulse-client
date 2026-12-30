'use strict';
const fs = require('node:fs');
const path = require('node:path');
const zlib = require('node:zlib');

/** Reads the entries of a zip or jar file. Enough for the archives the launcher uses: no zip64, no encryption. */
function readZip(file) {
  const data = fs.readFileSync(file);
  let end = data.length - 22;
  while (end >= 0 && data.readUInt32LE(end) !== 0x06054b50) end--;
  if (end < 0) throw new Error(`${path.basename(file)} is not a zip file`);
  const count = data.readUInt16LE(end + 10);
  let at = data.readUInt32LE(end + 16);
  const entries = [];
  for (let i = 0; i < count; i++) {
    if (data.readUInt32LE(at) !== 0x02014b50) throw new Error(`${path.basename(file)} is damaged`);
    const method = data.readUInt16LE(at + 10);
    const size = data.readUInt32LE(at + 20);
    const nameLength = data.readUInt16LE(at + 28);
    const local = data.readUInt32LE(at + 42);
    const name = data.toString('utf8', at + 46, at + 46 + nameLength);
    entries.push({
      name,
      read() {
        const start = local + 30 + data.readUInt16LE(local + 26) + data.readUInt16LE(local + 28);
        const raw = data.subarray(start, start + size);
        if (method === 0) return raw;
        if (method === 8) return zlib.inflateRawSync(raw);
        throw new Error(`${name} uses an unknown compression`);
      }
    });
    at += 46 + nameLength + data.readUInt16LE(at + 30) + data.readUInt16LE(at + 32);
  }
  return entries;
}

/** Extracts entries; `rename` returns the relative target path, or null to skip one. */
function extract(file, folder, rename = (name) => name) {
  const root = path.resolve(folder);
  for (const entry of readZip(file)) {
    if (entry.name.endsWith('/')) continue;
    const name = rename(entry.name);
    if (!name) continue;
    const target = path.resolve(root, name);
    // An archive must not write outside its folder.
    if (!target.startsWith(root + path.sep)) throw new Error(`Unsafe path in archive: ${entry.name}`);
    fs.mkdirSync(path.dirname(target), { recursive: true });
    fs.writeFileSync(target, entry.read());
  }
}

module.exports = { readZip, extract };
