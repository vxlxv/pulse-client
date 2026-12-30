'use strict';
const $ = (id) => document.getElementById(id);
let state;
let toastTimer;
let searchNumber = 0;

function toast(text, isError = false) {
  $('toast').textContent = text;
  $('toast').className = isError ? 'error' : '';
  $('toast').hidden = false;
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => { $('toast').hidden = true; }, 6000);
}

/** Calls the main process; shows the error and returns undefined when it fails. */
async function call(name, ...args) {
  const { value, error } = await window.pulse[name](...args);
  if (error) toast(error, true);
  return error ? undefined : value ?? null;
}

function element(tag, className, text) {
  const node = document.createElement(tag);
  if (className) node.className = className;
  if (text) node.textContent = text;
  return node;
}

function button(icon, label, onClick, title) {
  const node = element('button');
  node.append(element('i', icon), label);
  if (title) node.title = title;
  node.addEventListener('click', onClick);
  return node;
}

/** Name of the chosen version's mod loader and installation. */
const chosen = () => state.versions.find((version) => version.id === state.settings.version);

function showVersions() {
  $('version').replaceChildren(...state.versions.map(({ id }) => {
    const choice = element('button', '', id);
    const active = id === state.settings.version;
    choice.setAttribute('role', 'radio');
    choice.setAttribute('aria-checked', active);
    choice.disabled = state.running;
    choice.addEventListener('click', async () => {
      if (active) return;
      await call('setSettings', { version: id });
      await refresh();
      $('version').querySelector('[aria-checked=true]').focus();
    });
    return choice;
  }));
  $('query').placeholder = `Search ${chosen().id} ${chosen().loaderName} mods on Modrinth`;
  $('mods-version').textContent = chosen().id;
  $('optifine').hidden = chosen().loaderName !== 'Forge';
}

async function refresh() {
  state = await call('state');
  const { account, canLogin, running } = state;
  showVersions();
  $('account').hidden = !account;
  $('account-name').textContent = account?.name || '';
  $('main-label').textContent = running ? 'Pulse Client is running' : canLogin && !account ? 'Sign in with Microsoft' : 'Play';
  $('main').disabled = running;
  // Without a login of its own the main button already uses the Minecraft Launcher.
  $('official').hidden = !canLogin || running || Boolean(account);
  $('hint').textContent = canLogin || running ? ''
    : `Play installs everything and opens the official Minecraft Launcher, where you sign in with your Minecraft account. Choose the "${chosen().profileName}" installation there.`;
  $('versions').textContent = `Launcher ${state.launcherVersion}${state.clientVersion ? `  ·  Client ${state.clientVersion}` : ''}`;
  $('versions').disabled = !state.hasProject;
  $('memory').max = Math.max(1024, state.totalMemory - 1024);
  $('memory').value = state.settings.memory;
  $('keep-open').checked = state.settings.keepOpen;
  showMemory();
}

function showMemory() { $('memory-value').textContent = `${(Number($('memory').value) / 1024).toFixed(2).replace(/\.?0+$/, '')} GB`; }

function show(page) {
  for (const main of document.querySelectorAll('main')) main.hidden = main.id !== page;
  for (const tab of document.querySelectorAll('nav button')) tab.classList.toggle('active', tab.dataset.page === page);
  if (page === 'mods') showMods();
}

async function run(action) {
  $('actions').inert = true;
  const result = await call(action);
  $('actions').inert = false;
  await refresh();
  return result;
}

async function mainAction() {
  if (!state.canLogin) return official();
  if (state.account) return run('play');
  await call('login');
  return refresh();
}

async function official() {
  if (await run('playOfficial') !== undefined) toast(`Ready. Choose "${chosen().profileName}" in the Minecraft Launcher and press Play`);
}

function modRow(icon, name, detail, ...controls) {
  const row = element('div', 'mod');
  const about = element('div', 'about');
  about.append(element('b', '', name), element('small', '', detail));
  row.append(icon, about, ...controls);
  return row;
}

