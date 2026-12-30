package dev.pulse.client.modules.hosting;

import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Starts the Minecraft server in its own process: HostRunner (main class) (arguments).
 * When the game is gone, even after a crash, the console input ends. The server then receives "stop", so it saves
 * the world and never stays behind unnoticed. This class is copied next to the server and must not use any other.
 */
public final class HostRunner extends FilterInputStream {
    private final byte[] farewell = "\nstop\n".getBytes(StandardCharsets.UTF_8);
    private int sent;

    HostRunner(InputStream console) { super(console); }

    public static void main(String[] args) throws Exception {
        System.setIn(new HostRunner(System.in));
        String[] rest = new String[args.length - 1];
        System.arraycopy(args, 1, rest, 0, rest.length);
        Class.forName(args[0]).getMethod("main", String[].class).invoke(null, (Object) rest);
    }

    @Override public int read() throws IOException {
        byte[] one = new byte[1];
        return read(one, 0, 1) < 0 ? -1 : one[0] & 255;
    }

    @Override public int read(byte[] target, int offset, int length) throws IOException {
        if (length == 0) return 0;
        int count = sent > 0 ? -1 : super.read(target, offset, length);
        if (count >= 0) return count;
        if (sent == farewell.length) return -1;
        count = Math.min(length, farewell.length - sent);
        System.arraycopy(farewell, sent, target, offset, count);
        sent += count;
        return count;
    }
}
