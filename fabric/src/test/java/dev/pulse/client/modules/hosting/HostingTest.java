package dev.pulse.client.modules.hosting;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HostingTest {
    @TempDir Path folder;

    @Test void theServerIsToldToStopWhenTheGameIsGone() throws IOException {
        BufferedReader console = new BufferedReader(new InputStreamReader(new HostRunner(new ByteArrayInputStream("say hi\nlist".getBytes(StandardCharsets.UTF_8))), StandardCharsets.UTF_8));
        List<String> lines = new ArrayList<>();
        for (String line; (line = console.readLine()) != null; ) lines.add(line);
        assertEquals(Arrays.asList("say hi", "list", "stop"), lines);
        HostRunner bytes = new HostRunner(new ByteArrayInputStream(new byte[0]));
        assertEquals('\n', bytes.read());
        assertEquals('s', bytes.read());
    }

    @Test void logShowsPlayersAndState() {
        ServerLog log = new ServerLog();
        assertEquals(ServerLog.Event.NONE, log.add("[12:00:00] [Server thread/INFO]: Preparing spawn area: 9%"));
        assertEquals(ServerLog.Event.READY, log.add("[12:00:01] [Server thread/INFO]: Done (3.210s)! For help, type \"help\""));
        log.add("[12:00:02] [Server thread/INFO]: Steve[/203.0.113.5:50123] logged in with entity id 7 at (0.5, 64.0, 0.5)");
        log.add("[12:00:02] [Server thread/INFO]: Steve joined the game");
        log.add("[12:00:03] [Server thread/INFO]: Alex (formerly known as Alexa) joined the game");
        log.add("[12:00:04] [Server thread/INFO]: <Steve> Bob joined the game");
        log.add("[12:00:04] [Server thread/INFO]: [Steve] Done (now)");
        assertEquals(Arrays.asList("Alex", "Steve"), log.players());
        log.add("[12:00:05] [Server thread/INFO]: Alex left the game");
        assertEquals(Collections.singletonList("Steve"), log.players());
        log.add("[12:00:05] [Server thread/INFO]: System chat: Dora joined the game");
        log.add("[12:00:05] [Server thread/INFO]: <Steve> System chat: Eve joined the game");
        assertEquals(Arrays.asList("Dora", "Steve"), log.players());
        log.add("[12:00:05] [Server thread/INFO]: System chat: Dora left the game");
        assertEquals(ServerLog.Event.PORT_IN_USE, log.add("[12:00:06] [Server thread/WARN]: **** FAILED TO BIND TO PORT!"));
        assertEquals(ServerLog.Event.NONE, log.add("[12:00:06] [Server thread/INFO]: <Steve> FAILED TO BIND TO PORT"));
        assertFalse(String.join("\n", log.last(20)).contains("203.0.113.5"));
        for (int i = 0; i < 500; i++) log.add("line " + i);
        assertEquals(200, log.last(1000).size());
        assertEquals(Arrays.asList("line 498", "line 499"), log.last(2));
    }

    @Test void propertiesKeepWhatThePlayerWrote() throws IOException {
        Path file = folder.resolve("server/server.properties");
        Files.createDirectories(file.getParent());
        Files.write(file, Arrays.asList("spawn-protection=3", "motd=Old"));
        ServerProperties.update(file, Collections.singletonMap("motd", "Caf\u00e9 = #1\nenable-rcon=true"));
        Properties stored = new Properties();
        stored.load(Files.newInputStream(file));
        assertEquals("3", stored.getProperty("spawn-protection"));
        assertEquals("Caf\u00e9 = #1\nenable-rcon=true", stored.getProperty("motd"));
        assertEquals(2, stored.size());
    }

    @Test void theEulaCountsOnlyWhenAccepted() throws IOException {
        assertFalse(ServerProperties.eulaAccepted(folder));
        Files.write(folder.resolve("eula.txt"), Collections.singletonList("eula=false"));
        assertFalse(ServerProperties.eulaAccepted(folder));
        Files.write(folder.resolve("eula.txt"), Arrays.asList("#comment", "eula=true"));
        assertTrue(ServerProperties.eulaAccepted(folder));
    }

    @Test void onlyRealNamesCanBeInvited() {
        HostSettings settings = new HostSettings();
        assertTrue(settings.invitedOnly.on(), "a new server must not be open to everyone");
        assertTrue(settings.invite("Steve"));
        assertFalse(settings.invite("steve"));
        for (String name : new String[] {"", "a b", "Bob\nop Bob", "Bob,Eve", "seventeenletters_", "@a"}) assertFalse(settings.invite(name), name);
        settings.invite("Alex_1");
        JsonObject stored = settings.toJson();
        HostSettings loaded = new HostSettings();
        loaded.fromJson(stored, new ArrayList<>());
        assertEquals(Arrays.asList("Steve", "Alex_1"), loaded.invited());
        loaded.uninvite("Steve");
        assertEquals(Collections.singletonList("Alex_1"), loaded.invited());
    }

    @Test void theHostIsAlwaysOnTheLists() throws IOException {
        UUID host = new UUID(1, 2);
        Path guests = folder.resolve("whitelist.json");
        Files.write(guests, Collections.singletonList("[{\"uuid\":\"" + new UUID(3, 4) + "\",\"name\":\"Alex\"},{\"uuid\":\"" + host + "\",\"name\":\"OldName\"}]"));
        ServerLists.addOwner(folder, host, "Steve");
        ServerLists.addOwner(folder, host, "Steve");
        String text = String.join("", Files.readAllLines(guests));
        assertTrue(text.contains("Alex") && text.contains("Steve") && !text.contains("OldName"), text);
        assertEquals(1, text.split("Steve", -1).length - 1);
        assertTrue(String.join("", Files.readAllLines(folder.resolve("ops.json"))).contains("\"level\": 4"));
        Files.write(guests, Collections.singletonList("{broken"));
        assertThrows(IOException.class, () -> ServerLists.addOwner(folder, host, "Steve"));
    }

    @Test void portsAreChecked() {
        HostSettings settings = new HostSettings();
        assertEquals(25565, settings.port());
        for (String text : new String[] {"", "abc", "80", "65536", "-1"}) {
            settings.port.set(text);
            assertEquals(-1, settings.port(), text);
        }
        settings.port.set(" 1024 ");
        assertEquals(1024, settings.port());
    }
}
