import {
  API,
  buildSearchUrl,
  buildVersionUrl,
  isSafeModrinthUrl,
  parseAddress,
  pickPrimaryFile,
  requiredProjects,
  versionLabel
} from "./logic.js";

let versions = [];
let categories = null;
let state = null;
let offset = 0;
let requestId = 0;
let searchTimer = null;

const cardsElement = document.getElementById("cards");
const stateElement = document.getElementById("state");
const loadMoreElement = document.getElementById("load-more");
const queryElement = document.getElementById("query");
const versionElement = document.getElementById("version");
const sortElement = document.getElementById("sort");
const categoryElement = document.getElementById("category");

async function readJson(url) {
  const response = await fetch(url);
  if (response.status === 429) {
    throw new Error("RATE_LIMIT");
  }
  if (!response.ok) {
    throw new Error("REQUEST_FAILED");
  }
  return response.json();
}

async function loadVersions() {
  return readJson("versions.json");
}

function populateVersions() {
  versionElement.replaceChildren();
  for (const version of versions) {
    const option = document.createElement("option");
    option.value = version.id;
    option.textContent = versionLabel(version);
    versionElement.append(option);
  }
}

function currentVersion() {
  return versions.find((version) => version.id === state.version) || versions[0];
}

function setMessage(message) {
  stateElement.hidden = false;
  stateElement.className = "state";
  stateElement.textContent = message;
  loadMoreElement.hidden = true;
}

function setError(message) {
  stateElement.hidden = false;
  stateElement.className = "state error";
  stateElement.textContent = message;
  loadMoreElement.hidden = true;
}

function clearState() {
  stateElement.hidden = true;
  stateElement.textContent = "";
  stateElement.className = "state";
}

function updateAddress() {
  const params = new URLSearchParams();
  params.set("type", state.type);
  params.set("version", state.version);
  params.set("sort", state.sort);
  if (state.query) {
    params.set("q", state.query);
  }
  if (state.category) {
    params.set("category", state.category);
  }
  const address = `${window.location.pathname}?${params.toString()}`;
  window.history.replaceState({}, "", address);
}

function setTab(type, resetCategory) {
  for (const tab of document.querySelectorAll(".tab")) {
    tab.setAttribute("aria-selected", tab.dataset.type === type ? "true" : "false");
  }
  cardsElement.setAttribute("aria-labelledby", `tab-${type}`);
  state.type = type;
  if (resetCategory !== false) {
    state.category = "";
    categoryElement.value = "";
  }
  updateAddress();
  loadCategories();
  resetAndSearch();
}

function showCategories(names) {
  const all = document.createElement("option");
  all.value = "";
  all.textContent = "All categories";
  categoryElement.replaceChildren(all);
  for (const name of names) {
    const option = document.createElement("option");
    option.value = name;
    option.textContent = name.charAt(0).toUpperCase() + name.slice(1).replaceAll("-", " ");
    categoryElement.append(option);
  }
  categoryElement.value = names.includes(state.category) ? state.category : "";
}

/** The list for all types is loaded once; the library works without it. */
async function loadCategories() {
  showCategories([]);
  try {
    categories ??= await readJson(`${API}/tag/category`);
    const names = categories
      .filter((category) => category.project_type === state.type && category.header === "categories")
      .map((category) => category.name);
    showCategories([...new Set(names)].sort((a, b) => a.localeCompare(b)));
  } catch (error) {
    showCategories([]);
  }
}

function projectPageUrl(project) {
  const slug = typeof project.slug === "string" ? project.slug : project.project_id;
  return `https://modrinth.com/${state.type}/${encodeURIComponent(slug)}`;
}

function formatDownloads(downloads) {
  if (!Number.isFinite(downloads)) {
    return "Downloads unavailable";
  }
  return `${downloads.toLocaleString()} downloads`;
}

function startDownload(file) {
  const link = document.createElement("a");
  link.href = file.url;
  link.download = file.filename || "";
  link.rel = "noopener noreferrer";
  document.body.append(link);
  link.click();
  link.remove();
}

/** Asks for the project's files only now, because Modrinth limits the number of requests. */
async function downloadProject(projectId, button, dependencies) {
  button.disabled = true;
  button.textContent = "Checking";
  let label = "Download";
  try {
    const version = currentVersion();
    const projectVersions = await readJson(buildVersionUrl(projectId, version.id, state.type === "mod" ? version.loader : null));
    const file = pickPrimaryFile(projectVersions);
    if (!file) {
      throw new Error("NO_FILE");
    }
    startDownload(file);
    label = "Download again";
    if (dependencies && state.type === "mod") {
      await showDependencies(dependencies, requiredProjects(projectVersions));
    }
  } catch (error) {
    if (error.message === "RATE_LIMIT") {
      label = "Too many requests, wait a minute";
    } else if (error.message === "NO_FILE") {
      label = `Nothing for ${state.version}`;
    } else {
      label = "Failed, try again";
    }
  } finally {
    button.disabled = false;
    button.textContent = label;
  }
}

