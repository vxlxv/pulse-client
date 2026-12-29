package dev.pulse.client.modules.integration;

import com.google.gson.JsonObject;
import dev.pulse.client.service.Tasks;
import org.apache.logging.log4j.LogManager;

import java.awt.Desktop;
import java.io.IOException;
import java.net.BindException;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.util.concurrent.atomic.AtomicBoolean;


/** Connects the player interface with the Web API: login, polling and commands, all off the main thread. */
final class SpotifyClient {
    enum Status { SIGNED_OUT, WAITING_FOR_BROWSER, CONNECTING, NOTHING_PLAYING, READY, ERROR }

    /** Must match the redirect URI registered in the Spotify dashboard exactly. */
    static final int PORT = 43821;
    static final String REDIRECT = "http://127.0.0.1:" + PORT + "/callback";
    private static final long LOGIN_TIMEOUT = 180_000;
    private static final long POLL_PLAYING = 3000;
    private static final long POLL_IDLE = 10_000;
    private static final long POLL_ERROR = 30_000;

    private final SpotifyApi api;
    private final AtomicBoolean polling = new AtomicBoolean();
    private volatile Status status = Status.CONNECTING;
    private volatile String message = "";
    private volatile Playback playback;
    private volatile String loginUrl;
    private volatile LoginListener listener;
    private volatile long nextPoll;

    SpotifyClient(SpotifyApi api) { this.api = api; }

    Status status() { return status; }
    /** Explanation of the last problem, or empty. */
    String message() { return message; }
    /** Null unless READY. */
    Playback playback() { return status == Status.READY ? playback : null; }
    /** The address to open in a browser while WAITING_FOR_BROWSER. */
    String loginUrl() { return loginUrl; }
    boolean isPersistent() { return api.isPersistent(); }

    static boolean isValidId(String clientId) { return clientId.matches("[0-9a-fA-F]{32}"); }

    /** Continues with a saved sign-in, if there is one. */
    void start() {
        status = Status.CONNECTING;
        message = "";
        Tasks.network().execute(() -> {
            api.restore();
            if (!api.isSignedIn()) status = Status.SIGNED_OUT;
            nextPoll = 0;
        });
    }

    void stop() {
        cancelLogin();
        playback = null;
    }

    void login(String clientId) {
        cancelLogin();
        String state = Pkce.random();
        String verifier = Pkce.random();
        LoginListener opened;
        try {
            opened = new LoginListener(PORT, state);
        } catch (IOException e) {
            fail(e instanceof BindException ? "Port " + PORT + " is used by another program" : "Could not start the login");
            return;
        }
        listener = opened;
        loginUrl = api.authorizeUrl(clientId, REDIRECT, state, verifier);
        message = "";
        status = Status.WAITING_FOR_BROWSER;
        // Waits for minutes, so it gets its own thread. Closing the listener ends it.
        Thread thread = new Thread(() -> finishLogin(opened, clientId, verifier), "Pulse Spotify login");
        thread.setDaemon(true);
        thread.start();
        openBrowser(loginUrl);
    }

    private void finishLogin(LoginListener opened, String clientId, String verifier) {
        try (LoginListener waiting = opened) {
            String code = waiting.await(LOGIN_TIMEOUT);
            if (listener != opened) return;
            if (code == null) {
                status = Status.SIGNED_OUT;
                message = "Login cancelled";
                return;
            }
            status = Status.CONNECTING;
            api.exchange(clientId, REDIRECT, code, verifier);
            nextPoll = 0;
        } catch (IOException e) {
            // After cancelling, the closed socket ends up here too.
            if (listener != opened) return;
            status = Status.SIGNED_OUT;
            message = e instanceof SocketTimeoutException ? "The login timed out" : e instanceof SpotifyException ? e.getMessage() : "Spotify could not be reached";
        } finally {
            if (listener == opened) listener = null;
        }
    }

