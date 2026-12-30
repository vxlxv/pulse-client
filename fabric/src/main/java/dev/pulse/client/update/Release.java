package dev.pulse.client.update;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** The client JAR of a GitHub release. */
final class Release {
    private static final Pattern NAME = Pattern.compile("pulse-client-mc1\\.21\\.11-(\\d+(?:\\.\\d+)*)\\.jar");
    private static final Pattern DIGEST = Pattern.compile("sha256:([0-9a-f]{64})");

    final String version;
    final String url;
    final String sha256;

    private Release(String version, String url, String sha256) {
        this.version = version;
        this.url = url;
        this.sha256 = sha256;
    }

    /** Null if the release has no client JAR with a published checksum. */
    static Release parse(JsonObject json) {
        if (!json.has("assets")) return null;
        for (JsonElement element : json.getAsJsonArray("assets")) {
            JsonObject asset = element.getAsJsonObject();
            if (!asset.has("digest") || asset.get("digest").isJsonNull()) continue;
            Matcher name = NAME.matcher(asset.get("name").getAsString());
            Matcher digest = DIGEST.matcher(asset.get("digest").getAsString());
            String url = asset.get("browser_download_url").getAsString();
            if (name.matches() && digest.matches() && url.startsWith("https://github.com/")) return new Release(name.group(1), url, digest.group(1));
        }
        return null;
    }

    boolean isNewerThan(String installed) {
        if (!installed.matches("\\d+(\\.\\d+)*")) return false;
        String[] mine = version.split("\\.");
        String[] other = installed.split("\\.");
        for (int i = 0; i < Math.max(mine.length, other.length); i++) {
            int difference = (i < mine.length ? Integer.parseInt(mine[i]) : 0) - (i < other.length ? Integer.parseInt(other[i]) : 0);
            if (difference != 0) return difference > 0;
        }
        return false;
    }
}
