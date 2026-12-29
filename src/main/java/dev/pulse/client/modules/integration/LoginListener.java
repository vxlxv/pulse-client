package dev.pulse.client.modules.integration;


import java.io.BufferedReader;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;


/** Receives the browser redirect at the end of the Spotify login. Reachable from this computer only. */
final class LoginListener implements Closeable {
    private static final int CLIENT_TIMEOUT = 3000;

    private final ServerSocket socket;
    private final String state;

    /** @param port fixed port, or 0 for any free one */
    LoginListener(int port, String state) throws IOException {
        this.state = state;
        socket = new ServerSocket();
        socket.bind(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), port), 5);
    }

    int port() { return socket.getLocalPort(); }

    /**
     * Waits for the redirect and returns the authorization code, or null when the user declined.
     * Requests that do not carry the expected state are answered with an error and otherwise ignored.
     */
    String await(long timeoutMs) throws IOException {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (true) {
            long left = deadline - System.currentTimeMillis();
            if (left <= 0) throw new SocketTimeoutException("Login timed out");
            socket.setSoTimeout((int) left);
            try (Socket client = socket.accept()) {
                client.setSoTimeout(CLIENT_TIMEOUT);
                Map<String, String> query = readQuery(client);
                if (query == null || !state.equals(query.get("state")) || !query.containsKey("code") && !query.containsKey("error")) {
                    respond(client, "400 Bad Request", "This request does not belong to a running login.");
                    continue;
                }
                boolean accepted = query.containsKey("code");
                respond(client, "200 OK", accepted ? "Signed in. You can close this tab and return to Minecraft." : "Login cancelled. You can close this tab.");
                return accepted ? query.get("code") : null;
            } catch (SocketTimeoutException e) {
                // Either the deadline, checked above, or a browser that opened a connection without using it.
            }
        }
    }

    private static Map<String, String> readQuery(Socket client) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.US_ASCII), 1024);
        StringBuilder line = new StringBuilder();
        for (int c = reader.read(); c >= 0 && c != '\r' && c != '\n' && line.length() < 4096; c = reader.read()) line.append((char) c);
        String[] parts = line.toString().split(" ");
        return parts.length == 3 && parts[0].equals("GET") && parts[1].startsWith("/callback?") ? parse(parts[1].substring(10)) : null;
    }

    static Map<String, String> parse(String query) throws IOException {
        Map<String, String> values = new HashMap<>();
        for (String pair : query.split("&")) {
            int split = pair.indexOf('=');
            if (split <= 0) continue;
            try {
                values.put(URLDecoder.decode(pair.substring(0, split), "UTF-8"), URLDecoder.decode(pair.substring(split + 1), "UTF-8"));
            } catch (IllegalArgumentException e) {
                // Broken escape sequence: leave the value out.
            }
        }
        return values;
    }

    private static void respond(Socket client, String status, String text) throws IOException {
        byte[] body = ("<!doctype html><title>Pulse Client</title><body style='background:#0b0b10;color:#f3f3f8;font:18px sans-serif;"
                + "display:grid;place-items:center;height:90vh'>" + text).getBytes(StandardCharsets.UTF_8);
        String head = "HTTP/1.1 " + status + "\r\nContent-Type: text/html; charset=utf-8\r\nContent-Length: " + body.length + "\r\nConnection: close\r\n\r\n";
        client.getOutputStream().write(head.getBytes(StandardCharsets.US_ASCII));
        client.getOutputStream().write(body);
        client.getOutputStream().flush();
    }

    @Override public void close() throws IOException { socket.close(); }
}
