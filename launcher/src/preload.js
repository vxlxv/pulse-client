'use strict';
const { contextBridge, ipcRenderer } = require('electron');

const calls = ['state', 'login', 'cancelLogin', 'signOut', 'play', 'playOfficial', 'setSettings', 'installed', 'setMod', 'remove', 'addFiles',
  'categories', 'search', 'install', 'open', 'setIcon', 'minimize', 'close', 'copy'];
const events = ['progress', 'login', 'game', 'notice', 'accent'];

const api = {};
for (const name of calls) api[name] = (...args) => ipcRenderer.invoke(name, ...args);
api.on = (name, listener) => { if (events.includes(name)) ipcRenderer.on(name, (event, data) => listener(data)); };
contextBridge.exposeInMainWorld('pulse', api);