async function showDependencies(container, ids) {
  container.replaceChildren();
  if (ids.length === 0) {
    return;
  }
  const projects = await readJson(`${API}/projects?${new URLSearchParams({ ids: JSON.stringify(ids) })}`);
  const heading = document.createElement("span");
  heading.textContent = "Also needed:";
  container.append(heading);
  for (const project of projects) {
    const button = document.createElement("button");
    button.type = "button";
    button.textContent = "Download";
    button.addEventListener("click", () => downloadProject(project.id, button, null));
    const item = document.createElement("span");
    item.className = "dependency";
    item.append(document.createTextNode(project.title), button);
    container.append(item);
  }
}

function makeCard(project) {
  const card = document.createElement("article");
  card.className = "card";

  if (isSafeModrinthUrl(project.icon_url)) {
    const icon = document.createElement("img");
    icon.className = "card-icon";
    icon.src = project.icon_url;
    icon.width = 64;
    icon.height = 64;
    icon.loading = "lazy";
    icon.alt = "";
    card.append(icon);
  } else {
    const icon = document.createElement("span");
    icon.className = "card-icon";
    icon.setAttribute("aria-hidden", "true");
    card.append(icon);
  }

  const about = document.createElement("div");
  const title = document.createElement("h2");
  title.textContent = typeof project.title === "string" ? project.title : "Untitled project";
  about.append(title);
  const meta = document.createElement("div");
  meta.className = "card-meta";
  meta.textContent = `${typeof project.author === "string" ? project.author : "Unknown author"} · ${formatDownloads(project.downloads)}`;
  about.append(meta);
  const summary = document.createElement("p");
  summary.className = "card-summary";
  summary.textContent = typeof project.description === "string" ? project.description : "";
  about.append(summary);
  card.append(about);

  const actions = document.createElement("div");
  actions.className = "card-actions";
  const link = document.createElement("a");
  link.href = projectPageUrl(project);
  link.rel = "noopener noreferrer";
  link.textContent = "View on Modrinth";
  actions.append(link);
  const download = document.createElement("button");
  download.type = "button";
  download.textContent = "Download";
  const dependencies = document.createElement("div");
  dependencies.className = "dependencies";
  dependencies.setAttribute("role", "status");
  download.addEventListener("click", () => downloadProject(project.project_id, download, dependencies));
  actions.append(download);
  card.append(actions);

  card.append(dependencies);
  return card;
}

async function search() {
  const currentRequest = ++requestId;
  setMessage("Loading projects");
  try {
    const result = await readJson(buildSearchUrl(state, offset));
    if (currentRequest !== requestId) {
      return;
    }
    if (offset === 0) {
      cardsElement.replaceChildren();
    }
    const hits = Array.isArray(result.hits) ? result.hits : [];
    if (offset === 0 && hits.length === 0) {
      setMessage("No projects match these filters.");
      return;
    }
    clearState();
    for (const hit of hits) {
      cardsElement.append(makeCard(hit));
    }
    loadMoreElement.hidden = offset + hits.length >= result.total_hits;
  } catch (error) {
    if (currentRequest !== requestId) {
      return;
    }
    if (error.message === "RATE_LIMIT") {
      setError("Modrinth is rate limiting requests. Wait a moment and try again.");
    } else {
      setError("Projects could not be loaded. Check your connection and try again.");
    }
  }
}

function resetAndSearch() {
  offset = 0;
  cardsElement.replaceChildren();
  updateAddress();
  search();
}

function scheduleSearch() {
  window.clearTimeout(searchTimer);
  searchTimer = window.setTimeout(() => {
    state.query = queryElement.value.trim();
    resetAndSearch();
  }, 350);
}

async function init() {
  try {
    versions = await loadVersions();
  } catch (error) {
    setError("The Minecraft versions could not be loaded.");
    return;
  }
  populateVersions();
  state = parseAddress(window.location.search, versions);
  const selectedVersion = versions.find((version) => version.id === state.version) || versions[0];
  state.loader = selectedVersion.loader;
  queryElement.value = state.query;
  versionElement.value = state.version;
  sortElement.value = state.sort;

  for (const tab of document.querySelectorAll(".tab")) {
    tab.addEventListener("click", () => setTab(tab.dataset.type));
  }
  queryElement.addEventListener("input", scheduleSearch);
  versionElement.addEventListener("change", () => {
    state.version = versionElement.value;
    const selected = currentVersion();
    state.loader = selected.loader;
    resetAndSearch();
  });
  sortElement.addEventListener("change", () => {
    state.sort = sortElement.value;
    resetAndSearch();
  });
  categoryElement.addEventListener("change", () => {
    state.category = categoryElement.value;
    resetAndSearch();
  });
  loadMoreElement.addEventListener("click", () => {
    offset += 20;
    search();
  });
  setTab(state.type, false);
}

init();
