import { versionLabel } from "./logic.js";

async function loadVersions() {
  const response = await fetch("versions.json");
  if (!response.ok) {
    throw new Error("Could not load versions");
  }
  return response.json();
}

function showVersions(versions) {
  const container = document.getElementById("versions");
  container.replaceChildren();
  for (const version of versions) {
    const chip = document.createElement("span");
    chip.className = "version-chip";
    chip.textContent = versionLabel(version);
    container.append(chip);
  }
}

async function init() {
  try {
    const versions = await loadVersions();
    showVersions(versions);
    const newest = versions.find((version) => version.newest);
    if (newest) {
      document.getElementById("hero-versions").textContent = `Minecraft ${newest.id} (newest), ${versions.filter((version) => version !== newest).map((version) => version.id).join(" and ")}`;
    }
  } catch (error) {
    const container = document.getElementById("versions");
    const message = document.createElement("span");
    message.className = "version-chip";
    message.textContent = "Versions unavailable";
    container.replaceChildren(message);
  }
}

init();