    void cancelLogin() {
        LoginListener open = listener;
        listener = null;
        if (open == null) return;
        status = Status.SIGNED_OUT;
        try {
            open.close();
        } catch (IOException e) {
            LogManager.getLogger("Pulse/Spotify").debug("Closing the login listener failed", e);
        }
    }

    private static void openBrowser(String url) {
        Tasks.io().execute(() -> {
            try {
                Desktop.getDesktop().browse(URI.create(url));
            } catch (IOException | RuntimeException e) {
                LogManager.getLogger("Pulse/Spotify").warn("Could not open a browser; the login link can be copied instead");
            }
        });
    }

    void logout() {
        cancelLogin();
        status = Status.SIGNED_OUT;
        message = "";
        playback = null;
        Tasks.network().execute(api::signOut);
    }

    void retry() {
        message = "";
        nextPoll = 0;
        if (status == Status.ERROR) status = Status.CONNECTING;
    }

    /** Call regularly while something shows the player. */
    void poll(String clientId, long now) {
        if (now < nextPoll || status == Status.SIGNED_OUT || status == Status.WAITING_FOR_BROWSER || !api.isSignedIn()) return;
        if (!polling.compareAndSet(false, true)) return;
        Tasks.network().execute(() -> {
            try {
                update(clientId);
            } finally {
                polling.set(false);
            }
        });
    }

    private void update(String clientId) {
        try {
            JsonObject answer = api.call(clientId, "GET", "/v1/me/player?additional_types=episode");
            if (status == Status.SIGNED_OUT) return;
            long now = System.currentTimeMillis();
            playback = answer == null ? null : Playback.parse(answer, now);
            status = answer == null ? Status.NOTHING_PLAYING : Status.READY;
            nextPoll = now + (answer != null && playback.playing ? POLL_PLAYING : POLL_IDLE);
        } catch (IOException | RuntimeException e) {
            handle(e);
        }
    }

    void playPause(String clientId) {
        Playback now = playback;
        if (now == null) return;
        long time = System.currentTimeMillis();
        playback = now.with(!now.playing, now.progressAt(time), time);
        command(clientId, "PUT", now.playing ? "/v1/me/player/pause" : "/v1/me/player/play");
    }

    void next(String clientId) { command(clientId, "POST", "/v1/me/player/next"); }
    void previous(String clientId) { command(clientId, "POST", "/v1/me/player/previous"); }

    void seek(String clientId, long position) {
        Playback now = playback;
        if (now == null) return;
        playback = now.with(now.playing, position, System.currentTimeMillis());
        command(clientId, "PUT", "/v1/me/player/seek?position_ms=" + position);
    }

    private void command(String clientId, String method, String path) {
        message = "";
        Tasks.network().execute(() -> {
            try {
                api.call(clientId, method, path);
                // Spotify needs a moment before it reports the new state.
                nextPoll = System.currentTimeMillis() + 400;
            } catch (IOException | RuntimeException e) {
                handle(e);
            }
        });
    }

    private void handle(Exception e) {
        long now = System.currentTimeMillis();
        nextPoll = now + POLL_ERROR;
        if (!(e instanceof SpotifyException)) {
            fail("Spotify could not be reached");
            return;
        }
        SpotifyException problem = (SpotifyException) e;
        message = problem.getMessage();
        switch (problem.kind) {
            case SIGNED_OUT:
                status = Status.SIGNED_OUT;
                break;
            case PREMIUM_REQUIRED:
                // Reading still works; correct the state that was shown in advance.
                nextPoll = now;
                break;
            case NO_DEVICE:
                status = Status.NOTHING_PLAYING;
                nextPoll = now + POLL_IDLE;
                break;
            case RATE_LIMITED:
                nextPoll = now + problem.retryAfterMs;
                break;
            default:
                if (playback == null) status = Status.ERROR;
        }
    }

    private void fail(String reason) {
        status = Status.ERROR;
        message = reason;
    }
}
