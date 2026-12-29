package dev.pulse.client.modules.integration;


import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;


/** Discord's local protocol: little-endian opcode and length, followed by JSON. */
final class DiscordFrames {
    static final int HANDSHAKE = 0;
    static final int FRAME = 1;
    static final int CLOSE = 2;
    static final int PING = 3;
    static final int PONG = 4;
    static final int HEADER = 8;
    private static final int MAX_LENGTH = 64 * 1024;

    static final class Message {
        final int opcode;
        final String json;

        Message(int opcode, String json) {
            this.opcode = opcode;
            this.json = json;
        }
    }

    private DiscordFrames() { }

    /** Sends header and body with one write, because the pipe treats every write as a unit. */
    static void write(DataOutput out, int opcode, String json) throws IOException {
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        out.write(ByteBuffer.allocate(HEADER + body.length).order(ByteOrder.LITTLE_ENDIAN).putInt(opcode).putInt(body.length).put(body).array());
    }

    static Message read(DataInput in) throws IOException {
        int opcode = Integer.reverseBytes(in.readInt());
        int length = Integer.reverseBytes(in.readInt());
        if (length < 0 || length > MAX_LENGTH) throw new IOException("Invalid frame length " + length);
        byte[] body = new byte[length];
        in.readFully(body);
        return new Message(opcode, new String(body, StandardCharsets.UTF_8));
    }
}
