package dev.pulse.client.modules.hosting;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.UUID;

/** Puts the host on the server's own lists before it starts, so it can always join and give commands. */
final class ServerLists {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private ServerLists() { }

    static void addOwner(Path folder, UUID id, String name) throws IOException {
        JsonObject guest = new JsonObject();
        guest.addProperty("uuid", id.toString());
        guest.addProperty("name", name);
        put(folder.resolve("whitelist.json"), guest);
        JsonObject operator = new JsonObject();
        operator.addProperty("uuid", id.toString());
        operator.addProperty("name", name);
        operator.addProperty("level", 4);
        operator.addProperty("bypassesPlayerLimit", true);
        put(folder.resolve("ops.json"), operator);
    }

    private static void put(Path file, JsonObject entry) throws IOException {
        JsonArray list = new JsonArray();
        if (Files.exists(file)) {
            try {
                JsonArray old = GSON.fromJson(new String(Files.readAllBytes(file), StandardCharsets.UTF_8), JsonArray.class);
                if (old != null) {
                    for (JsonElement element : old) {
                        JsonElement id = element.isJsonObject() ? element.getAsJsonObject().get("uuid") : null;
                        if (id == null || !id.equals(entry.get("uuid"))) list.add(element);
                    }
                }
            } catch (JsonParseException e) {
                throw new IOException(file.getFileName() + " in the server folder is damaged", e);
            }
        }
        list.add(entry);
        Files.write(file, Collections.singletonList(GSON.toJson(list)), StandardCharsets.UTF_8);
    }
}
