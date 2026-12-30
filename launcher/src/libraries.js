'use strict';

/** "group:name:version[:classifier]" to its path in a Maven repository. */
function mavenPath(name) {
  const [group, artifact, version, classifier] = name.split(':');
  return `${group.replaceAll('.', '/')}/${artifact}/${version}/${artifact}-${version}${classifier ? `-${classifier}` : ''}.jar`;
}

function allowedOnWindows(rules) {
  if (!rules) return true;
  let allowed = false;
  for (const rule of rules) if (!rule.os || rule.os.name === 'windows') allowed = rule.action === 'allow';
  return allowed;
}

/** Splits the vanilla library list into classpath entries and archives with DLLs. */
function vanillaLibraries(libraries) {
  const result = { classpath: [], natives: [] };
  for (const library of libraries) {
    if (!allowedOnWindows(library.rules)) continue;
    const { artifact, classifiers } = library.downloads;
    if (artifact) result.classpath.push({ name: library.name, ...artifact });
    const key = library.natives?.windows?.replace('${arch}', '64');
    if (key && classifiers?.[key]) result.natives.push(classifiers[key]);
  }
  return result;
}

/** Libraries by "group:artifact"; the mod loader's versions replace those of the game. */
function mergeLibraries(vanilla, loader) {
  const key = (name) => name.split(':').slice(0, 2).join(':');
  const replaced = new Set(loader.map((library) => key(library.name)));
  return [...loader, ...vanilla.filter((library) => !replaced.has(key(library.name)))];
}

module.exports = { mavenPath, allowedOnWindows, vanillaLibraries, mergeLibraries };
