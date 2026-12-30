package dev.pulse.client.modules.gameplay;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.pulse.client.PulseClient;
import dev.pulse.client.config.JsonFiles;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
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

    /** IDs of the packs by profile name, lowest priority first. */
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
        for (Pack pack : Minecraft.getInstance().getResourcePackRepository().getSelectedPacks()) if (!pack.isFixedPosition() && !pack.isRequired()) names.add(pack.getId());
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
        Minecraft mc = Minecraft.getInstance();
        PackRepository repository = mc.getResourcePackRepository();
        repository.reload();
        List<String> chosen = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (Pack pack : repository.getSelectedPacks()) if (pack.isFixedPosition() || pack.isRequired()) chosen.add(pack.getId());
        for (String wanted : profiles().get(name)) {
            if (repository.isAvailable(wanted)) chosen.add(wanted);
            else missing.add(wanted.replaceFirst("^file/", ""));
        }
        repository.setSelected(chosen);
        // Saves the selection and loads the packs if it changed.
        mc.options.updateResourcePacks(repository);
        if (missing.isEmpty()) PulseClient.notifications().success("Packs applied", name);
        else PulseClient.notifications().error("Missing: " + String.join(", ", missing), "The other packs of " + name + " were applied");
    }
}
