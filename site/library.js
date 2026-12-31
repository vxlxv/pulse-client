import {
  API,
  buildSearchUrl,
  buildVersionUrl,
  isSafeModrinthUrl,
  parseAddress,
  pickPrimaryFile
} from "./logic.js";

let versions = [];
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
    option.textContent = `${version.id} · ${version.loader}`;
    versionElement.append(option);
  }
}

function currentVersion() {
  return versions.find((version) => version.id === state.version) || versions[0];
}

function setLoading(message) {
  stateElement.hidden = false;
  stateElement.className = "state";
  stateElement.textContent = message;
  loadMoreElement.hidden = true;
}

function setEmpty(message) {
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

async function loadCategories() {
  try {
    const categories = await readJson(`${API}/tag/category`);
    const filtered = categories.filter((category) => category.project_type === state.type);
    const names = [...new Set(filtered.map((category) => category.name))].sort((a, b) => a.localeCompare(b));
    categoryElement.replaceChildren();
    const all = document.createElement("option");
    all.value = "";
    all.textContent = "All categories";
    categoryElement.append(all);
    for (const name of names) {
      const option = document.createElement("option");
      option.value = name;
      option.textContent = name;
      categoryElement.append(option);
    }
    if (state.category && names.includes(state.category)) {
      categoryElement.value = state.category;
    }
  } catch (error) {
    categoryElement.replaceChildren();
    const all = document.createElement("option");
    all.value = "";
    all.textContent = "All categories";
    categoryElement.append(all);
  }
}

function projectPageUrl(project) {
  const slug = typeof project.slug === "string" ? project.slug : project.project_id;
  const type = state.type === "resourcepack" ? "resourcepack" : state.type;
  return `https://modrinth.com/${type}/${encodeURIComponent(slug)}`;
}

function formatDownloads(downloads) {
  if (!Number.isFinite(downloads)) {
    return "Downloads unavailable";
  }
  return `${downloads.toLocaleString()} downloads`;
}

function makeDownloadButton(label, fileUrl, filename) {
  const button = document.createElement("button");
  button.type = "button";
  button.textContent = label;
  button.addEventListener("click", () => {
    if (!isSafeModrinthUrl(fileUrl)) {
      setError("Modrinth returned an unexpected download URL.");
      return;
    }
    const link = document.createElement("a");
    link.href = fileUrl;
    link.download = filename || "";
    link.rel = "noopener noreferrer";
    link.hidden = true;
    document.body.append(link);
    link.click();
    link.remove();
  });
  return button;
}

async function loadProjectFile(projectId) {
  const version = currentVersion();
  const loader = state.type === "mod" ? version.loader : null;
  const url = buildVersionUrl(projectId, version.id, loader);
  const projectVersions = await readJson(url);
  return pickPrimaryFile(projectVersions);
}

async function downloadProject(project, button) {
  button.disabled = true;
  button.textContent = "Checking";
  try {
    const file = await loadProjectFile(project.project_id);
    if (!file) {
      throw new Error("NO_FILE");
    }
    const link = makeDownloadButton("Download", file.url, file.filename);
    link.click();
  } catch (error) {
    if (error.message === "RATE_LIMIT") {
      setError("Modrinth is rate limiting requests. Wait a moment and try again.");
    } else if (error.message === "NO_FILE") {
      setError(`There is no compatible file for Minecraft ${state.version}.`);
    } else {
      setError("The project file could not be loaded.");
    }
  } finally {
    button.disabled = false;
    button.textContent = "Download";
  }
}

async function showDependencies(container, projectId) {
  try {
    const version = currentVersion();
    const loader = state.type === "mod" ? version.loader : null;
    const url = buildVersionUrl(projectId, version.id, loader);
    const projectVersions = await readJson(url);
    const newest = projectVersions[0];
    const required = newest && Array.isArray(newest.dependencies)
      ? newest.dependencies.filter((dependency) => dependency.dependency_type === "required" && dependency.project_id)
      : [];
    if (required.length === 0) {
      return;
    }
    const heading = document.createElement("span");
    heading.textContent = "Required dependencies:";
    container.append(heading);
    for (const dependency of required) {
      const item = document.createElement("span");
      item.className = "dependency";
      try {
        const project = await readJson(`${API}/project/${encodeURIComponent(dependency.project_id)}`);
        const name = typeof project.title === "string" ? project.title : dependency.project_id;
        item.append(document.createTextNode(name));
        const button = document.createElement("button");
        button.type = "button";
        button.textContent = "Download";
        button.addEventListener("click", () => downloadProject({ project_id: dependency.project_id }, button));
        item.append(button);
      } catch (error) {
        item.textContent = dependency.project_id;
      }
      container.append(item);
    }
  } catch (error) {
    return;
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
  download.addEventListener("click", () => downloadProject(project, download));
  actions.append(download);
  card.append(actions);

  const dependencies = document.createElement("div");
  dependencies.className = "dependencies";
  card.append(dependencies);
  showDependencies(dependencies, project.project_id);
  return card;
}

async function search() {
  const currentRequest = ++requestId;
  setLoading("Loading projects");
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
      setEmpty("No projects match these filters.");
      return;
    }
    clearState();
    for (const hit of hits) {
      cardsElement.append(makeCard(hit));
    }
    loadMoreElement.hidden = !(hits.length === 20);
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
  loadCategories();
  categoryElement.value = state.category;
  updateAddress();
}

init();
