'use strict';
const { app, BrowserWindow, clipboard, dialog, ipcMain, safeStorage, shell } = require('electron');
const { spawn } = require('node:child_process');
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');
const { Accounts } = require('./accounts');
const { Auth } = require('./auth');
const { install, launchArguments, layout } = require('./game');
const { Mods } = require('./mods');
const { addInstallation } = require('./official');
const { downloadSetup, installedVersion, updateClient } = require('./updates');

const config = require('../config.json');
const PAGES = {
  minecraft: 'https://www.minecraft.net/download',
  optifine: 'https://optifine.net/adloadx?f=OptiFine_1.8.9_HD_U_M5.jar',
  project: config.repository ? `https://github.com/${config.repository}` : ''
};
const STORE_PACKAGE = 'Microsoft.4297127D64EC6_8wekyb3d8bbwe';
const STORE_LAUNCHER = `shell:AppsFolder\\${STORE_PACKAGE}!Minecraft`;

app.setPath('userData', path.join(app.getPath('appData'), 'PulseClient', 'launcher'));
if (!app.requestSingleInstanceLock()) app.exit();

const root = path.join(app.getPath('appData'), 'PulseClient');
const files = layout(root);
const settingsFile = path.join(root, 'settings.json');
const assets = path.join(__dirname, '..', 'assets').replace('app.asar', 'app.asar.unpacked');
const totalMemory = Math.floor(os.totalmem() / 1024 / 1024);
const mods = new Mods(files.mods);
const auth = new Auth(config.microsoftClientId);

let window;
let accounts;
let settings = { memory: Math.max(1024, Math.min(4096, Math.floor(totalMemory / 4))), keepOpen: false };
let login = null;
let busy = false;
let game = null;
let setup = null;
let checking = Promise.resolve();

const send = (name, data) => { if (window && !window.isDestroyed()) window.webContents.send(name, data); };
const report = (text, fraction) => send('progress', { text, fraction });

function loadSettings() {
  fs.mkdirSync(root, { recursive: true });
  try {
    settings = cleanSettings(JSON.parse(fs.readFileSync(settingsFile, 'utf8')));
  } catch {
    // First start, or a damaged file: use the defaults.
  }
}

function cleanSettings(values) {
  const memory = Number(values.memory);
  return {
    memory: Number.isFinite(memory) ? Math.round(Math.min(Math.max(memory, 1024), Math.max(1024, totalMemory - 1024))) : settings.memory,
    keepOpen: values.keepOpen === true
  };
}

function state() {
  return {
    account: accounts.current,
    canLogin: config.microsoftClientId !== '',
    clientVersion: installedVersion(files.mods),
    launcherVersion: app.getVersion(),
    settings,
    totalMemory,
    running: game !== null,
    hasProject: PAGES.project !== ''
  };
}

const update = () => {
  const bundled = { file: path.join(assets, 'pulse-client.jar'), version: require('../assets/client.json').version };
  return updateClient({ modsFolder: files.mods, bundled, repository: config.repository, report });
};

async function prepare() {
  await install(root, report);
  await update();
}

/** Looks for a new launcher and client. Without a connection everything stays as it is. */
async function checkForUpdates() {
  if (!app.isPackaged) return;
  try {
    setup = await downloadSetup({ folder: path.join(root, 'update'), version: app.getVersion(), repository: config.repository, report });
  } catch {
    // Tried again at the next start.
  }
  report('', null);
  if (setup) installSetup();
  else if (installedVersion(files.mods)) checking = exclusively(update).then(() => send('game', { running: false, problem: '' })).catch(() => {});
}

/** Installs silently and starts the new launcher. Waits while the game runs or something is being installed. */
function installSetup() {
  if (!setup || busy || game) return;
  const file = setup;
  setup = null;
  const installer = spawn(file, ['/S', '--updated', '--force-run'], { detached: true, stdio: 'ignore' });
  installer.on('error', () => {});
  installer.on('spawn', () => {
    installer.unref();
    app.quit();
  });
}

/** Runs one long action at a time and always ends the progress display. */
async function exclusively(action) {
  if (busy || game) throw new Error('Something is already running');
  busy = true;
  try {
    return await action();
  } finally {
    busy = false;
    report('', null);
    installSetup();
  }
}

/** Pressing Play during the check for updates waits for it. */
async function afterCheck(action) {
  await checking;
  return exclusively(action);
}

function start(session) {
  const log = path.join(root, 'game.log');
  const output = fs.openSync(log, 'w');
  game = spawn(files.javaExe, launchArguments(root, session, settings.memory), { cwd: files.game, detached: true, stdio: ['ignore', output, output] });
  fs.closeSync(output);
  send('game', { running: true });
  if (!settings.keepOpen) window.hide();
  const ended = (problem) => {
    if (!game) return;
    game = null;
    window.show();
    send('game', { running: false, problem });
    installSetup();
  };
  game.on('error', () => ended('Java could not be started'));
  game.on('exit', (code) => ended(code ? 'The game closed with an error. The log shows more' : ''));
}