function modIcon(url) {
  const fallback = element('span', 'icon');
  fallback.append(element('i', 'i-box'));
  if (!url.startsWith('https://cdn.modrinth.com/')) return fallback;
  const image = element('img', 'icon');
  image.alt = '';
  image.src = url;
  image.addEventListener('error', () => image.replaceWith(fallback));
  return image;
}

async function showMods() {
  const query = $('query').value.trim();
  const number = ++searchNumber;
  const installed = await call('mods');
  const found = query ? await call('searchMods', query) : null;
  // A newer search has been started in the meantime.
  if (number !== searchNumber) return;
  const list = $('mod-list');
  list.replaceChildren();
  if (query) {
    for (const mod of found || []) {
      const install = button('i-download', 'Install', async () => {
        install.disabled = true;
        const files = await call('installMod', mod.id);
        install.disabled = Boolean(files);
        if (files) toast(`Installed ${files.join(', ')}`);
      });
      list.append(modRow(modIcon(mod.icon), mod.name, `${mod.author}  ·  ${mod.downloads.toLocaleString('en')} downloads  ·  ${mod.summary}`, install));
    }
    if (found?.length === 0) list.append(element('p', 'empty', `No mod for Minecraft ${chosen().id} with ${chosen().loaderName} found`));
    return;
  }
  for (const mod of installed || []) {
    const toggle = element('input', 'switch');
    toggle.type = 'checkbox';
    toggle.checked = mod.enabled;
    toggle.setAttribute('aria-label', `${mod.name} enabled`);
    toggle.addEventListener('change', async () => {
      await call('setMod', mod.file, toggle.checked);
      showMods();
    });
    const remove = button('i-trash-2', '', async () => {
      if (await call('removeMod', mod.file) !== undefined) toast(`${mod.name} is in the recycle bin`);
      showMods();
    }, 'Remove');
    list.append(modRow(modIcon(''), mod.name, [mod.version, mod.file].filter(Boolean).join('  ·  '), remove, toggle));
  }
  if (!installed?.length) list.append(element('p', 'empty', 'No other mods yet. Search above, or add a file.'));
}

for (const tab of document.querySelectorAll('[data-page]')) tab.addEventListener('click', () => show(tab.dataset.page));
$('main').addEventListener('click', mainAction);
$('official').addEventListener('click', official);
$('account').addEventListener('click', async () => {
  await call('signOut');
  refresh();
});
$('code-cancel').addEventListener('click', () => call('cancelLogin'));
$('minimize').addEventListener('click', () => call('minimize'));
$('close').addEventListener('click', () => call('close'));
$('versions').addEventListener('click', () => call('open', 'project'));
$('optifine').addEventListener('click', () => {
  call('open', 'optifine');
  toast('Download it in the browser, then use "Add file"');
});
for (const id of ['folder', 'folder2']) $(id).addEventListener('click', () => call('open', 'folder'));
$('log').addEventListener('click', () => call('open', 'log'));
$('add').addEventListener('click', async () => {
  if (await call('addMods')) showMods();
});
let typing;
$('query').addEventListener('input', () => {
  clearTimeout(typing);
  typing = setTimeout(showMods, 350);
});
$('memory').addEventListener('input', showMemory);
$('memory').addEventListener('change', () => call('setSettings', { memory: Number($('memory').value) }));
$('keep-open').addEventListener('change', () => call('setSettings', { keepOpen: $('keep-open').checked }));

window.pulse.on('progress', ({ text, fraction }) => {
  $('progress').hidden = !text;
  $('progress-text').textContent = fraction === null ? text : `${text}  ${Math.floor(fraction * 100)}%`;
  $('progress-bar').className = fraction === null ? 'waiting' : '';
  $('progress-bar').style.width = fraction === null ? '' : `${fraction * 100}%`;
});
window.pulse.on('login', ({ code }) => {
  $('code').hidden = !code;
  $('actions').hidden = Boolean(code);
  $('code-text').textContent = code || '';
});
window.pulse.on('game', ({ problem }) => {
  if (problem) toast(problem, true);
  refresh();
});
refresh();
