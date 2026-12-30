'use strict';
const crypto = require('node:crypto');
const fs = require('node:fs');
const path = require('node:path');

const PARALLEL = 12;
const ATTEMPTS = 3;
const TIMEOUT = 120_000;

/** "sha1:..." / "sha256:..." / "sha512:..." of a file on disk, or false. */
function matches(file, checksum) {
  if (!fs.existsSync(file)) return false;
  if (!checksum) return fs.statSync(file).size > 0;
  const [algorithm, expected] = checksum.split(':');
  return crypto.createHash(algorithm).update(fs.readFileSync(file)).digest('hex') === expected.toLowerCase();
}

async function getJson(url, options = {}) {
  const response = await fetch(url, { signal: AbortSignal.timeout(30_000), ...options });
  if (!response.ok) throw new Error(`${new URL(url).host} answered with error ${response.status}`);
  return response.json();
}

/** Downloads one file next to its target and moves it into place only when the checksum is right. */
async function download({ url, file, checksum }, onBytes = () => {}) {
  fs.mkdirSync(path.dirname(file), { recursive: true });
  const part = `${file}.part`;
  let problem;
  for (let attempt = 0; attempt < ATTEMPTS; attempt++) {
    let received = 0;
    try {
      const response = await fetch(url, { signal: AbortSignal.timeout(TIMEOUT) });
      if (!response.ok) throw new Error(`error ${response.status}`);
      const out = fs.createWriteStream(part);
      try {
        for await (const chunk of response.body) {
          received += chunk.length;
          onBytes(chunk.length);
          if (!out.write(chunk)) await new Promise((resolve) => out.once('drain', resolve));
        }
      } finally {
        await new Promise((resolve) => out.end(resolve));
      }
      if (!matches(part, checksum)) throw new Error('wrong checksum');
      fs.renameSync(part, file);
      return;
    } catch (error) {
      problem = error;
      onBytes(-received);
      fs.rmSync(part, { force: true });
    }
  }
  throw new Error(`Could not download ${path.basename(file)} from ${new URL(url).host}: ${problem.message}`);
}

/** Downloads what is missing or damaged. `progress` receives (bytesDone, bytesTotal, filesLeft). */
async function downloadAll(files, progress = () => {}) {
  const missing = files.filter((entry) => !matches(entry.file, entry.checksum));
  const total = missing.reduce((sum, entry) => sum + (entry.size || 0), 0);
  let done = 0;
  let left = missing.length;
  let next = 0;
  const worker = async () => {
    while (next < missing.length) {
      const entry = missing[next++];
      await download(entry, (bytes) => {
        done += bytes;
        progress(done, total, left);
      });
      left--;
    }
  };
  progress(0, total, left);
  await Promise.all(Array.from({ length: Math.min(PARALLEL, missing.length) }, worker));
  return missing.length;
}

module.exports = { matches, getJson, download, downloadAll };
