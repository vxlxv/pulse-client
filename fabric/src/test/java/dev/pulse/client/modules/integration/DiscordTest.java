package dev.pulse.client.modules.integration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class DiscordTest {
    @Test void framesRoundTrip() throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DiscordFrames.write(new DataOutputStream(bytes), DiscordFrames.FRAME, "{\"a\":\"\u00e4\"}");
        assertEquals(1, bytes.toByteArray()[0]);
        assertEquals(10, bytes.toByteArray()[4]);
        DiscordFrames.Message message = DiscordFrames.read(new DataInputStream(new ByteArrayInputStream(bytes.toByteArray())));
        assertEquals(DiscordFrames.FRAME, message.opcode);
        assertEquals("{\"a\":\"\u00e4\"}", message.json);
        byte[] oversized = {1, 0, 0, 0, 0, 0, 0, 127};
        assertThrows(IOException.class, () -> DiscordFrames.read(new DataInputStream(new ByteArrayInputStream(oversized))));
    }

    @Test void backsOff() {
        Backoff backoff = new Backoff();
        assertEquals(15_000, backoff.failed());
        assertEquals(30_000, backoff.failed());
        for (int i = 0; i < 10; i++) backoff.failed();
        assertEquals(300_000, backoff.failed());
        backoff.reset();
        assertEquals(15_000, backoff.failed());
    }

    @Test void describesActivity() {
        assertTrue(DiscordPresence.describe(true, true, "mc.example.net", 5000).contains("Playing on mc.example.net"));
        assertTrue(DiscordPresence.describe(true, true, null, 5000).contains("\"start\":5"));
        assertFalse(DiscordPresence.describe(true, false, null, 0).contains("timestamps"));
    }

    @Test void waitsQuietlyWithoutDiscord() {
        DiscordConnection connection = new DiscordConnection("no-such-folder/pipe-", "1");
        connection.pump("{}", 1);
        assertEquals(DiscordConnection.Status.WAITING_FOR_DISCORD, connection.status());
        connection.close();
    }

    /** Talks to a real Windows named pipe that answers like Discord. */
    @Test @EnabledOnOs(OS.WINDOWS) void talksToRealPipe() throws Exception {
        String name = "pulse-test-" + UUID.randomUUID() + "-";
        String script = "$p = New-Object IO.Pipes.NamedPipeServerStream('" + name + "0');"
                + "function Get-Frame { $h = New-Object byte[] 8; [void]$p.Read($h,0,8); $n = [BitConverter]::ToInt32($h,4); $b = New-Object byte[] $n; [void]$p.Read($b,0,$n);"
                + " [Console]::WriteLine([string][BitConverter]::ToInt32($h,0) + ' ' + [Text.Encoding]::UTF8.GetString($b)) };"
                + "function Send-Frame($op,$text) { $b = [Text.Encoding]::UTF8.GetBytes($text); $f = [BitConverter]::GetBytes([int]$op) + [BitConverter]::GetBytes([int]$b.Length) + $b; $p.Write($f,0,$f.Length); $p.Flush() };"
                + "[Console]::WriteLine('waiting'); $p.WaitForConnection(); Get-Frame; Send-Frame 1 '{\\\"evt\\\":\\\"READY\\\"}'; Get-Frame; Send-Frame 3 '{}'; Get-Frame; $p.Dispose()";
        Process server = new ProcessBuilder("powershell", "-NoProfile", "-Command", script).redirectErrorStream(true).start();
        try (BufferedReader out = new BufferedReader(new InputStreamReader(server.getInputStream(), StandardCharsets.UTF_8))) {
            assertEquals("waiting", out.readLine());
            DiscordConnection connection = new DiscordConnection("\\\\.\\pipe\\" + name, "12345");
            long now = System.currentTimeMillis();
            for (int i = 0; i < 100 && connection.status() != DiscordConnection.Status.CONNECTED; i++) {
                // The pipe may not be listening yet; pretend that the pause between attempts has passed.
                now += 1000;
                connection.pump("{\"state\":\"test\"}", now);
                Thread.sleep(50);
            }
            assertEquals(DiscordConnection.Status.CONNECTED, connection.status());
            for (int i = 0; i < 20; i++) {
                connection.pump("{\"state\":\"test\"}", now);
                Thread.sleep(50);
            }
            assertTrue(out.readLine().startsWith("0 {\"v\":1,\"client_id\":\"12345\"}"));
            String update = out.readLine();
            assertTrue(update.startsWith("1 ") && update.contains("SET_ACTIVITY") && update.contains("\"state\":\"test\""), update);
            assertEquals("4 {}", out.readLine());
            assertTrue(server.waitFor(10, TimeUnit.SECONDS));
            connection.pump(null, now + 60_000);
            assertEquals(DiscordConnection.Status.WAITING_FOR_DISCORD, connection.status());
            connection.close();
        } finally {
            server.destroyForcibly();
        }
    }
}
