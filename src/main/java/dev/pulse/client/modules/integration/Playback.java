package dev.pulse.client.modules.integration;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;


/** What Spotify is playing, at the moment the answer arrived. */
final class Playback {
    private static final int GOOD_ART_SIZE = 200;

    final String title;
    final String artist;
    final String album;
    final String artUrl;
    final String device;
    final boolean playing;
    final long durationMs;
    private final long progressMs;
    private final long receivedAt;

    private Playback(String title, String artist, String album, String artUrl, String device, boolean playing, long progressMs, long durationMs, long receivedAt) {
        this.title = title;
        this.artist = artist;
        this.album = album;
        this.artUrl = artUrl;
        this.device = device;
        this.playing = playing;
        this.progressMs = progressMs;
        this.durationMs = durationMs;
        this.receivedAt = receivedAt;
    }

    /** Position now, continued from the last answer while playing. */
    long progressAt(long now) { return Math.min(durationMs, progressMs + (playing ? Math.max(0, now - receivedAt) : 0)); }

    /** The same track at another position or play state, shown until Spotify confirms it. */
    Playback with(boolean nowPlaying, long position, long now) {
        return new Playback(title, artist, album, artUrl, device, nowPlaying, position, durationMs, now);
    }

    static Playback parse(JsonObject root, long now) {
        JsonObject item = object(root, "item");
        JsonObject container = item.has("show") ? object(item, "show") : object(item, "album");
        boolean advert = text(root, "currently_playing_type").equals("ad");
        List<String> artists = new ArrayList<>();
        for (JsonElement artist : array(item, "artists")) artists.add(text(artist.getAsJsonObject(), "name"));
        String title = advert ? "Advertisement" : item.has("name") ? text(item, "name") : "Unknown track";
        return new Playback(title, artists.isEmpty() ? text(container, "name") : String.join(", ", artists), text(container, "name"),
                art(item.has("images") ? array(item, "images") : array(container, "images")), text(object(root, "device"), "name"),
                root.has("is_playing") && root.get("is_playing").getAsBoolean(), number(root, "progress_ms"), number(item, "duration_ms"), now);
    }

    /** The smallest picture that is still sharp, or an empty string. */
    private static String art(JsonArray images) {
        String best = "";
        long bestSize = 0;
        for (JsonElement element : images) {
            JsonObject image = element.getAsJsonObject();
            long size = number(image, "width");
            boolean better = bestSize < GOOD_ART_SIZE ? size > bestSize : size >= GOOD_ART_SIZE && size < bestSize;
            if (best.isEmpty() || better) {
                best = text(image, "url");
                bestSize = size;
            }
        }
        return best;
    }

    private static JsonObject object(JsonObject json, String key) { return json.has(key) && json.get(key).isJsonObject() ? json.getAsJsonObject(key) : new JsonObject(); }
    private static JsonArray array(JsonObject json, String key) { return json.has(key) && json.get(key).isJsonArray() ? json.getAsJsonArray(key) : new JsonArray(); }
    private static String text(JsonObject json, String key) { return json.has(key) && json.get(key).isJsonPrimitive() ? json.get(key).getAsString() : ""; }
    private static long number(JsonObject json, String key) { return json.has(key) && json.get(key).isJsonPrimitive() ? json.get(key).getAsLong() : 0; }
}
