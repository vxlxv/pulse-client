package dev.pulse.client.modules.gameplay;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.pulse.client.PulseClient;
import dev.pulse.client.config.JsonFiles;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import net.minecraft.client.multiplayer.ServerData;
import org.apache.logging.log4j.LogManager;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** A short list of servers, managed on the Servers page. The vanilla server list is separate and stays untouched. */
public final class ServerFavorites extends Module {
    private final List<ServerData> servers = new ArrayList<>();
    private Path file;

    public ServerFavorites() {
        super("server_favorites", "Server Favorites", "Join your favourite servers from the Pulse menu", Category.UTILITY, "server");
    }

    @Override public boolean enabledByDefault() { return true; }

    List<ServerData> servers() {
        if (file == null) {
            file = PulseClient.config().root().resolve("servers.json");
            read(JsonFiles.read(file));
        }
        return servers;
    }

    private void read(JsonObject root) {
        if (root == null || !root.has("servers") || !root.get("servers").isJsonArray()) return;
        for (JsonElement element : root.getAsJsonArray("servers")) {
            try {
                JsonObject json = element.getAsJsonObject();
                servers.add(new ServerData(json.get("name").getAsString(), json.get("address").getAsString(), ServerData.Type.OTHER));
            } catch (RuntimeException e) {
                LogManager.getLogger("Pulse/Servers").warn("Skipped a malformed server entry: {}", e.toString());
            }
        }
    }

    void save() {
        JsonArray list = new JsonArray();
        for (ServerData server : servers) {
            JsonObject json = new JsonObject();
            json.addProperty("name", server.name);
            json.addProperty("address", server.ip);
            list.add(json);
        }
        JsonObject root = new JsonObject();
        root.addProperty("version", 1);
        root.add("servers", list);
        JsonFiles.writeLater(file, root);
    }
}
