'use strict';
const $ = (id) => document.getElementById(id);
let state;
let toastTimer;
let searchNumber = 0;
let iconColors = '';
/** What the library shows, and the categories of each kind once they are known. */
const shelf = { kind: 'mod', view: 'browse', categories: {} };
const NAMES = { mod: 'mods', resourcepack: 'texture packs', shader: 'shaders' };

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
  $('version').replaceChildren(...state.versions.map(({ id, newest }) => {
    const choice = element('button', '', newest ? `${id} (newest)` : id);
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
  $('library-version').textContent = `for ${chosen().id}`;
  $('optifine').hidden = chosen().loaderName !== 'Forge';
}

/** A colour made darker; 1 leaves it as it is. */
const darker = (color, share) => `#${[1, 3, 5].map((at) => Math.round(parseInt(color.slice(at, at + 2), 16) * share).toString(16).padStart(2, '0')).join('')}`;

/** Dark enough for white text on it. */
function buttonColor(color) {
  const [red, green, blue] = [1, 3, 5].map((at) => parseInt(color.slice(at, at + 2), 16));
  return darker(color, Math.min(0.88, 165 / Math.max(1, 0.299 * red + 0.587 * green + 0.114 * blue)));
}

function paint([first, second]) {
  const isDefault = state.accents.Pulse[0] === first && state.accents.Pulse[1] === second;
  const values = {
    '--purple': first,
    '--cyan': second,
    '--button': `linear-gradient(90deg, ${buttonColor(first)}, ${buttonColor(second)})`,
    '--glow-first': `${darker(first, 0.6)}73`,
    '--glow-second': `${darker(second, 0.4)}80`
  };
  // The style sheet holds the original look.
  for (const [name, value] of Object.entries(values)) document.documentElement.style.setProperty(name, isDefault ? '' : value);
}

/** The logo as pictures for the window and the shortcuts; none for the original look. */
function iconPictures(colors) {
  if (colors.join() === state.accents.Pulse.join()) return [];
  const beat = [...document.querySelector('.logo polyline').points];
  return [16, 24, 32, 48, 64, 128, 256].map((size) => {
    const canvas = document.createElement('canvas');
    canvas.width = size;
    canvas.height = size;
    const pen = canvas.getContext('2d');
    pen.scale(size / 100, size / 100);
    const fill = pen.createLinearGradient(0, 0, 100, 0);
    fill.addColorStop(0, colors[0]);
    fill.addColorStop(1, colors[1]);
    pen.fillStyle = fill;
    pen.beginPath();
    pen.roundRect(0, 0, 100, 100, 28);
    pen.fill();
    pen.strokeStyle = '#fff';
    pen.lineWidth = 8.5;
    pen.lineCap = 'round';
    pen.lineJoin = 'round';
    pen.beginPath();
    for (const { x, y } of beat) pen.lineTo(x, y);
    pen.stroke();
    return canvas.toDataURL('image/png').split(',')[1];
  });
}

function showIcon(colors) {
  if (iconColors === colors.join()) return;
  iconColors = colors.join();
  // The launcher works just as well with its old icon.
  window.pulse.setIcon(iconPictures(colors));
}

function showAccents() {
  const { accent, accentColors } = state.settings;
  const pairs = { ...state.accents, Custom: accentColors };
  paint(pairs[accent]);
  showIcon(pairs[accent]);
  $('custom').hidden = accent !== 'Custom';
  [$('first').value, $('second').value] = accentColors;
  $('accents').replaceChildren(...Object.entries(pairs).map(([name, colors]) => {
    const choice = element('button');
    const sample = element('i');
    sample.style.background = `linear-gradient(90deg, ${colors.join(', ')})`;
    choice.append(sample, name);
    choice.setAttribute('role', 'radio');
    choice.setAttribute('aria-checked', name === accent);
    choice.addEventListener('click', async () => {
      await call('setSettings', { accent: name });
      await refresh();
      $('accents').querySelector('[aria-checked=true]').focus();
    });
    return choice;
  }));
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
  showAccents();
}

function showMemory() { $('memory-value').textContent = `${(Number($('memory').value) / 1024).toFixed(2).replace(/\.?0+$/, '')} GB`; }

function show(page) {
  for (const main of document.querySelectorAll('main')) main.hidden = main.id !== page;
  for (const tab of document.querySelectorAll('nav button')) tab.classList.toggle('active', tab.dataset.page === page);
  if (page === 'library') showLibrary();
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

function row(icon, name, detail, ...controls) {
  const node = element('div', 'item');
  const about = element('div', 'about');
  about.append(element('b', '', name), element('small', '', detail));
  node.append(icon, about, ...controls);
  return node;
}

function picture(url) {
  const fallback = element('span', 'icon');
  fallback.append(element('i', 'i-box'));
  if (!url.startsWith('https://cdn.modrinth.com/')) return fallback;
  const image = element('img', 'icon');
  image.alt = '';
  image.loading = 'lazy';
  image.src = url;
  image.addEventListener('error', () => image.replaceWith(fallback));
  return image;
}

const readable = (text) => text.charAt(0).toUpperCase() + text.slice(1).replaceAll('-', ' ');

/** Fills the category list once per kind. The library works without it. */
async function showCategories() {
  const { kind } = shelf;
  const select = $('category');
  if (select.dataset.kind === kind) return;
  select.dataset.kind = kind;
  select.replaceChildren(new Option('All categories', ''));
  shelf.categories[kind] ??= await call('categories', kind);
  if (!shelf.categories[kind]) delete select.dataset.kind;
  else if (shelf.kind === kind) select.replaceChildren(new Option('All categories', ''), ...shelf.categories[kind].map((name) => new Option(readable(name), name)));
}

function showLibrary() {
  for (const choice of $('kinds').children) choice.setAttribute('aria-checked', choice.dataset.kind === shelf.kind);
  for (const choice of $('views').children) choice.setAttribute('aria-checked', choice.dataset.view === shelf.view);
  $('query').placeholder = `Search ${NAMES[shelf.kind]} for ${chosen().id}`;
  $('filters').hidden = shelf.view !== 'browse';
  if (shelf.view === 'installed') return showInstalled();
  showCategories();
  return browse(0);
}

function installButton(item) {
  if (item.installed) {
    const done = button('i-check', 'Installed', () => {});
    done.disabled = true;
    return done;
  }
  const install = button('i-download', 'Install', async () => {
    const { kind } = shelf;
    install.disabled = true;
    install.lastChild.textContent = 'Installing';
    const files = await call('install', kind, item.id);
    if (files) install.replaceWith(installButton({ ...item, installed: true }));
    else {
      install.disabled = false;
      install.lastChild.textContent = 'Install';
      return;
    }
    const more = files.length > 1 ? ` together with ${files.length - 1} it needs` : '';
    toast(kind === 'mod' ? `${item.name} is installed${more}` : `${item.name} is installed${more}. Choose it in the game's options`);
  });
  install.className = 'primary';
  return install;
}

/** Shows a page of results; `offset` 0 starts a new list. */
async function browse(offset) {
  const number = ++searchNumber;
  const list = $('items');
  const { kind } = shelf;
  if (offset === 0) list.replaceChildren(element('p', 'empty', 'Loading'));
  const found = await call('search', { kind, query: $('query').value.trim(), sort: $('sort').value, category: $('category').value, offset });
  // Something else has been chosen in the meantime.
  if (number !== searchNumber) return;
  if (offset === 0) {
    list.replaceChildren();
    list.scrollTop = 0;
  }
  list.querySelector('.more')?.remove();
  if (!found) {
    list.append(button('i-refresh-cw', 'Try again', () => browse(offset)));
    list.lastChild.className = 'more';
    return;
  }
  for (const item of found.items) list.append(row(picture(item.icon), item.name, `${item.author}  ·  ${item.downloads.toLocaleString('en')} downloads  ·  ${item.summary}`, installButton(item)));
  if (found.total === 0) list.append(element('p', 'empty', `No ${NAMES[kind]} for Minecraft ${chosen().id} found`));
  const next = offset + found.items.length;
  if (found.items.length && next < found.total) {
    const more = button('i-chevron-down', 'Show more', () => {
      more.disabled = true;
      browse(next);
    });
    more.className = 'more';
    list.append(more);
  }
}

async function showInstalled() {
  const number = ++searchNumber;
  const { kind } = shelf;
  const installed = await call('installed', kind);
  if (number !== searchNumber) return;
  const list = $('items');
  list.replaceChildren();
  for (const item of installed || []) {
    const remove = button('i-trash-2', '', async () => {
      if (await call('remove', kind, item.file) !== undefined) toast(`${item.name} is in the recycle bin`);
      showLibrary();
    }, 'Remove');
    const controls = [remove];
    if (kind === 'mod') {
      const toggle = element('input', 'switch');
      toggle.type = 'checkbox';
      toggle.checked = item.enabled;
      toggle.setAttribute('aria-label', `${item.name} enabled`);
      toggle.addEventListener('change', async () => {
        await call('setMod', item.file, toggle.checked);
        showLibrary();
      });
      controls.push(toggle);
    }
    list.append(row(picture(''), item.name, [item.version, item.file].filter(Boolean).join('  ·  '), ...controls));
  }
  if (!installed?.length) list.append(element('p', 'empty', `No ${NAMES[kind]} yet. Find some under Browse, or add a file`));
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
  toast('Download it in the browser, then use "Add file" under Mods');
});
for (const id of ['folder', 'folder2']) $(id).addEventListener('click', () => call('open', 'folder'));
$('log').addEventListener('click', () => call('open', 'log'));
$('add').addEventListener('click', async () => {
  if (!await call('addFiles', shelf.kind)) return;
  shelf.view = 'installed';
  showLibrary();
});
for (const choice of $('kinds').children) {
  choice.addEventListener('click', () => {
    shelf.kind = choice.dataset.kind;
    $('category').value = '';
    showLibrary();
  });
}
for (const choice of $('views').children) {
  choice.addEventListener('click', () => {
    shelf.view = choice.dataset.view;
    showLibrary();
  });
}
for (const id of ['category', 'sort']) $(id).addEventListener('change', () => browse(0));
let typing;
$('query').addEventListener('input', () => {
  clearTimeout(typing);
  typing = setTimeout(() => browse(0), 350);
});
$('memory').addEventListener('input', showMemory);
$('memory').addEventListener('change', () => call('setSettings', { memory: Number($('memory').value) }));
$('keep-open').addEventListener('change', () => call('setSettings', { keepOpen: $('keep-open').checked }));

for (const id of ['first', 'second']) {
  $(id).addEventListener('input', () => paint([$('first').value, $('second').value]));
  $(id).addEventListener('change', async () => {
    await call('setSettings', { accentColors: [$('first').value, $('second').value] });
    await refresh();
  });
}

window.pulse.on('accent', refresh);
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
window.pulse.on('notice', (text) => toast(text));
window.pulse.on('game', ({ problem }) => {
  if (problem) toast(problem, true);
  refresh();
});
refresh();
