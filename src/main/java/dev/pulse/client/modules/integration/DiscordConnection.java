package dev.pulse.client.modules.integration;

import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.lang.management.ManagementFactory;
import java.util.Objects;
import java.util.UUID;


/**
 * Keeps a Discord activity up to date through the local named pipe. Call {@link #pump} regularly from one background
 * thread. It never waits for data: Windows serialises operations on a pipe, so a pending read would block every write.
 */
final class DiscordConnection {
    enum Status { WAITING_FOR_DISCORD, CONNECTING, CONNECTED, REJECTED }

    /** Discord accepts five updates per 20 seconds; this stays far below that. */
    static final long UPDATE_INTERVAL = 15_000;
    private static final long HANDSHAKE_TIMEOUT = 10_000;
    private static final int PIPES = 10;

    private final String pipePrefix;
    private final String applicationId;
    private final Backoff backoff = new Backoff();
    private RandomAccessFile pipe;
    private long nextAttempt;
    private long openedAt;
    private long nextUpdate;
    private String sent;
    private volatile Status status = Status.WAITING_FOR_DISCORD;
    private volatile String problem = "";

    DiscordConnection(String pipePrefix, String applicationId) {
        this.pipePrefix = pipePrefix;
        this.applicationId = applicationId;
    }

    Status status() { return status; }

    /** Discord's explanation after {@link Status#REJECTED}. */
    String problem() { return problem; }

    /** @param activity wanted activity as JSON, or null for none */
    synchronized void pump(String activity, long now) {
        if (status == Status.REJECTED) return;
        try {
            if (pipe == null) {
                if (now < nextAttempt) return;
                open(now);
                if (pipe == null) {
                    nextAttempt = now + backoff.failed();
                    return;
                }
            }
            while (pipe != null && pipe.length() >= DiscordFrames.HEADER) handle(DiscordFrames.read(pipe));
            if (pipe == null) return;
            if (status == Status.CONNECTING && now - openedAt > HANDSHAKE_TIMEOUT) throw new IOException("no answer");
            if (status != Status.CONNECTED || now < nextUpdate || Objects.equals(activity, sent)) return;
            DiscordFrames.write(pipe, DiscordFrames.FRAME, command(activity));
            sent = activity;
            nextUpdate = now + UPDATE_INTERVAL;
        } catch (IOException e) {
            // Discord was closed or restarted.
            drop();
            nextAttempt = now + backoff.failed();
        }
    }

    private void open(long now) throws IOException {
        for (int i = 0; i < PIPES; i++) {
            try {
                pipe = new RandomAccessFile(pipePrefix + i, "rw");
                break;
            } catch (IOException e) {
                // Not this one; Discord uses the first free number.
            }
        }
        if (pipe == null) return;
        openedAt = now;
        status = Status.CONNECTING;
        JsonObject hello = new JsonObject();
        hello.addProperty("v", 1);
        hello.addProperty("client_id", applicationId);
        DiscordFrames.write(pipe, DiscordFrames.HANDSHAKE, hello.toString());
    }

    private void handle(DiscordFrames.Message message) throws IOException {
        if (message.opcode == DiscordFrames.PING) {
            DiscordFrames.write(pipe, DiscordFrames.PONG, message.json);
        } else if (message.opcode == DiscordFrames.CLOSE) {
            JsonObject reason = parse(message.json);
            problem = reason.has("message") ? reason.get("message").getAsString() : "Connection refused";
            drop();
            // 4000 is an unknown application id, which will not get better by trying again.
            if (reason.has("code") && reason.get("code").getAsInt() == 4000) status = Status.REJECTED;
            else throw new IOException(problem);
        } else if (message.opcode == DiscordFrames.FRAME && status == Status.CONNECTING) {
            JsonObject event = parse(message.json);
            if (event.has("evt") && !event.get("evt").isJsonNull() && event.get("evt").getAsString().equals("READY")) {
                status = Status.CONNECTED;
                backoff.reset();
            }
        }
    }

    private static JsonObject parse(String json) {
        try {
            return new JsonParser().parse(json).getAsJsonObject();
        } catch (JsonParseException | IllegalStateException e) {
            return new JsonObject();
        }
    }

    private static String command(String activity) {
        JsonObject args = new JsonObject();
        args.addProperty("pid", processId());
        args.add("activity", activity == null ? JsonNull.INSTANCE : new JsonParser().parse(activity));
        JsonObject command = new JsonObject();
        command.addProperty("cmd", "SET_ACTIVITY");
        command.add("args", args);
        command.addProperty("nonce", UUID.randomUUID().toString());
        return command.toString();
    }

    /** Java 8 only exposes the process id as "id@host". */
    private static int processId() {
        String name = ManagementFactory.getRuntimeMXBean().getName();
        try {
            return Integer.parseInt(name.substring(0, name.indexOf('@')));
        } catch (RuntimeException e) {
            return 0;
        }
    }

    private void drop() {
        RandomAccessFile open = pipe;
        pipe = null;
        sent = null;
        status = Status.WAITING_FOR_DISCORD;
        if (open == null) return;
        try {
            open.close();
        } catch (IOException e) {
            // Already gone.
        }
    }

    /** Discord removes the activity as soon as the pipe closes. */
    synchronized void close() { drop(); }
}
