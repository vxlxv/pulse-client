import test from "node:test";
import assert from "node:assert/strict";

import {
  buildSearchUrl,
  buildVersionUrl,
  isSafeModrinthUrl,
  parseAddress,
  pickPrimaryFile,
  requiredProjects,
  versionLabel
} from "../logic.js";

const versions = [
  { id: "26.4.1", loader: "fabric", newest: true },
  { id: "1.21.11", loader: "fabric" },
  { id: "1.8.9", loader: "forge" }
];

test("parseAddress applies defaults and accepted values", () => {
  assert.deepEqual(parseAddress("?type=shader&version=1.8.9&q=waves&sort=updated", versions), {
    type: "shader",
    version: "1.8.9",
    query: "waves",
    sort: "updated",
    category: ""
  });
  assert.equal(parseAddress("?type=bad&version=bad&sort=bad", versions).type, "mod");
  assert.equal(parseAddress("?type=bad&version=bad&sort=bad", versions).version, "26.4.1");
});

test("buildSearchUrl adds project, version and mod loader facets", () => {
  const url = new URL(buildSearchUrl({
    type: "mod",
    version: "1.8.9",
    loader: "forge",
    query: "hud",
    sort: "downloads",
    category: "utility"
  }, 20));
  assert.equal(url.origin + url.pathname, "https://api.modrinth.com/v2/search");
  assert.equal(url.searchParams.get("offset"), "20");
  assert.equal(url.searchParams.get("query"), "hud");
  assert.deepEqual(JSON.parse(url.searchParams.get("facets")), [
    ["project_type:mod"],
    ["versions:1.8.9"],
    ["categories:forge"],
    ["categories:utility"]
  ]);
});

test("texture packs do not add a loader facet", () => {
  const url = new URL(buildSearchUrl({
    type: "resourcepack",
    version: "1.21.11",
    loader: "fabric",
    query: "",
    sort: "relevance",
    category: ""
  }, 0));
  const facets = JSON.parse(url.searchParams.get("facets"));
  assert.equal(facets.some((facet) => facet[0].startsWith("categories:fabric")), false);
});

test("buildVersionUrl includes game version and optional loader", () => {
  const url = new URL(buildVersionUrl("abc-123", "1.8.9", "forge"));
  assert.deepEqual(JSON.parse(url.searchParams.get("game_versions")), ["1.8.9"]);
  assert.deepEqual(JSON.parse(url.searchParams.get("loaders")), ["forge"]);
});

test("only Modrinth CDN URLs are accepted", () => {
  assert.equal(isSafeModrinthUrl("https://cdn.modrinth.com/data/file.jar"), true);
  assert.equal(isSafeModrinthUrl("https://example.com/file.jar"), false);
  assert.equal(isSafeModrinthUrl("cdn.modrinth.com/file.jar"), false);
});

test("pickPrimaryFile chooses the primary and rejects unsafe URLs", () => {
  const primary = {
    primary: true,
    url: "https://cdn.modrinth.com/data/primary.jar",
    filename: "primary.jar"
  };
  assert.equal(pickPrimaryFile([{ files: [{ primary: false, url: "https://cdn.modrinth.com/a.jar" }, primary] }]), primary);
  assert.equal(pickPrimaryFile([{ files: [{ url: "https://example.com/a.jar" }] }]), null);
});

test("required projects are listed once", () => {
  const dependency = (id, type) => ({ project_id: id, dependency_type: type });
  assert.deepEqual(requiredProjects([{ dependencies: [dependency("a", "required"), dependency("b", "optional"), dependency("a", "required"), dependency(null, "required")] }]), ["a"]);
  assert.deepEqual(requiredProjects([]), []);
});

test("the newest version is marked", () => {
  assert.equal(versionLabel(versions[0]), "26.4.1 (newest) · Fabric");
  assert.equal(versionLabel(versions[2]), "1.8.9 · Forge");
});