const handlers = {
  state,

  async login() {
    if (login) return;
    const attempt = { cancelled: false };
    login = attempt;
    try {
      const code = await auth.begin();
      send('login', { code: code.userCode });
      clipboard.writeText(code.userCode);
      await shell.openExternal(code.url);
      const account = await code.finish(() => attempt.cancelled);
      if (account) accounts.set(account);
    } finally {
      if (login === attempt) login = null;
      send('login', { code: null });
    }
  },
  cancelLogin() {
    if (login) login.cancelled = true;
    login = null;
    send('login', { code: null });
  },
  signOut() { accounts.signOut(); },

  play: () => afterCheck(async () => {
    report('Checking your account', null);
    await accounts.session();
    await prepare();
    // Renew again: the first download can take longer than the session has left.
    start(await accounts.session());
  }),

  playOfficial: () => afterCheck(async () => {
    const classic = path.join(process.env['ProgramFiles(x86)'] || '', 'Minecraft Launcher', 'MinecraftLauncher.exe');
    const hasClassic = fs.existsSync(classic);
    if (!hasClassic && !fs.existsSync(path.join(process.env.LOCALAPPDATA || '', 'Packages', STORE_PACKAGE))) {
      shell.openExternal('https://www.minecraft.net/download');
      throw new Error('The Minecraft Launcher is not installed. Install it from the page that just opened, then press Play again');
    }
    await prepare();
    addInstallation(root, path.join(app.getPath('appData'), '.minecraft'), settings.memory);
    if (hasClassic) spawn(classic, { detached: true, stdio: 'ignore' }).unref();
    else spawn('explorer.exe', [STORE_LAUNCHER], { detached: true, stdio: 'ignore' }).unref();
  }),

  setSettings(values) {
    settings = cleanSettings({ ...settings, ...values });
    fs.writeFileSync(settingsFile, JSON.stringify(settings, null, 2));
    return settings;
  },

  mods: () => mods.list(),
  setMod: (name, enabled) => mods.setEnabled(String(name), enabled === true),
  removeMod: (name) => shell.trashItem(mods.locate(String(name))),
  async addMods() {
    const { filePaths } = await dialog.showOpenDialog(window, { title: 'Add mods', filters: [{ name: 'Forge mods for 1.8.9', extensions: ['jar'] }], properties: ['openFile', 'multiSelections'] });
    for (const file of filePaths) mods.add(file);
    return filePaths.length;
  },
  searchMods: (query) => mods.search(String(query).slice(0, 100)),
  installMod: (project) => mods.install(String(project)),

  open(target) {
    if (target === 'folder') return shell.openPath(files.game);
    if (target === 'log') return shell.openPath(path.join(root, 'game.log'));
    if (Object.hasOwn(PAGES, target) && PAGES[target]) return shell.openExternal(PAGES[target]);
    return undefined;
  },
  copy: (text) => clipboard.writeText(String(text)),
  minimize: () => window.minimize(),
  close: () => window.close()
};

function createWindow() {
  window = new BrowserWindow({
    width: 1040, height: 660, minWidth: 860, minHeight: 560, frame: false, show: false,
    backgroundColor: '#0b0b10', icon: path.join(assets, 'icon.ico'), title: 'Pulse Client',
    webPreferences: { preload: path.join(__dirname, 'preload.js'), contextIsolation: true, sandbox: true, nodeIntegration: false }
  });
  window.removeMenu();
  window.webContents.setWindowOpenHandler(() => ({ action: 'deny' }));
  window.webContents.on('will-navigate', (event) => event.preventDefault());
  window.once('ready-to-show', () => {
    window.show();
    checkForUpdates();
  });
  window.loadFile(path.join(__dirname, '..', 'ui', 'index.html'));
}

app.on('second-instance', () => {
  if (!window) return;
  window.show();
  window.focus();
});
app.on('window-all-closed', () => app.quit());
app.whenReady().then(() => {
  loadSettings();
  const vault = {
    available: () => safeStorage.isEncryptionAvailable(),
    encrypt: (text) => safeStorage.encryptString(text),
    decrypt: (data) => safeStorage.decryptString(data)
  };
  accounts = new Accounts(path.join(root, 'account.bin'), auth, vault);
  for (const [name, handler] of Object.entries(handlers)) {
    // Errors cross the bridge as plain messages, without Electron's prefix and stack.
    ipcMain.handle(name, async (event, ...args) => {
      try {
        return { value: await handler(...args) };
      } catch (error) {
        return { error: error.message };
      }
    });
  }
  createWindow();
});
