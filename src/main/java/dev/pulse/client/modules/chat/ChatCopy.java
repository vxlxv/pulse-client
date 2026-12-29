package dev.pulse.client.modules.chat;

import dev.pulse.client.PulseClient;
import dev.pulse.client.module.Category;
import dev.pulse.client.module.Module;
import dev.pulse.client.service.Tasks;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.IChatComponent;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public final class ChatCopy extends Module {
    private static final DateTimeFormatter FILE_NAME = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH.mm.ss");
    private static final DateTimeFormatter LINE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public ChatCopy() {
        super("chat_copy", "Chat Copy and Export", "Right click a message in the open chat to copy it, or save the whole history as a text file", Category.SOCIAL, "copy");
    }

    void copy(IChatComponent line) {
        GuiScreen.setClipboardString(ChatState.plain(ChatState.source(line)));
        PulseClient.notifications().info("copy", "Message copied", "Paste it anywhere");
    }

    /** @param newestFirst chat history as vanilla stores it */
    void export(List<IChatComponent> newestFirst) {
        List<String> lines = new ArrayList<>();
        for (int i = newestFirst.size() - 1; i >= 0; i--) {
            IChatComponent message = newestFirst.get(i);
            String time = LINE_TIME.format(Instant.ofEpochMilli(ChatState.arrival(message)).atZone(ZoneId.systemDefault()));
            lines.add("[" + time + "] " + ChatState.plain(message));
        }
        Path folder = PulseClient.config().root().resolve("chat-exports");
        Path file = folder.resolve("chat_" + FILE_NAME.format(LocalDateTime.now()) + ".txt");
        Tasks.io().execute(() -> {
            try {
                Files.createDirectories(folder);
                Files.write(file, lines, StandardCharsets.UTF_8);
                PulseClient.notifications().success("Chat exported", "pulse/chat-exports/" + file.getFileName());
            } catch (IOException e) {
                PulseClient.notifications().error("Export failed", String.valueOf(e.getMessage()));
            }
        });
    }
}
