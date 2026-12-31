export const API = "https://api.modrinth.com/v2";
export const CDN = "https://cdn.modrinth.com/";

export function isSafeModrinthUrl(url) {
  return typeof url === "string" && url.startsWith(CDN);
}

export function parseAddress(search, versions) {
  const params = new URLSearchParams(search);
  const allowedTypes = ["mod", "resourcepack", "shader"];
  const allowedSorts = ["relevance", "downloads", "follows", "newest", "updated"];
  const ids = versions.map((version) => version.id);
  const type = params.get("type");
  const version = params.get("version");
  const sort = params.get("sort");
  return {
    type: allowedTypes.includes(type) ? type : "mod",
    version: ids.includes(version) ? version : (versions.find((item) => item.newest) || versions[0]).id,
    query: params.get("q") || "",
    sort: allowedSorts.includes(sort) ? sort : "relevance",
    category: params.get("category") || ""
  };
}

export function buildSearchUrl(state, offset) {
  const facets = [];
  facets.push([`project_type:${state.type}`]);
  facets.push([`versions:${state.version}`]);
  if (state.type === "mod") {
    const loader = state.loader;
    if (loader) {
      facets.push([`categories:${loader}`]);
    }
  }
  if (state.category) {
    facets.push([`categories:${state.category}`]);
  }
  const params = new URLSearchParams({
    facets: JSON.stringify(facets),
    index: state.sort,
    offset: String(offset),
    limit: "20"
  });
  if (state.query) {
    params.set("query", state.query);
  }
  return `${API}/search?${params.toString()}`;
}

export function buildVersionUrl(projectId, versionId, loader) {
  const params = new URLSearchParams({
    game_versions: JSON.stringify([versionId])
  });
  if (loader) {
    params.set("loaders", JSON.stringify([loader]));
  }
  return `${API}/project/${encodeURIComponent(projectId)}/version?${params.toString()}`;
}

export function pickPrimaryFile(versions) {
  if (!Array.isArray(versions)) {
    return null;
  }
  for (const version of versions) {
    if (!Array.isArray(version.files)) {
      continue;
    }
    const file = version.files.find((candidate) => candidate.primary) || version.files[0];
    if (file && isSafeModrinthUrl(file.url)) {
      return file;
    }
  }
  return null;
}

/** Projects that the newest version of a mod cannot run without. */
export function requiredProjects(versions) {
  const dependencies = Array.isArray(versions) && Array.isArray(versions[0]?.dependencies) ? versions[0].dependencies : [];
  const ids = dependencies.filter((item) => item.dependency_type === "required" && item.project_id).map((item) => item.project_id);
  return [...new Set(ids)];
}

export function versionLabel(version) {
  const loader = version.loader.charAt(0).toUpperCase() + version.loader.slice(1);
  return `${version.id}${version.newest ? " (newest)" : ""} · ${loader}`;
}
