'use strict';
const fs = require('node:fs');
const { AuthError } = require('./auth');

const MARGIN = 10 * 60_000;

/** Keeps the signed-in account, encrypted by Windows. Without encryption it lasts only until the launcher closes. */
class Accounts {
  /** @param vault {available(), encrypt(text) => Buffer, decrypt(Buffer) => text} */
  constructor(file, auth, vault) {
    this.file = file;
    this.auth = auth;
    this.vault = vault;
    this.account = null;
    try {
      if (fs.existsSync(file) && vault.available()) this.account = JSON.parse(vault.decrypt(fs.readFileSync(file)));
    } catch {
      // Damaged, or from another Windows user: sign in again.
    }
  }

  get current() { return this.account && { name: this.account.name, uuid: this.account.uuid }; }

  set(account) {
    this.account = account;
    if (this.vault.available()) fs.writeFileSync(this.file, this.vault.encrypt(JSON.stringify(account)));
  }

  signOut() {
    this.account = null;
    fs.rmSync(this.file, { force: true });
  }

  /** A session that is valid for a while, renewed if necessary. */
  async session() {
    if (!this.account) throw new AuthError('Please sign in first', true);
    if (this.account.expiresAt - Date.now() < MARGIN) {
      try {
        this.set(await this.auth.refresh(this.account.refreshToken));
      } catch (error) {
        if (error.signedOut) this.signOut();
        throw error;
      }
    }
    return this.account;
  }
}

module.exports = { Accounts };
