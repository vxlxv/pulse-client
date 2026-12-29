package dev.pulse.client.modules.integration;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;


/** Blocking calls to Spotify's official Web API. Error messages never contain tokens or request bodies. */
final class SpotifyApi {
    private static final int TIMEOUT = 8000;
    private static final int MAX_RESPONSE = 1024 * 1024;

    private static final class Response {
        int code;
        String retryAfter;
        JsonObject json;
    }

    private final String accounts;
    private final String api;
    private final TokenStore store;
    private String accessToken;
    private volatile String refreshToken;
    private volatile boolean persistent = true;

    SpotifyApi(String accounts, String api, TokenStore store) {
        this.accounts = accounts;
        this.api = api;
        this.store = store;
    }

    boolean isSignedIn() { return refreshToken != null; }

    /** False when the sign-in could not be stored securely and ends with the game. */
    boolean isPersistent() { return persistent; }

    synchronized void restore() { if (refreshToken == null) refreshToken = store.load(); }

    synchronized void signOut() {
        accessToken = null;
        refreshToken = null;
        store.clear();
    }

    String authorizeUrl(String clientId, String redirect, String state, String verifier) {
        return accounts + "/authorize?response_type=code&client_id=" + encode(clientId) + "&redirect_uri=" + encode(redirect) + "&state=" + state
                + "&scope=" + encode("user-read-playback-state user-modify-playback-state user-read-currently-playing")
                + "&code_challenge_method=S256&code_challenge=" + Pkce.challenge(verifier);
    }

    synchronized void exchange(String clientId, String redirect, String code, String verifier) throws IOException {
        accept(token("grant_type=authorization_code&client_id=" + encode(clientId) + "&redirect_uri=" + encode(redirect)
                + "&code=" + encode(code) + "&code_verifier=" + encode(verifier)));
    }

    private void refresh(String clientId) throws IOException {
        if (refreshToken == null) throw new SpotifyException(SpotifyException.Kind.SIGNED_OUT, "Signed out");
        accept(token("grant_type=refresh_token&client_id=" + encode(clientId) + "&refresh_token=" + encode(refreshToken)));
    }

    private JsonObject token(String form) throws IOException {
        Response response = send("POST", accounts + "/api/token", null, form.getBytes(StandardCharsets.US_ASCII));
        if (response.code == 400 || response.code == 401) {
            signOut();
            throw new SpotifyException(SpotifyException.Kind.SIGNED_OUT, "Spotify did not accept the sign-in. Please sign in again");
        }
        if (response.code != 200 || !response.json.has("access_token")) throw failure(response);
        return response.json;
    }

    private void accept(JsonObject tokens) {
        accessToken = tokens.get("access_token").getAsString();
        // Spotify may replace the refresh token; the old one then stops working.
        if (tokens.has("refresh_token")) {
            refreshToken = tokens.get("refresh_token").getAsString();
            persistent = store.save(refreshToken);
        }
    }

    /** Returns null when Spotify has nothing to say (204). Refreshes the access token when needed. */
    synchronized JsonObject call(String clientId, String method, String path) throws IOException {
        if (accessToken == null) refresh(clientId);
        Response response = send(method, api + path, accessToken, method.equals("GET") ? null : new byte[0]);
        if (response.code == 401) {
            refresh(clientId);
            response = send(method, api + path, accessToken, method.equals("GET") ? null : new byte[0]);
        }
        if (response.code == 204) return null;
        if (response.code >= 200 && response.code < 300) return response.json;
        throw failure(response);
    }

    private static SpotifyException failure(Response response) {
        JsonObject error = response.json.has("error") && response.json.get("error").isJsonObject() ? response.json.getAsJsonObject("error") : new JsonObject();
        String reason = error.has("reason") ? error.get("reason").getAsString() : "";
        String message = error.has("message") ? error.get("message").getAsString() : "Spotify answered with error " + response.code;
        if (reason.equals("PREMIUM_REQUIRED")) return new SpotifyException(SpotifyException.Kind.PREMIUM_REQUIRED, "Controls need Spotify Premium");
        if (response.code == 404) return new SpotifyException(SpotifyException.Kind.NO_DEVICE, "No active device");
        if (response.code == 429) return new SpotifyException(SpotifyException.Kind.RATE_LIMITED, "Too many requests, waiting", retryAfter(response.retryAfter));
        if (response.code == 401) return new SpotifyException(SpotifyException.Kind.SIGNED_OUT, "Please sign in again");
        return new SpotifyException(SpotifyException.Kind.OTHER, message);
    }

    static long retryAfter(String header) {
        try {
            return Math.max(1, Long.parseLong(header.trim())) * 1000;
        } catch (RuntimeException e) {
            return 30_000;
        }
    }

    private static Response send(String method, String url, String bearer, byte[] body) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        try {
            connection.setConnectTimeout(TIMEOUT);
            connection.setReadTimeout(TIMEOUT);
            connection.setInstanceFollowRedirects(false);
            connection.setRequestMethod(method);
            if (bearer != null) connection.setRequestProperty("Authorization", "Bearer " + bearer);
            if (body != null) {
                connection.setDoOutput(true);
                try (OutputStream out = connection.getOutputStream()) {
                    out.write(body);
                }
            }
            Response response = new Response();
            response.code = connection.getResponseCode();
            response.retryAfter = connection.getHeaderField("Retry-After");
            response.json = parse(read(response.code >= 400 ? connection.getErrorStream() : connection.getInputStream(), MAX_RESPONSE));
            return response;
        } finally {
            connection.disconnect();
        }
    }

    private static JsonObject parse(byte[] body) {
        try {
            return new JsonParser().parse(new String(body, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (JsonParseException | IllegalStateException e) {
            // Some successful commands answer with plain text.
            return new JsonObject();
        }
    }

    static byte[] read(InputStream stream, int limit) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        if (stream == null) return out.toByteArray();
        try (InputStream in = stream) {
            byte[] buffer = new byte[8192];
            for (int count = in.read(buffer); count >= 0; count = in.read(buffer)) {
                out.write(buffer, 0, count);
                if (out.size() > limit) throw new IOException("Response is too large");
            }
        }
        return out.toByteArray();
    }

    private static String encode(String text) {
        try {
            return URLEncoder.encode(text, "UTF-8");
        } catch (IOException e) {
            throw new IllegalStateException("Every Java runtime has UTF-8", e);
        }
    }
}
