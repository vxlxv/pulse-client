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
    chip.textContent = `${version.id} · ${version.loader}`;
    container.append(chip);
  }
}

async function init() {
  try {
    const versions = await loadVersions();
    showVersions(versions);
  } catch (error) {
    const container = document.getElementById("versions");
    const message = document.createElement("span");
    message.className = "version-chip";
    message.textContent = "Versions unavailable";
    container.replaceChildren(message);
  }
}

init();
