package dev.pulse.client.modules.gameplay;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.pulse.client.PulseClient;
import dev.pulse.client.config.JsonFiles;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.ResourcePackRepository;
import net.minecraft.client.settings.GameSettings;
import org.apache.logging.log4j.LogManager;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


/** Named resource pack selections, managed on the Packs page. */
public final class PackProfiles extends Module {
    private final Map<String, List<String>> profiles = new LinkedHashMap<>();
    private Path file;

    public PackProfiles() {
        super("pack_profiles", "Resource Pack Profiles", "Save resource pack combinations and switch between them", Category.UTILITY, "package");
    }

    @Override public boolean enabledByDefault() { return true; }

    /** Pack file names by profile name, lowest priority first. */
    Map<String, List<String>> profiles() {
        if (file == null) {
            file = PulseClient.config().root().resolve("pack-profiles.json");
            read(JsonFiles.read(file));
        }
        return profiles;
    }

    private void read(JsonObject root) {
        if (root == null || !root.has("profiles") || !root.get("profiles").isJsonObject()) return;
        for (Map.Entry<String, JsonElement> entry : root.getAsJsonObject("profiles").entrySet()) {
            try {
                List<String> packs = new ArrayList<>();
                for (JsonElement pack : entry.getValue().getAsJsonArray()) packs.add(pack.getAsString());
                profiles.put(entry.getKey(), packs);
            } catch (RuntimeException e) {
                LogManager.getLogger("Pulse/Packs").warn("Skipped a malformed pack profile: {}", e.toString());
            }
        }
    }

    private void save() {
        JsonObject stored = new JsonObject();
        for (Map.Entry<String, List<String>> entry : profiles.entrySet()) {
            JsonArray packs = new JsonArray();
            for (String pack : entry.getValue()) packs.add(new com.google.gson.JsonPrimitive(pack));
            stored.add(entry.getKey(), packs);
        }
        JsonObject root = new JsonObject();
        root.addProperty("version", 1);
        root.add("profiles", stored);
        JsonFiles.writeLater(file, root);
    }

    static List<String> current() {
        List<String> names = new ArrayList<>();
        for (ResourcePackRepository.Entry entry : Minecraft.getMinecraft().getResourcePackRepository().getRepositoryEntries()) names.add(entry.getResourcePackName());
        return names;
    }

    public void put(String name) {
        profiles().put(name, current());
        save();
    }

    void remove(String name) {
        profiles().remove(name);
        save();
    }

    /** Selects the packs like the vanilla screen does. Freezes the game for a moment while they load. */
    public void apply(String name) {
        Minecraft mc = Minecraft.getMinecraft();
        ResourcePackRepository repository = mc.getResourcePackRepository();
        repository.updateRepositoryEntriesAll();
        List<ResourcePackRepository.Entry> chosen = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (String wanted : profiles().get(name)) {
            ResourcePackRepository.Entry found = null;
            for (ResourcePackRepository.Entry entry : repository.getRepositoryEntriesAll()) if (entry.getResourcePackName().equals(wanted)) found = entry;
            if (found == null) missing.add(wanted);
            else chosen.add(found);
        }
        GameSettings options = mc.gameSettings;
        options.resourcePacks.clear();
        options.incompatibleResourcePacks.clear();
        for (ResourcePackRepository.Entry entry : chosen) {
            options.resourcePacks.add(entry.getResourcePackName());
            if (entry.func_183027_f() != 1) options.incompatibleResourcePacks.add(entry.getResourcePackName());
        }
        repository.setRepositories(chosen);
        options.saveOptions();
        mc.refreshResources();
        if (missing.isEmpty()) PulseClient.notifications().success("Packs applied", name);
        else PulseClient.notifications().error("Missing: " + String.join(", ", missing), "The other packs of " + name + " were applied");
    }
}
