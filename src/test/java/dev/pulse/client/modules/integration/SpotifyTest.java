package dev.pulse.client.modules.integration;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/** Runs the client against a local stand-in for Spotify. */
class SpotifyTest {
    private static final class MemoryStore extends TokenStore {
        String token;

        MemoryStore() { super(null); }

        @Override String load() { return token; }
        @Override boolean save(String value) {
            token = value;
            return true;
        }
        @Override void clear() { token = null; }
    }

    private final Deque<String[]> answers = new ArrayDeque<>();
    private final List<String> requests = new ArrayList<>();
    private final MemoryStore store = new MemoryStore();
    private HttpServer server;
    private SpotifyApi api;

    @BeforeEach void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), 0), 0);
        server.createContext("/", this::answer);
        server.start();
        String base = "http://127.0.0.1:" + server.getAddress().getPort();
        api = new SpotifyApi(base, base, store);
    }

    @AfterEach void stop() { server.stop(0); }

    private void expect(int code, String body, String... retryAfter) { answers.add(new String[] {String.valueOf(code), body, retryAfter.length > 0 ? retryAfter[0] : null}); }

    private void answer(HttpExchange exchange) throws IOException {
        String body = new String(SpotifyApi.read(exchange.getRequestBody(), 10000), StandardCharsets.UTF_8);
        requests.add(exchange.getRequestMethod() + " " + exchange.getRequestURI() + " " + exchange.getRequestHeaders().getFirst("Authorization") + " " + body);
        String[] answer = answers.remove();
        if (answer[2] != null) exchange.getResponseHeaders().add("Retry-After", answer[2]);
        byte[] bytes = answer[1].getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(Integer.parseInt(answer[0]), bytes.length == 0 ? -1 : bytes.length);
        if (bytes.length > 0) exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    @Test void pkceMatchesRfc7636() {
        assertEquals("E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM", Pkce.challenge("dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk"));
        assertEquals(43, Pkce.random().length());
        assertNotEquals(Pkce.random(), Pkce.random());
    }

    private static int get(int port, String path) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL("http://127.0.0.1:" + port + path).openConnection();
        connection.setReadTimeout(5000);
        return connection.getResponseCode();
    }

    @Test void loginIgnoresForeignRequests() throws Exception {
        try (LoginListener listener = new LoginListener(0, "right")) {
            CompletableFuture<String> code = CompletableFuture.supplyAsync(() -> {
                try {
                    return listener.await(10_000);
                } catch (IOException e) {
                    throw new IllegalStateException(e);
                }
            });
            assertEquals(400, get(listener.port(), "/callback?code=evil&state=wrong"));
            assertEquals(400, get(listener.port(), "/favicon.ico"));
            assertEquals(200, get(listener.port(), "/callback?code=a%2Fb&state=right"));
            assertEquals("a/b", code.get(5, TimeUnit.SECONDS));
        }
    }

    @Test void loginCanBeDeclinedAndTimesOut() throws Exception {
        try (LoginListener listener = new LoginListener(0, "s")) {
            CompletableFuture.runAsync(() -> {
                try {
                    get(listener.port(), "/callback?error=access_denied&state=s");
                } catch (IOException e) {
                    throw new IllegalStateException(e);
                }
            });
            assertNull(listener.await(10_000));
            assertThrows(SocketTimeoutException.class, () -> listener.await(50));
        }
    }

    @Test void exchangesCodeThenRefreshesExpiredToken() throws Exception {
        expect(200, "{\"access_token\":\"A1\",\"refresh_token\":\"R1\"}");
        api.exchange("id", SpotifyClient.REDIRECT, "code", "verifier");
        assertEquals("R1", store.token);
        assertTrue(requests.get(0).contains("code_verifier=verifier"));
        expect(401, "{\"error\":{\"status\":401}}");
        expect(200, "{\"access_token\":\"A2\",\"refresh_token\":\"R2\"}");
        expect(200, "{\"is_playing\":true}");
        assertTrue(api.call("id", "GET", "/v1/me/player").get("is_playing").getAsBoolean());
        assertTrue(requests.get(2).contains("refresh_token=R1"));
        assertTrue(requests.get(3).contains("Bearer A2"));
        assertEquals("R2", store.token);
    }

    @Test void restoresSavedSignIn() throws Exception {
        store.token = "saved";
        api.restore();
        expect(200, "{\"access_token\":\"A\"}");
        expect(204, "");
        assertNull(api.call("id", "PUT", "/v1/me/player/pause"));
        assertEquals("saved", store.token);
    }

    private SpotifyException.Kind failure(int code, String body, String... retryAfter) {
        expect(code, body, retryAfter);
        return assertThrows(SpotifyException.class, () -> api.call("id", "PUT", "/v1/me/player/play")).kind;
    }

    @Test void explainsErrors() throws Exception {
        expect(200, "{\"access_token\":\"A\",\"refresh_token\":\"R\"}");
        api.exchange("id", "r", "c", "v");
        assertEquals(SpotifyException.Kind.PREMIUM_REQUIRED, failure(403, "{\"error\":{\"status\":403,\"reason\":\"PREMIUM_REQUIRED\"}}"));
        assertEquals(SpotifyException.Kind.NO_DEVICE, failure(404, "{\"error\":{\"reason\":\"NO_ACTIVE_DEVICE\"}}"));
        assertEquals(SpotifyException.Kind.RATE_LIMITED, failure(429, "slow down", "7"));
        assertEquals(SpotifyException.Kind.OTHER, failure(500, ""));
        assertEquals(7000, SpotifyApi.retryAfter("7"));
        assertEquals(30_000, SpotifyApi.retryAfter(null));
    }

    @Test void revokedSignInIsForgotten() {
        store.token = "revoked";
        api.restore();
        assertEquals(SpotifyException.Kind.SIGNED_OUT, failure(400, "{\"error\":\"invalid_grant\"}"));
        assertNull(store.token);
        assertFalse(api.isSignedIn());
    }

    private static Playback parse(String json) { return Playback.parse(new JsonParser().parse(json).getAsJsonObject(), 1000); }

    @Test void parsesPlayback() {
        Playback track = parse("{\"is_playing\":true,\"progress_ms\":5000,\"device\":{\"name\":\"PC\"},\"item\":{\"name\":\"Song\",\"duration_ms\":9000,"
                + "\"artists\":[{\"name\":\"A\"},{\"name\":\"B\"}],\"album\":{\"name\":\"Album\",\"images\":["
                + "{\"url\":\"big\",\"width\":640},{\"url\":\"mid\",\"width\":300},{\"url\":\"small\",\"width\":64}]}}}");
        assertEquals("Song", track.title);
        assertEquals("A, B", track.artist);
        assertEquals("mid", track.artUrl);
        assertEquals("PC", track.device);
        assertEquals(7000, track.progressAt(3000));
        assertEquals(9000, track.progressAt(60_000));
        assertEquals(1000, track.with(false, 1000, 0).progressAt(60_000));
        assertEquals("Advertisement", parse("{\"currently_playing_type\":\"ad\",\"item\":null}").title);
        assertEquals("Unknown track", Playback.parse(new JsonObject(), 0).title);
    }

    @Test @EnabledOnOs(OS.WINDOWS) void storesTokenEncrypted(@TempDir Path dir) throws IOException {
        TokenStore real = new TokenStore(dir.resolve("spotify.token"));
        assertNull(real.load());
        assertTrue(real.save("secret-refresh-token"));
        assertFalse(new String(Files.readAllBytes(dir.resolve("spotify.token")), StandardCharsets.ISO_8859_1).contains("secret"));
        assertEquals("secret-refresh-token", new TokenStore(dir.resolve("spotify.token")).load());
        Files.write(dir.resolve("spotify.token"), new byte[] {1, 2, 3});
        assertNull(real.load());
        real.clear();
        assertFalse(Files.exists(dir.resolve("spotify.token")));
    }
}
